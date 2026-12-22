import { onCall, HttpsError } from "firebase-functions/v2/https";

/** Callable mínima para comprobar Auth + Functions Emulator en la Fase 2. */
export const comprobarConexion = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Debes iniciar sesión para usar esta función.");
  }

  return {
    ok: true,
    uid: request.auth.uid,
    mensaje: "A Import Cargo Functions está disponible.",
  };
});
