import { Request, Response } from "express";
import { pool } from "../config/db.js";
import { CategoryModel } from "../models/Category.js";
import { ExpenseModel } from "../models/Expense.js";
import { ReceiptScanModel } from "../models/ReceiptScan.js";
import { sanitizeDateInput } from "../utils/date.js";

export const OcrConfirmController = {
  async confirm(req: Request, res: Response) {
    try {
      const userId = req.userId!;
      const items = req.body.items;

      if (!Array.isArray(items) || items.length === 0) {
        return res.status(400).json({ error: "items es requerido y debe ser una lista" });
      }

      // Primero se revisan todos los ítems: si alguno está mal no se guarda ninguno
      // y se le dice al usuario cuál corregir (antes se descartaban sin avisar).
      const problems: string[] = [];
      const valid = items.map((it: any, index: number) => {
        const title = it.title?.trim();
        const amount = Number(it.amount);
        const label = title ? `"${title}"` : `${index + 1}`;
        let date = "";
        try {
          date = sanitizeDateInput(it.date || new Date().toISOString());
        } catch (err) {
          problems.push(
            (err as Error).message === "Fecha inexistente"
              ? `Ítem ${label}: la fecha ${it.date} no existe en el calendario.`
              : `Ítem ${label}: la fecha no es válida (usá DD/MM/AAAA).`
          );
        }
        if (!title) problems.push(`Ítem ${label}: falta el título.`);
        if (!Number.isFinite(amount)) problems.push(`Ítem ${label}: el monto no es válido.`);
        return { it, title, amount, date };
      });

      if (problems.length > 0) {
        return res.status(400).json({ error: problems.join(" ") });
      }

      // Todos los ítems se guardan en una transacción: o entran todos o ninguno,
      // así reintentar después de un error no duplica gastos.
      const created = [];
      const connection = await pool.getConnection();
      try {
        await connection.beginTransaction();

        for (const { it, title, amount, date } of valid) {
          const categoryName = it.categoryName || it.category || null;
          const categoryId = it.categoryId ?? null;

          let categoryIdToPersist = null;
          if (categoryId !== null && categoryId !== undefined) {
            const cat = await CategoryModel.findById(userId, Number(categoryId));
            if (cat) {
              categoryIdToPersist = cat.id;
            }
          }

          if (!categoryIdToPersist && categoryName) {
            const cat = await CategoryModel.findByName(userId, categoryName);
            if (cat) categoryIdToPersist = cat.id;
          }

          const newExpense = await ExpenseModel.create(
            { user_id: userId, title, amount, date, category_id: categoryIdToPersist },
            connection
          );

          created.push(newExpense);
        }

        await connection.commit();
      } catch (err) {
        await connection.rollback();
        throw err;
      } finally {
        connection.release();
      }

      // Guardamos lo que el usuario confirmó/corrigió junto al escaneo original (feedback para evaluar y reentrenar)
      const receiptId = req.body.receiptId;
      if (typeof receiptId === "string" && !receiptId.startsWith("mock-")) {
        try {
          await ReceiptScanModel.saveConfirmation(receiptId, userId, items);
        } catch (err) {
          console.error("[ocr] no se pudo guardar la confirmación del escaneo", err);
        }
      }

      return res.json({ created });

    } catch (err) {
      console.error(err);
      return res.status(500).json({ error: "Error al confirmar gastos del OCR" });
    }
  }
};
