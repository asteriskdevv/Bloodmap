package io.github.asteriskdevv.bloodmap

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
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
class RegisterActivity : AppCompatActivity() {
    private val registerViewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        registerViewModel.user.observe(this, Observer { user ->
            if(user == null) {} // alert authentication failure
            else {
                val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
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