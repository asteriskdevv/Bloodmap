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
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        val login = findViewById<Button>(R.id.loginBtn)
        login.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val email = findViewById<EditText>(R.id.email).text.toString().trim()
                val pw = findViewById<EditText>(R.id.password).text.toString().trim()
                if (email.isEmpty() || pw.isEmpty()) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Field is empty.",
                        Toast.LENGTH_SHORT
                    ).show()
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