package com.lotfi.tv

import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class IPTVSettingsActivity : ComponentActivity() {

    private lateinit var serverInput: EditText
    private lateinit var usernameInput: EditText
    private lateinit var passwordInput: EditText

    companion object {
        private const val PREFS_NAME = "lotfi_tv_settings"
        private const val KEY_SERVER = "iptv_server"
        private const val KEY_USERNAME = "iptv_username"
        private const val KEY_PASSWORD = "iptv_password"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(28, 36, 28, 28)
            setBackgroundColor(0xFF0B0B0D.toInt())
        }

        val title = TextView(this).apply {
            text = "إعداد اتصال IPTV"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(0xFFE31B2B.toInt())
        }

        val description = TextView(this).apply {
            text = "أدخل بيانات اشتراكك للاتصال بخادم البث."
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(0xFFF5F5F5.toInt())
        }

        serverInput = createInput(
            "عنوان الخادم",
            InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_URI
        )

        usernameInput = createInput(
            "اسم المستخدم",
            InputType.TYPE_CLASS_TEXT
        )

        passwordInput = createInput(
            "كلمة المرور",
            InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_PASSWORD
        )

        serverInput.setText(prefs.getString(KEY_SERVER, ""))
        usernameInput.setText(prefs.getString(KEY_USERNAME, ""))

        val saveButton = Button(this).apply {
            text = "حفظ بيانات الاتصال"
            setOnClickListener {
                saveSettings()
            }
        }

        val clearButton = Button(this).apply {
            text = "مسح بيانات الاتصال"
            setOnClickListener {
                prefs.edit()
                    .remove(KEY_SERVER)
                    .remove(KEY_USERNAME)
                    .remove(KEY_PASSWORD)
                    .apply()

                serverInput.text.clear()
                usernameInput.text.clear()
                passwordInput.text.clear()

                Toast.makeText(
                    this@IPTVSettingsActivity,
                    "تم مسح بيانات الاتصال",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        root.addView(title)
        addSpace(root, 16)
        root.addView(description)
        addSpace(root, 28)
        root.addView(serverInput)
        addSpace(root, 12)
        root.addView(usernameInput)
        addSpace(root, 12)
        root.addView(passwordInput)
        addSpace(root, 24)
        root.addView(saveButton)
        root.addView(clearButton)

        setContentView(root)
    }

    private fun createInput(
        hintText: String,
        type: Int
    ): EditText {
        return EditText(this).apply {
            hint = hintText
            inputType = type
            textSize = 16f
            setSingleLine(true)
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFFB8B8C0.toInt())
        }
    }

    private fun addSpace(
        layout: LinearLayout,
        height: Int
    ) {
        layout.addView(
            android.view.View(this),
            LinearLayout.LayoutParams(1, height)
        )
    }

    private fun saveSettings() {
        val server = serverInput.text.toString()
            .trim()
            .trimEnd('/')

        val username = usernameInput.text.toString().trim()
        val password = passwordInput.text.toString()

        if (server.isBlank() ||
            username.isBlank() ||
            password.isBlank()
        ) {
            showMessage("يرجى ملء جميع الحقول")
            return
        }

        if (!server.startsWith("http://") &&
            !server.startsWith("https://")
        ) {
            showMessage("عنوان الخادم غير صحيح")
            return
        }

        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .edit()
            .putString(KEY_SERVER, server)
            .putString(KEY_USERNAME, username)
            .putString(KEY_PASSWORD, password)
            .apply()

        showMessage("تم حفظ بيانات الاتصال بنجاح")
        finish()
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }
}
