package io.github.asteriskdevv.bloodmap

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        loginViewModel.authState.observe(this@LoginActivity, Observer { authState ->
            val result = authState!!.authResult
            val message = authState.message
            when(result) {
                AuthResult.AUTHORIZED -> {
                    val intent = Intent(this@LoginActivity, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                AuthResult.LOGIN_FAILED -> {
                    Toast.makeText(this@LoginActivity, message, Toast.LENGTH_LONG).show()
                }
                else -> { } // When AuthResult is UPDATE_FAILED, or REGISTRATION FAILED. Since these are irrelevant with LoginActivity,
                // no action will be taken.
            }
        })

        val login = findViewById<Button>(R.id.loginBtn)
        login.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val email = findViewById<EditText>(R.id.email).text.toString().trim()
                val pw = findViewById<EditText>(R.id.password).text.toString().trim()
                if (email.isEmpty() || pw.isEmpty()) {
                    Toast.makeText(this@LoginActivity, "Field is empty.", Toast.LENGTH_SHORT).show()
                    return
                } else {
                    loginViewModel.login(email, pw)
                }
            }
        })

        val register = findViewById<Button>(R.id.registerBtn)
        register.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
                startActivity(intent)
            }
        })
    }
//
//    override fun onStart() {
//        super.onStart()
//        val currentUser = auth.currentUser
//        if(currentUser != null)
//            reload()
//    }
}