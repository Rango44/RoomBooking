package com.example.roombookingapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class man_01_dashboard extends AppCompatActivity {

    private RecyclerView nextMeetingsRecyclerView;
    private RequestSlotAdapter adapter;
    private final List<RequestSlot> meetingList = new ArrayList<>();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.man_01_dashboard);

        nextMeetingsRecyclerView = findViewById(R.id.nextMeetingsRecyclerView);
        nextMeetingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestSlotAdapter(meetingList);
        nextMeetingsRecyclerView.setAdapter(adapter);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(this, auth_01_select.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });


        Button btnAccount = findViewById(R.id.btnAccount);
        btnAccount.setOnClickListener(v -> {
            Intent logoutIntent = new Intent(this, auth_01_select.class);
            logoutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(logoutIntent);
            finish();
        });

        Button btnSearch = findViewById(R.id.btnSearch);
        btnSearch.setOnClickListener(v -> {
            Intent intent = new Intent(this, emp_02_search.class);
            startActivity(intent);
        });

        Button btnRequests = findViewById(R.id.btnRequests);
        btnRequests.setOnClickListener(v -> {
            Intent intent = new Intent(this, man_05_approvals.class);
            startActivity(intent);
        });

        Button btnUsers = findViewById(R.id.btnUsers);
        btnUsers.setOnClickListener(v -> {
            Intent intent = new Intent(this, man_06_users.class);
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNextMeetings();
    }



    private void loadNextMeetings() {
        String username = getSharedPreferences("UserSession", MODE_PRIVATE).getString("username", "");
        executorService.execute(() -> {
            try (DatabaseHelper dbHelper = new DatabaseHelper(this)) {
                List<RequestSlot> bookings = dbHelper.getUserBookings(username);
                List<RequestSlot> activeMeetings = new ArrayList<>();
                for (RequestSlot slot : bookings) {
                    if ("Approved".equalsIgnoreCase(slot.status)) {
                        activeMeetings.add(slot);
                    }
                }

                runOnUiThread(() -> {
                    meetingList.clear();
                    meetingList.addAll(activeMeetings);
                    adapter.notifyDataSetChanged();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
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
