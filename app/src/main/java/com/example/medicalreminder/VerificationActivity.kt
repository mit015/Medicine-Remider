package com.example.medicalreminder

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class VerificationActivity : AppCompatActivity() {

    private lateinit var otpBoxes: Array<EditText>
    private lateinit var tvTimer: TextView
    private lateinit var tvResend: TextView
    private lateinit var etNewPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnReset: Button
    private lateinit var btnBack: ImageView
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verification)

        btnBack          = findViewById(R.id.btnBack)
        tvTimer          = findViewById(R.id.tvTimer)
        tvResend         = findViewById(R.id.tvResend)
        etNewPassword    = findViewById(R.id.etNewPassword)
        etConfirmPassword= findViewById(R.id.etConfirmPassword)
        btnReset         = findViewById(R.id.btnReset)

        otpBoxes = arrayOf(
            findViewById(R.id.etOtp1),
            findViewById(R.id.etOtp2),
            findViewById(R.id.etOtp3),
            findViewById(R.id.etOtp4)
        )

        setupOtpBoxes()
        startCountdownTimer()

        btnBack.setOnClickListener { finish() }

        tvResend.setOnClickListener {
            if (tvResend.isEnabled) {
                startCountdownTimer()
                otpBoxes.forEach { it.text.clear() }
                otpBoxes[0].requestFocus()
                Toast.makeText(this, "✅ Code resent to your email!", Toast.LENGTH_SHORT).show()
            }
        }

        btnReset.setOnClickListener {
            val otp      = otpBoxes.joinToString("") { it.text.toString() }
            val newPass  = etNewPassword.text.toString()
            val confPass = etConfirmPassword.text.toString()

            when {
                otp.length < 4 ->
                    Toast.makeText(this, "Please enter the 4-digit code", Toast.LENGTH_SHORT).show()

                newPass.isEmpty() || confPass.isEmpty() ->
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()

                newPass.length < 6 ->
                    Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()

                newPass != confPass ->
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()

                else -> {
                    Toast.makeText(this, "🎉 Password reset successfully!", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })
                    finish()
                }
            }
        }
    }

    private fun setupOtpBoxes() {
        for (i in otpBoxes.indices) {
            otpBoxes[i].addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    if ((s?.length ?: 0) == 1 && i < otpBoxes.size - 1) {
                        otpBoxes[i + 1].requestFocus()
                    }
                }
            })

            otpBoxes[i].setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_DEL && event.action == KeyEvent.ACTION_DOWN) {
                    if (otpBoxes[i].text.isEmpty() && i > 0) {
                        otpBoxes[i - 1].apply {
                            requestFocus()
                            text.clear()
                        }
                        return@setOnKeyListener true
                    }
                }
                false
            }
        }
    }

    private fun startCountdownTimer() {
        countDownTimer?.cancel()
        tvResend.isEnabled = false
        tvResend.alpha = 0.4f

        countDownTimer = object : CountDownTimer(60_000, 1_000) {
            override fun onTick(millisUntilFinished: Long) {
                val sec = (millisUntilFinished / 1000).toInt()
                tvTimer.text = "Resend code in ${sec}s"
            }
            override fun onFinish() {
                tvTimer.text = "Didn't receive the code?"
                tvResend.isEnabled = true
                tvResend.alpha = 1.0f
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
