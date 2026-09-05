package io.github.asteriskdevv.bloodmap

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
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

class RegisterActivity : AppCompatActivity() {
    private var role: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val spinner = findViewById<Spinner>(R.id.spinner)
        val dropdownItems = arrayOf<String?>("user", "manager")
        val adapter = ArrayAdapter<String?>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            dropdownItems
        )
        spinner.setAdapter(adapter)
        spinner.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                role = parent.getItemAtPosition(position) as String
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        })

        val register = findViewById<Button>(R.id.register)
        register.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val idField = findViewById<EditText>(R.id.id)
                val pwField = findViewById<EditText>(R.id.password)
                val id = idField.getText().toString()
                val pw = pwField.getText().toString()
                if (!id.isEmpty() || !pw.isEmpty() || !role!!.isEmpty() || role != null) {
//                    register(id, pw, role)
                } else {
                    Toast.makeText(this@RegisterActivity, "The field is empty.", Toast.LENGTH_SHORT)
                        .show()
                    return
                }
            }
        })
    }

//    fun register(id: String?, pw: String?, role: String?) {
//        val client = OkHttpClient()
//        val url = "http://10.0.2.2:3000/register"
//        val jsonObject = JSONObject()
//        try {
//            jsonObject.put("id", id)
//            jsonObject.put("pw", pw)
//            jsonObject.put("role", role)
//        } catch (e: JSONException) {
//            e.printStackTrace()
//            return
//        }
//
//        val requestBody = RequestBody.create(parse.parse("application/json"), jsonObject.toString())
//        val request = Request.Builder().url(url).post(requestBody).build()
//        client.newCall(request).enqueue(object : Callback {
//            override fun onFailure(call: Call?, e: IOException) {
//                runOnUiThread(Runnable {
//                    Toast.makeText(
//                        this@RegisterActivity,
//                        "A network error occurred." + e.message,
//                        Toast.LENGTH_SHORT
//                    ).show()
//                })
//            }
//
//            @Throws(IOException::class)
//            override fun onResponse(call: Call?, response: Response) {
//                if (response.isSuccessful) {
//                    runOnUiThread(Runnable {
//                        Toast.makeText(
//                            this@RegisterActivity,
//                            "Registration succeed.",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                    finish()
//                } else if (response.code == 409) {
//                    runOnUiThread(Runnable {
//                        Toast.makeText(
//                            this@RegisterActivity,
//                            "Given credentials already exists.",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                } else {
//                    runOnUiThread(Runnable {
//                        Toast.makeText(
//                            this@RegisterActivity,
//                            "An error occurred" + response.code + response.message,
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                }
//                response.body!!.close()
//            }
//        })
//    }
}