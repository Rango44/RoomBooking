package com.example.roombookingapplication;

import android.content.Intent;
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
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class man_05_approvals extends BaseActivity {

    private RecyclerView requestSlotView;
    private RequestSlotAdapter adapter;
    private final List<RequestSlot> requestList = new ArrayList<>();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.man_05_approvals);

        requestSlotView = findViewById(R.id.requestSlotView);
        requestSlotView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestSlotAdapter(requestList);
        requestSlotView.setAdapter(adapter);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        Button btnAccount = findViewById(R.id.btnAccount);
        btnAccount.setOnClickListener(v -> {
            Intent logoutIntent = new Intent(this, auth_01_select.class);
            logoutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(logoutIntent);
            finish();
        });

        Button btnApprove = findViewById(R.id.btnApprove);
        btnApprove.setOnClickListener(v -> {
            RequestSlot selected = adapter.getSelectedSlot();

            if (selected == null) {
                Toast.makeText(this, "Please select a request first", Toast.LENGTH_SHORT).show();
                return;
            }
            if ("Cancel pending".equalsIgnoreCase(selected.status)) {
                updateStatus(selected.id, "Cancelled");
            } else if ("Cancelled".equalsIgnoreCase(selected.status)) {
                Toast.makeText(this, "Can't approve a cancelled request", Toast.LENGTH_SHORT).show();
            }

            else {
                updateStatus(selected.id, "Approved");
            }
        });

        Button btnDetails = findViewById(R.id.btnDetails);
        btnDetails.setOnClickListener(v -> {
            RequestSlot selected = adapter.getSelectedSlot();
            if (selected == null) {
                Toast.makeText(this, "Please select a request first", Toast.LENGTH_SHORT).show();
                return;
            }

            // popup modal with all booking details
            new AlertDialog.Builder(this)
                    .setTitle("Request Details")
                    .setMessage("Employee: " + selected.username + " | " + selected.fname + " " + selected.lname +
                            "\nRoom: " + RequestSlotAdapter.getRoomWithType(selected.roomName) +
                            "\nDate: " + selected.date +
                            "\nTime: " + selected.timeSlot +
                            "\nNotes: " + selected.notes +
                            "\nStatus: " + selected.status)
                    .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                    .setNeutralButton("Delete Request", (dialog, which) -> {
                        executorService.execute(() -> {
                            try (DatabaseHelper dbHelper = new DatabaseHelper(this)) {
                                boolean success = dbHelper.deleteBooking(selected.id);
                                runOnUiThread(() -> {
                                    if (success) {
                                        Toast.makeText(this, "Booking deleted", Toast.LENGTH_SHORT).show();
                                        loadAllRequests();
                                    } else {
                                        Toast.makeText(this, "Failed to delete booking", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            } catch (Exception e) {
                                e.printStackTrace();
                                runOnUiThread(() -> Toast.makeText(this, "Error deleting booking", Toast.LENGTH_SHORT).show());
                            }
                        });
                    })
                    .show();
        });

        Button btnReject = findViewById(R.id.btnReject);
        btnReject.setOnClickListener(v -> {
            RequestSlot selected = adapter.getSelectedSlot();
            if (selected == null) {
                Toast.makeText(this, "Please select a request first", Toast.LENGTH_SHORT).show();
                return;
            }

            if ("Cancel pending".equalsIgnoreCase(selected.status)) {
                updateStatus(selected.id, "Approved"); // if a request is pending cancellation, manager rejecting it makes it approved
            } else if ("Cancelled".equalsIgnoreCase(selected.status)) {
                Toast.makeText(this, "Can't reject a cancelled request", Toast.LENGTH_SHORT).show();
            }

            else {
                updateStatus(selected.id, "Rejected"); // deny request if not pending cancellation
            }
        });

        loadAllRequests();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadAllRequests() {
        executorService.execute(() -> {
            try (DatabaseHelper dbHelper = new DatabaseHelper(this)) {
                List<RequestSlot> fetchedRequests = dbHelper.getAllBookings();

                runOnUiThread(() -> {
                    requestList.clear();
                    requestList.addAll(fetchedRequests);
                    adapter.notifyDataSetChanged();
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error loading requests", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void updateStatus(int bookingId, String newStatus) {
        executorService.execute(() -> {
            try (DatabaseHelper dbHelper = new DatabaseHelper(this)) {
                boolean success = dbHelper.updateBookingStatus(bookingId, newStatus);

                runOnUiThread(() -> {
                    if (success) {
                        Toast.makeText(this, "Booking " + newStatus, Toast.LENGTH_SHORT).show();
                        loadAllRequests();
                    } else {
                        Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error updating status", Toast.LENGTH_SHORT).show());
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
