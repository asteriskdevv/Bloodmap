package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.R
import io.github.asteriskdevv.bloodmap.viewmodels.UpdateNameViewModel
import io.github.asteriskdevv.bloodmap.enums.AuthResult

@AndroidEntryPoint
class UpdateNameActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_update_name)
        val updateNameViewModel: UpdateNameViewModel by viewModels()

        updateNameViewModel.authActivityState.observe(this@UpdateNameActivity, Observer{ authState ->
            val result = authState!!.authResult
            val message = authState.message
            when(result) {
                AuthResult.AUTHORIZED -> {
                    val intent = Intent(this@UpdateNameActivity, MainActivity::class.java)
                    intent.flags = FLAG_ACTIVITY_CLEAR_TASK or FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                }
                AuthResult.UPDATE_FAILED -> {
                    Toast.makeText(this@UpdateNameActivity, message, Toast.LENGTH_LONG).show()
                }
                else -> { } // When AuthResult is REGISTRATION_FAILED or LOGIN_FAILED. Since they are irrelevant with update name,
                // no action will be taken.
            }
        })

        val updateBtn = findViewById<Button>(R.id.updateBtn)
        updateBtn.setOnClickListener {
            val name = findViewById<EditText>(R.id.name).text.trim().toString()
            if(name.isEmpty()) Toast.makeText(this@UpdateNameActivity, "Field is empty", Toast.LENGTH_SHORT).show()
            else updateNameViewModel.updateName(name)
        }
    }
}