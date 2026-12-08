import "dotenv/config";

/**
 * Única fuente de la clave que firma y verifica los tokens. Sin una clave propia el servidor
 * no arranca: una clave de respaldo escrita en el código permitiría falsificar sesiones.
 */
function readJwtSecret(): string {
  const secret = process.env.JWT_SECRET?.trim();
  if (!secret || secret === "cambiame") {
    throw new Error(
      "Falta JWT_SECRET en backend/.env. Generá uno con: " +
        "node -e \"console.log(require('crypto').randomBytes(32).toString('hex'))\""
    );
  }
  return secret;
}

export const JWT_SECRET = readJwtSecret();
