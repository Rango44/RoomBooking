package com.example.roombookingapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class auth_02_login extends BaseActivity {
    private EditText etUsername, etPassword;
    private String Role;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.auth_02_login);

        requestQueue = Volley.newRequestQueue(this);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        Role = getIntent().getStringExtra("Role");


        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            finish();
        });

        Button btnSubmit = findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> {

            String username = etUsername.getText().toString();
            String password = etPassword.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            authenticateUser(username, password);


        });



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPadding = Math.max(systemBars.bottom, imeInsets.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomPadding);
            return insets;
        });
    }
    private void authenticateUser(String username, String password) {
        String apiUrl = "http://10.240.72.28/comp2000/coursework/read_user/10930969/" + username;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, apiUrl, null, response -> {

            try {
                String storedPassword = response.getJSONObject("user").getString("password");
                String fname = response.getJSONObject("user").getString("firstname");
                String lname = response.getJSONObject("user").getString("lastname");
                String role = response.getJSONObject("user").getString("usertype");

                if (storedPassword.equals(password) && role.equalsIgnoreCase(Role)) {
                    Toast.makeText(this, "Welcome " + fname + " " + lname, Toast.LENGTH_LONG).show();
                    Intent intent;
                    if (role.equalsIgnoreCase("Employee")) {
                        intent = new Intent(this, emp_01_dashboard.class);
                    } else {
                        intent = new Intent(this, man_01_dashboard.class);
                    }

                    getSharedPreferences("UserSession", MODE_PRIVATE) //save username, name and role for use later
                            .edit()
                            .putString("username", username)
                            .putString("fname", fname)
                            .putString("lname", lname)
                            .putString("role", role)
                            .apply();

                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Incorrect details", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error authenticating user", Toast.LENGTH_SHORT).show();
            }
        },
                error -> { // volley/network error handling
                    error.printStackTrace();
                    if (error.networkResponse != null && error.networkResponse.statusCode == 404) { //if api cant find user
                        Toast.makeText(this, "Incorrect details", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Error connecting to api", Toast.LENGTH_SHORT).show();
                    }
                }

                );
        requestQueue.add(request);
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.stop();
        }
    }
}
