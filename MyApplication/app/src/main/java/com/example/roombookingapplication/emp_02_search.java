package com.example.roombookingapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class emp_02_search extends AppCompatActivity {

    private String role;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.emp_02_search);

        role = getSharedPreferences("UserSession", MODE_PRIVATE).getString("role", "");

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        com.google.android.material.button.MaterialButton btnAccount = findViewById(R.id.btnAccount);
        btnAccount.setOnClickListener(v -> {
            Intent intent = new Intent(this, auth_01_select.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        if ("Manager".equalsIgnoreCase(role)) {
            btnAccount.setIconResource(R.drawable.baseline_manage_accounts_24);
        } else {
            btnAccount.setIconResource(R.drawable.baseline_person_24);
        }

        Button btnSem1 = findViewById(R.id.btnSem1);
        btnSem1.setOnClickListener(v -> openRoom("Seminar room", "Charles"));

        Button btnSem2 = findViewById(R.id.btnSem2);
        btnSem2.setOnClickListener(v -> openRoom("Seminar room", "Levinsky"));

        Button btnMeet1 = findViewById(R.id.btnMeet1);
        btnMeet1.setOnClickListener(v -> openRoom("Meeting room", "Rolle"));

        Button btnMeet2 = findViewById(R.id.btnMeet2);
        btnMeet2.setOnClickListener(v -> openRoom("Meeting room", "Babbage"));

        Button btnMeet3 = findViewById(R.id.btnMeet3);
        btnMeet3.setOnClickListener(v -> openRoom("Meeting room", "Smeaton"));

        Button btnMeet4 = findViewById(R.id.btnMeet4);
        btnMeet4.setOnClickListener(v -> openRoom("Meeting room", "Library"));

        Button btnMeet5 = findViewById(R.id.btnMeet5);
        btnMeet5.setOnClickListener(v -> openRoom("Meeting room", "Portland"));

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void openRoom(String type, String name) {
        Class<?> targetActivity = "Manager".equalsIgnoreCase(role) ? man_03_room.class : emp_03_room.class;
        Intent intent = new Intent(this, targetActivity);
        intent.putExtra("roomType", type);
        intent.putExtra("roomName", name);
        startActivity(intent);
    }
}