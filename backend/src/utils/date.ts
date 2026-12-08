/**
 * Devuelve la fecha como YYYY-MM-DD. Acepta YYYY-MM-DD, DD/MM/AAAA (formato argentino)
 * y fecha con hora (ISO). Cualquier otra cosa, o un día que no existe, es un error:
 * así 05/11/2026 nunca se interpreta como 11 de mayo.
 */
export function sanitizeDateInput(value: string): string {
  if (!value) {
    throw new Error("Fecha requerida");
  }

  const trimmed = String(value).trim();

  const iso = /^(\d{4})-(\d{1,2})-(\d{1,2})$/.exec(trimmed);
  if (iso) return buildDate(Number(iso[1]), Number(iso[2]), Number(iso[3]));

  const local = /^(\d{1,2})[/-](\d{1,2})[/-](\d{4})$/.exec(trimmed);
  if (local) return buildDate(Number(local[3]), Number(local[2]), Number(local[1]));

  if (/^\d{4}-\d{2}-\d{2}[T ]/.test(trimmed)) {
    const parsed = new Date(trimmed);
    if (!Number.isNaN(parsed.getTime())) return parsed.toISOString().slice(0, 10);
  }

  throw new Error("Fecha inválida");
}

function buildDate(year: number, month: number, day: number): string {
  const date = new Date(Date.UTC(year, month - 1, day));
  if (date.getUTCMonth() !== month - 1 || date.getUTCDate() !== day) {
    throw new Error("Fecha inexistente");
  }
  return date.toISOString().slice(0, 10);
}
