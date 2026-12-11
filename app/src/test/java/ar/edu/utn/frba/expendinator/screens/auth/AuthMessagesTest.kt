package ar.edu.utn.frba.expendinator.screens.auth

import org.junit.Assert.assertEquals
import org.junit.Test

class AuthMessagesTest {
    @Test
    fun explicaElRechazoEnCastellano() {
        assertEquals("Email o contraseña incorrectos.", loginErrorMessage(401))
        assertEquals("Ya existe una cuenta con ese email.", registerErrorMessage(400))
        assertEquals("No se pudo iniciar sesión (error 500). Probá de nuevo.", loginErrorMessage(500))
    }
}
