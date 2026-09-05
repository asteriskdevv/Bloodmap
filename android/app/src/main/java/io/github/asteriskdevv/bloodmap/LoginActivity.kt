package io.github.asteriskdevv.bloodmap

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        val login = findViewById<Button>(R.id.loginBtn)
        login.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val idField = findViewById<EditText>(R.id.id)
                val pwField = findViewById<EditText>(R.id.password)
                val id = idField.getText().toString()
                val pw = pwField.getText().toString()
                if (id.isEmpty() || pw.isEmpty()) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Either ID, Password is invalid, or is empty. Try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }
//                login(id, pw)
            }
        })

//        val register = findViewById<Button>(R.id.registerBtn)
//        register.setOnClickListener(object : View.OnClickListener {
//            override fun onClick(view: View?) {
//                val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
//                startActivity(intent)
//            }
//        })
    }

//    private fun login(id: String?, pw: String?) {
//        val client = OkHttpClient()
//        val url = "http://10.0.2.2:3000/login"
//        val jsonObject = JSONObject()
//        try {
//            jsonObject.put("id", id)
//            jsonObject.put("pw", pw)
//        } catch (e: JSONException) {
//            e.printStackTrace()
//            return
//        }
//        val requestBody = RequestBody.create(parse.parse("application/json"), jsonObject.toString())
//        val request = Request.Builder().url(url).post(requestBody).build()
//        client.newCall(request).enqueue(object : Callback {
//            fun onFailure(call: Call?, e: IOException) {
//                e.printStackTrace()
//                runOnUiThread(Runnable {
//                    Toast.makeText(
//                        this@LoginActivity,
//                        "A network error occurred:" + e.message,
//                        Toast.LENGTH_SHORT
//                    ).show()
//                })
//            }
//
//            @Throws(IOException::class)
//            fun onResponse(call: Call?, response: Response) {
//                if (response.isSuccessful) {
//                    try {
//                        val responseBody = response.body!!.string()
//                        val jsonResponse = JSONObject(responseBody)
//                        val role = jsonResponse.getString("role")
//
//                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
//                        intent.putExtra("role", role)
//                        intent.putExtra("id", id)
//                        startActivity(intent)
//                    } catch (e: Exception) {
//                        e.printStackTrace()
//                        runOnUiThread(Runnable {
//                            Toast.makeText(
//                                this@LoginActivity,
//                                "A network error occurred." + e.message,
//                                Toast.LENGTH_SHORT
//                            ).show()
//                        })
//                    }
//                } else if (response.code == 401) {
//                    runOnUiThread(Runnable {
//                        Toast.makeText(
//                            this@LoginActivity,
//                            response.message,
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                } else {
//                    runOnUiThread(Runnable {
//                        Toast.makeText(
//                            this@LoginActivity,
//                            "An error occurred: " + response.code + response.message,
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                }
//            }
//        })
//    }
}