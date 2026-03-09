package com.example.telefonia

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsManager
import android.telephony.TelephonyManager
import android.util.Log

class CallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Verificamos que la acción sea la de cambio de estado del teléfono
        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

            Log.d("CallReceiver", "Estado: $state, Número: $incomingNumber")

            // Solo actuamos si el teléfono está sonando
            if (state == TelephonyManager.EXTRA_STATE_RINGING) {
                val prefs = context.getSharedPreferences("AutoResponsePrefs", Context.MODE_PRIVATE)
                
                // Verificamos si la respuesta automática está activada
                val isEnabled = prefs.getBoolean("isEnabled", true)
                if (!isEnabled) return

                val targetNumber = prefs.getString("targetNumber", "") ?: ""
                val responseMessage = prefs.getString("responseMessage", "Estoy ocupado, te llamo luego.") ?: ""

                // Comprobamos si el número entrante coincide con el configurado
                // Usamos contains para manejar posibles formatos (+52, etc)
                if (incomingNumber != null && targetNumber.isNotEmpty() && incomingNumber.contains(targetNumber)) {
                    Log.d("CallReceiver", "Número coincide. Enviando SMS...")
                    sendSms(context, incomingNumber, responseMessage)
                }
            }
        }
    }

    private fun sendSms(context: Context, phoneNumber: String, message: String) {
        try {
            // Usamos el método moderno para obtener el SmsManager
            val smsManager: SmsManager = context.getSystemService(SmsManager::class.java)
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            Log.d("CallReceiver", "SMS enviado con éxito a $phoneNumber")
        } catch (e: Exception) {
            Log.e("CallReceiver", "Error al enviar SMS: ${e.message}")
        }
    }
}
