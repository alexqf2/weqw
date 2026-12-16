package com.kiaplay.btcheck

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothProfile
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * App de un solo propósito: averiguar si esta tablet puede recibir audio por
 * Bluetooth (perfil A2DP "sink", el mismo que usan los parlantes y radios de
 * carro). No usa nada de Apple/CarPlay/AirPlay — solo Bluetooth estándar.
 *
 * Si el resultado dice "SOPORTADO": tu iPhone podría emparejarse con la
 * tablet como si fuera un parlante Bluetooth y el audio saldría solo, sin
 * atajos ni apps extra en el iPhone.
 *
 * Si dice "NO SOPORTADO": el Android de esta tablet (tal como vino de
 * fábrica) no trae esa pieza, y esta vía quedaría descartada para este
 * hardware en concreto.
 */
class MainActivity : Activity() {

    // BluetoothProfile.A2DP_SINK es un valor "oculto" del SDK público pero
    // es solo un número entero documentado desde hace años: 11.
    private val A2DP_SINK = 11

    private lateinit var log: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var resultadoListo = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val titulo = TextView(this).apply {
            text = "KiaPlay · Diagnóstico Bluetooth"
            textSize = 20f
        }

        val btnProbar = Button(this).apply {
            text = "Probar si la tablet puede recibir audio (A2DP sink)"
            setOnClickListener { ejecutarPrueba() }
        }

        log = TextView(this).apply {
            textSize = 13f
            setPadding(0, 24, 0, 0)
        }

        root.addView(titulo)
        root.addView(btnProbar)
        root.addView(log)

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)

        escribir(infoDispositivo())
    }

    private fun infoDispositivo(): String {
        return "Dispositivo: ${Build.MANUFACTURER} ${Build.MODEL}\n" +
            "Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
            "ROM: ${Build.DISPLAY}\n\n" +
            "Toca el botón para iniciar la prueba."
    }

    private fun escribir(texto: String) {
        log.text = texto
    }

    private fun ejecutarPrueba() {
        resultadoListo = false
        val adapter = BluetoothAdapter.getDefaultAdapter()
        if (adapter == null) {
            escribir("Este dispositivo no tiene adaptador Bluetooth. No se puede continuar.")
            return
        }
        if (!adapter.isEnabled) {
            escribir("Bluetooth está apagado. Actívalo en Ajustes y vuelve a tocar el botón.")
            return
        }

        escribir(infoDispositivo() + "\n\nConsultando perfil A2DP sink (código $A2DP_SINK)...")

        var proxyObtenido = false

        val listener = object : BluetoothProfile.ServiceListener {
            override fun onServiceConnected(profile: Int, proxy: BluetoothProfile?) {
                proxyObtenido = true
                resultadoListo = true
                val dispositivos = try {
                    proxy?.connectedDevices?.size ?: 0
                } catch (_: Throwable) {
                    -1
                }
                escribir(
                    infoDispositivo() + "\n\n" +
                        "RESULTADO: SOPORTADO ✅\n\n" +
                        "Esta tablet SÍ puede actuar como receptor de audio Bluetooth " +
                        "(parlante). Dispositivos ya conectados a ese perfil: $dispositivos.\n\n" +
                        "Siguiente paso: lo integro a KiaPlay para que tu iPhone se empareje " +
                        "y la música salga sola, sin atajos."
                )
                try { adapter.closeProfileProxy(profile, proxy) } catch (_: Throwable) {}
            }

            override fun onServiceDisconnected(profile: Int) {}
        }

        val llamadaOk = try {
            adapter.getProfileProxy(this, listener, A2DP_SINK)
        } catch (e: Throwable) {
            escribir(infoDispositivo() + "\n\nError al consultar el perfil: ${e.javaClass.simpleName}: ${e.message}")
            return
        }

        if (!llamadaOk) {
            escribir(
                infoDispositivo() + "\n\n" +
                    "RESULTADO: NO SOPORTADO ❌\n\n" +
                    "El sistema Android de esta tablet rechazó la consulta del perfil " +
                    "receptor de audio de entrada. Es lo normal en la mayoría de tablets " +
                    "de consumo (están hechas para ENVIAR audio a audífonos/parlantes, " +
                    "no para recibirlo)."
            )
            return
        }

        // Si en 4 segundos no llegó onServiceConnected, el perfil no existe en este build.
        handler.postDelayed({
            if (!resultadoListo) {
                escribir(
                    infoDispositivo() + "\n\n" +
                        "RESULTADO: NO SOPORTADO ❌\n\n" +
                        "La consulta se aceptó pero nunca respondió (tiempo agotado). " +
                        "Esto también indica que el Android de esta tablet no trae el " +
                        "servicio de Bluetooth 'sink' instalado."
                )
            }
        }, 4000L)
    }
}
