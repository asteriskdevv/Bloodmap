package io.github.asteriskdevv.bloodmap

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RegisterActivity : AppCompatActivity() {
    private val registerViewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        registerViewModel.authState.observe(this, Observer { authState ->
            val result = authState!!.authResult
            val message = authState.message
            when(result) {
                AuthResult.AUTHORIZED -> {
                    val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                    intent.flags = FLAG_ACTIVITY_CLEAR_TASK or FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                }
                AuthResult.UPDATE_FAILED -> {
                    Toast.makeText(this@RegisterActivity, message, Toast.LENGTH_LONG).show()
                    val intent = Intent(this@RegisterActivity, UpdateNameActivity::class.java)
                    intent.flags = FLAG_ACTIVITY_CLEAR_TASK or FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                }
                AuthResult.REGISTRATION_FAILED -> {
                    Toast.makeText(this@RegisterActivity, message, Toast.LENGTH_LONG).show()
                }
                else -> {  } // When AuthResult is LOGIN_FAILED. However, it's irrelevant with RegisterActivity, and therefore no action will be taken.
            }
        })

        val register = findViewById<Button>(R.id.register)
        register.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val email = findViewById<EditText>(R.id.email).text.toString().trim()
                val pw = findViewById<EditText>(R.id.password).text.toString().trim()
                val name = findViewById<EditText>(R.id.name).text.toString().trim()
                if (email.isEmpty() || pw.isEmpty() || name.isEmpty()) {
                    Toast.makeText(this@RegisterActivity, "Field is empty.", Toast.LENGTH_SHORT)
                        .show()
                    return
                } else {
                    registerViewModel.register(email, pw, name)
                }
            }
        })
    }
}