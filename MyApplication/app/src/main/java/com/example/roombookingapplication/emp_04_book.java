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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class emp_04_book extends BaseActivity {

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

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
            Intent logoutIntent = new Intent(this, auth_01_select.class);
            logoutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(logoutIntent);
            finish();
        });

        Intent intent = getIntent();
        String roomName = intent.getStringExtra("roomName");
        String roomType = intent.getStringExtra("roomType");
        String date = intent.getStringExtra("date");
        String timeSlot = intent.getStringExtra("timeSlot");
        String username = intent.getStringExtra("username");
        String fname = intent.getStringExtra("fname");
        String lname = intent.getStringExtra("lname");

        String[] parts= timeSlot.split(" - ");
        String startTime = parts[0];
        String EndTime = parts[1];

        SimpleDateFormat in = new SimpleDateFormat("d/M/yyyy", Locale.getDefault());
        SimpleDateFormat out = new SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault());

        String longDate = date; // default date format
        try {
            longDate = out.format(in.parse(date)); // convert to long date format
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }

        TextView tvRoomName = findViewById(R.id.tvRoomName);
        TextView tvRoomType = findViewById(R.id.tvRoomType);
        TextView tvDate = findViewById(R.id.tvDate);
        TextView tvStartTime = findViewById(R.id.tvStartTime);
        TextView tvEndTime = findViewById(R.id.tvEndTime);

        tvRoomName.setText(roomName);
        tvRoomType.setText(roomType);
        tvDate.setText(longDate);
        tvStartTime.setText(startTime);
        tvEndTime.setText(EndTime);

        TextView notes = findViewById(R.id.etNotes);

        Button btnBook = findViewById(R.id.btnBook);
        btnBook.setOnClickListener(v -> {
            String notesText = notes.getText().toString();
            if (notesText.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {
                executorService.execute(() -> {
                    try (DatabaseHelper dbHelper = new DatabaseHelper(this)) {
                        String slotStatus = dbHelper.isRoomBooked(roomName, date, timeSlot, username);
                        if (!"Available".equalsIgnoreCase(slotStatus)) {
                            runOnUiThread(() -> Toast.makeText(this, "This slot has already been booked by someone else!", Toast.LENGTH_LONG).show());
                            return;
                        }

                        boolean success = dbHelper.addBooking(roomName, date, timeSlot, notesText, username, fname, lname, "Pending");
                        runOnUiThread(() -> {
                            if (success) {
                                Toast.makeText(this, "Booking confirmed", Toast.LENGTH_SHORT).show();

                                Intent intent2 = new Intent(this, emp_01_dashboard.class);
                                intent2.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // prevent users returning to this page with back button after submitting
                                startActivity(intent2);
                                finish();
                            } else {
                                Toast.makeText(this, "Booking failed", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> Toast.makeText(this, "Error processing booking", Toast.LENGTH_SHORT).show());
                    }
                });
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPadding = Math.max(systemBars.bottom, imeInsets.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomPadding);
            return insets;
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
