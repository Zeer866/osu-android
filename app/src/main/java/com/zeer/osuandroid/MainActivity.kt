package com.zeer.osuandroid

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("zeer_osu", MODE_PRIVATE) }
    private lateinit var serverInput: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(13, 16, 35)
        window.navigationBarColor = Color.rgb(13, 16, 35)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 34, 24, 24)
            setBackgroundColor(Color.rgb(13, 16, 35))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        scroll.addView(content)

        content.addView(TextView(this).apply {
            text = "ZEER  /  osu!"
            textSize = 29f
            setTextColor(Color.rgb(130, 170, 255))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }, rowParams(64))

        content.addView(TextView(this).apply {
            text = "ANDROID SERVER COMPANION"
            textSize = 11f
            letterSpacing = 0.18f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }, rowParams(38))

        content.addView(TextView(this).apply {
            text = "Servidor"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 26, 0, 8)
        }, rowParams(48))

        serverInput = EditText(this).apply {
            hint = "https://tu-servidor.example"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 15f
            setSingleLine(true)
            setPadding(16, 12, 16, 12)
            setBackgroundColor(Color.rgb(35, 41, 68))
            setText(prefs.getString("server", "") ?: "")
        }
        content.addView(serverInput, rowParams(58))

        content.addView(makeButton("GUARDAR SERVIDOR") {
            val value = serverInput.text.toString().trim().trimEnd('/')
            if (!isValidHttpsUrl(value)) showStatus("Escribe una dirección HTTPS válida.")
            else {
                prefs.edit().putString("server", value).apply()
                showStatus("Servidor guardado en este dispositivo.")
            }
        }, rowParams(54))

        content.addView(makeButton("PROBAR CONEXIÓN") {
            val value = serverInput.text.toString().trim().trimEnd('/')
            if (!isValidHttpsUrl(value)) {
                showStatus("Necesitas una dirección HTTPS válida.")
            } else {
                showStatus("Comprobando servidor…")
                Thread {
                    val result = try {
                        val connection = (URL(value).openConnection() as HttpURLConnection).apply {
                            requestMethod = "GET"
                            connectTimeout = 7000
                            readTimeout = 7000
                            instanceFollowRedirects = true
                        }
                        val code = connection.responseCode
                        connection.disconnect()
                        "El servidor respondió con HTTP $code."
                    } catch (error: Exception) {
                        "No se pudo conectar: " + error.javaClass.simpleName
                    }
                    runOnUiThread { showStatus(result) }
                }.start()
            }
        }, rowParams(54))

        content.addView(makeButton("ABRIR CLIENTE osu!") {
            val packages = listOf("sh.ppy.osulazer", "ru.nsu.ccfit.zuev.osu")
            val launchIntent = packages.firstNotNullOfOrNull { packageName ->
                packageManager.getLaunchIntentForPackage(packageName)
            }
            if (launchIntent != null) startActivity(launchIntent)
            else showStatus("No encontré un cliente osu! compatible instalado.")
        }, rowParams(54))

        status = TextView(this).apply {
            text = "Listo. Configura tu servidor para comenzar."
            textSize = 13f
            setTextColor(Color.rgb(190, 205, 235))
            gravity = Gravity.CENTER
            setPadding(8, 18, 8, 18)
        }
        content.addView(status, rowParams(ViewGroup.LayoutParams.WRAP_CONTENT))

        content.addView(TextView(this).apply {
            text = "AVISO DE ESTA VERSIÓN\nEsta primera versión Android guarda la dirección del servidor, comprueba si responde y permite abrir un cliente instalado. Todavía no modifica el tráfico del juego ni reproduce la inyección de Titanic! Hook de Windows."
            textSize = 12f
            setTextColor(Color.rgb(155, 164, 190))
            setPadding(14, 18, 14, 18)
            setBackgroundColor(Color.rgb(25, 30, 51))
        }, rowParams(ViewGroup.LayoutParams.WRAP_CONTENT))

        page.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(page)
    }

    private fun isValidHttpsUrl(value: String): Boolean = try {
        val uri = Uri.parse(value)
        uri.scheme == "https" && !uri.host.isNullOrBlank()
    } catch (_: Exception) { false }

    private fun showStatus(message: String) { status.text = message }

    private fun rowParams(height: Int) = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, height
    ).apply { bottomMargin = 10 }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 13f
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(62, 91, 190))
        isAllCaps = false
        setOnClickListener { action() }
    }
}
