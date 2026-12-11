package ar.edu.utn.frba.expendinator.data.remote

import android.content.Context
import ar.edu.utn.frba.ExpendinatorApp.widget.ExpendinatorWidget
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import io.ktor.client.request.headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

object ApiClient {

    var baseUrl: String = "http://10.0.2.2:3000"

    @Volatile
    var authToken: String? = null
        set(value) {
            field = value
            // Guardar en SharedPreferences cada vez que cambie
            appContext?.let { context ->
                val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
                prefs.edit().putString("auth_token", value).apply()
            }
        }

    private var appContext: Context? = null

    /**
     * Debe ser llamado desde Application.onCreate()
     */
    fun init(context: Context) {
        appContext = context.applicationContext
        // Cargar el token guardado
        val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        authToken = prefs.getString("auth_token", null)
    }

    /**
     * Cerrar sesión (limpiar token y lo que muestra el widget)
     */
    fun logout() {
        authToken = null
        appContext?.let { ExpendinatorWidget.clearData(it) }
    }

    /**
     * Verificar si hay sesión activa
     */
    fun isLoggedIn(): Boolean = !authToken.isNullOrEmpty()

    private val _sessionExpired = MutableStateFlow(false)

    /** Pasa a true cuando el servidor rechaza el token guardado (venció o ya no es válido). */
    val sessionExpired = _sessionExpired.asStateFlow()

    fun sessionExpiredHandled() {
        _sessionExpired.value = false
    }

    private val sessionExpiry = createClientPlugin("SessionExpiry") {
        onResponse { response ->
            val sentToken = response.call.request.headers[HttpHeaders.Authorization]
            // Solo cuenta si el rechazado es el token actual: un 401 del login (contraseña mal)
            // o la respuesta atrasada de una sesión anterior no cierran nada.
            if (response.status == HttpStatusCode.Unauthorized && authToken != null &&
                sentToken == "Bearer $authToken"
            ) {
                logout()
                _sessionExpired.value = true
            }
        }
    }

    val client = HttpClient(CIO) {
        install(sessionExpiry)
        engine {
            // El escaneo con IA puede tardar varios segundos
            requestTimeout = 60_000
        }
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    prettyPrint = false
                }
            )
        }
        install(DefaultRequest) {
            headers {
                ApiClient.authToken?.let { token ->
                    set("Authorization", "Bearer $token")
                }
            }
        }
    }
}