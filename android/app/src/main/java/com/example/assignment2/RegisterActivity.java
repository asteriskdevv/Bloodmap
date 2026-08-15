package com.example.assignment2;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.assignment2.R;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import java.io.IOException;

public class RegisterActivity extends AppCompatActivity {

    private String role;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        Spinner spinner = findViewById(R.id.spinner);
        String[] dropdownItems = {"user", "manager"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, dropdownItems);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                role = (String) parent.getItemAtPosition(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        Button register = findViewById(R.id.register);
        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EditText idField = findViewById(R.id.id);
                EditText pwField = findViewById(R.id.password);
                String id = idField.getText().toString();
                String pw = pwField.getText().toString();
                if(!id.isEmpty() || !pw.isEmpty() || !role.isEmpty() || role != null) {
                    register(id, pw, role);
                } else {
                    Toast.makeText(RegisterActivity.this, "The field is empty.", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        });
    }

    public void register(String id, String pw, String role) {
        OkHttpClient client = new OkHttpClient();
        String url = "http://10.0.2.2:3000/register";
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("id", id);
            jsonObject.put("pw", pw);
            jsonObject.put("role", role);
        } catch(JSONException e) {
            e.printStackTrace();
            return;
        }

        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Request request = new Request.Builder().url(url).post(requestBody).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    Toast.makeText(RegisterActivity.this, "A network error occurred." + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    runOnUiThread(() -> {
                        Toast.makeText(RegisterActivity.this, "Registration succeed.", Toast.LENGTH_SHORT).show();
                    });
                    finish();
                } else if(response.code() == 409) {
                    runOnUiThread(() -> {
                        Toast.makeText(RegisterActivity.this, "Given credentials already exists.", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    runOnUiThread(() -> {
                        Toast.makeText(RegisterActivity.this, "An error occurred" + response.code() + response.message(), Toast.LENGTH_SHORT).show();
                    });
                }
                response.body().close();
            }
        });
    }
}