package ar.edu.utn.frba.expendinator.screens.auth

/** Lo que ve el usuario cuando el servidor rechaza el inicio de sesión o el registro. */
internal fun loginErrorMessage(status: Int): String =
    if (status == 401) "Email o contraseña incorrectos."
    else "No se pudo iniciar sesión (error $status). Probá de nuevo."

/** El 400 del registro, con los campos ya completos, significa que el email está en uso. */
internal fun registerErrorMessage(status: Int): String =
    if (status == 400) "Ya existe una cuenta con ese email."
    else "No se pudo crear la cuenta (error $status). Probá de nuevo."
