package com.example.roombookingapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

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

public class emp_05_requests extends AppCompatActivity {

    private RecyclerView requestSlotView;
    private RequestSlotAdapter adapter;
    private List<RequestSlot> requestList = new ArrayList<>();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

   private String username;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.emp_05_requests);

        username = getSharedPreferences("UserSession", MODE_PRIVATE).getString("username", "");

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            finish();
        });

        Button btnAccount = findViewById(R.id.btnAccount);
        btnAccount.setOnClickListener(v -> {
            finish();
        });

        Button btnCancel = findViewById(R.id.btnCancel);
                btnCancel.setOnClickListener(v -> {
                    RequestSlot chosenSlot = adapter.getSelectedSlot();

                    if (chosenSlot == null) {
                        Toast.makeText(this, "Please select a request to cancel", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Toast.makeText(this, "Request cancellation submitted", Toast.LENGTH_SHORT).show();
                });

        requestSlotView = findViewById(R.id.requestSlotView);
        requestSlotView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestSlotAdapter(requestList);
        requestSlotView.setAdapter(adapter);


        loadRequests();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }



    private void loadRequests() {
        executorService.execute(() -> {
            try {
                DatabaseHelper dbHelper = new DatabaseHelper(this);
                List<RequestSlot> threadRequestList = dbHelper.getUserBookings(username); // create new list from db

                runOnUiThread(() -> {
                    requestList.clear();
                    requestList.addAll(threadRequestList);
                    adapter.notifyDataSetChanged();
                });
            } catch (Exception e) {
                e.printStackTrace(); // log error
                runOnUiThread(() -> Toast.makeText(this, "Error loading requests", Toast.LENGTH_SHORT).show()); //notify user
            }
        });
        }

    @Override
    protected void onDestroy() { // close executor service when leaving the page/activity
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown(); // Shuts down the thread pool when the activity closes
        }
    }

    }
