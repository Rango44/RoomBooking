package com.example.roombookingapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class emp_04_book extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.emp_04_book);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            finish();
        });

        Button btnAccount = findViewById(R.id.btnAccount);
        btnAccount.setOnClickListener(v -> {
            finish();
        });

        Intent intent = getIntent();
        String roomName = intent.getStringExtra("roomName");
        String roomType = intent.getStringExtra("roomType");
        String date = intent.getStringExtra("date");
        String timeSlot = intent.getStringExtra("timeSlot");
        String[] parts= timeSlot.split(" - ");
        String startTime = parts[0];
        String EndTime = parts[1];

        TextView tvRoomName = findViewById(R.id.tvRoomName);
        TextView tvRoomType = findViewById(R.id.tvRoomType);
        TextView tvDate = findViewById(R.id.tvDate);
        TextView tvStartTime = findViewById(R.id.tvStartTime);
        TextView tvEndTime = findViewById(R.id.tvEndTime);

        tvRoomName.setText(roomName);
        tvRoomType.setText(roomType);
        tvDate.setText(date);
        tvStartTime.setText(startTime);
        tvEndTime.setText(EndTime);


        Button btnBook = findViewById(R.id.btnBook);
        btnBook.setOnClickListener(v -> {

            boolean missingData = true;

                    if (missingData == false) {
                        Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Booking confirmed", Toast.LENGTH_SHORT).show();

                        Intent intent2 = new Intent(this, emp_01_dashboard.class);
                        startActivity(intent2);
                    }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}