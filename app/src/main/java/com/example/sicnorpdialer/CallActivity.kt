package com.example.sicnorpdialer

import android.os.Bundle
import android.telecom.Call
import android.telecom.VideoProfile
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CallActivity : AppCompatActivity() {

    private lateinit var tvCallerInfo: TextView
    private lateinit var tvCallStatus: TextView

    private val callCallback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            updateUI(state)
            if (state == Call.STATE_DISCONNECTED) {
                finish()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_call)

        tvCallerInfo = findViewById(R.id.tvCallerInfo)
        tvCallStatus = findViewById(R.id.tvCallStatus)
        val btnDecline: Button = findViewById(R.id.btnDecline)
        val btnAccept: Button = findViewById(R.id.btnAccept)
        val btnSicnorp: Button = findViewById(R.id.btnSicnorp)

        val call = MyInCallService.currentCall
        if (call == null) {
            finish()
            return
        }

        // Отображаем номер звонящего
        val number = call.details?.handle?.schemeSpecificPart ?: "Неизвестный номер"
        tvCallerInfo.text = number
        updateUI(call.state)
        call.registerCallback(callCallback)

        // Красная кнопка Decline (сбросить / отклонить)
        btnDecline.setOnClickListener {
            if (call.state == Call.STATE_RINGING) {
                call.reject(false, null)
            } else {
                call.disconnect()
            }
        }

        // Зеленая кнопка Accept (ответить)
        btnAccept.setOnClickListener {
            if (call.state == Call.STATE_RINGING) {
                call.answer(VideoProfile.STATE_AUDIO_ONLY)
            }
        }

        // Фиолетовая кнопка Sicnorp (удержание вызова)
        btnSicnorp.setOnClickListener {
            when (call.state) {
                Call.STATE_ACTIVE -> {
                    call.hold()
                    Toast.makeText(this, "Sicnorp: вызов на удержании", Toast.LENGTH_SHORT).show()
                }
                Call.STATE_HOLDING -> {
                    call.unhold()
                    Toast.makeText(this, "Sicnorp: возврат к разговору", Toast.LENGTH_SHORT).show()
                }
                Call.STATE_RINGING -> {
                    // Если звонок еще не принят — сначала принимаем, затем ставим на удержание
                    call.answer(VideoProfile.STATE_AUDIO_ONLY)
                    call.hold()
                    Toast.makeText(this, "Sicnorp: принято и поставлено на удержание", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun updateUI(state: Int) {
        tvCallStatus.text = when (state) {
            Call.STATE_RINGING -> "Входящий звонок..."
            Call.STATE_DIALING -> "Набор номера..."
            Call.STATE_ACTIVE -> "Идет разговор"
            Call.STATE_HOLDING -> "На удержании (Sicnorp)"
            Call.STATE_DISCONNECTED -> "Звонок завершен"
            else -> "Соединение..."
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        MyInCallService.currentCall?.unregisterCallback(callCallback)
    }
}
