package com.example.roombookingapplication;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class emp_02_search extends BaseActivity {

    private String role;
    private String roomName = "Charles";
    private String roomType = "Seminar room";

    private TimeSlotAdapter adapter;
    private final ArrayList<TimeSlot> timeSlots = new ArrayList<>();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.both_02_search);

        role = getSharedPreferences("UserSession", MODE_PRIVATE).getString("role", "");
        boolean manager = "Manager".equalsIgnoreCase(role);


        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        com.google.android.material.button.MaterialButton btnAccount = findViewById(R.id.btnAccount);
        btnAccount.setOnClickListener(v -> {
            Intent intent = new Intent(this, auth_01_select.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        if (manager) {
            btnAccount.setIconResource(R.drawable.baseline_manage_accounts_24);
            TextView textView = findViewById(R.id.textView);
            textView.setText(roomName + " " + roomType);
        } else {
            btnAccount.setIconResource(R.drawable.baseline_person_24);
        }

        //TABLET LAYOUT
        RecyclerView timeSlotView = findViewById(R.id.timeSlotView);
        if (timeSlotView != null) { //if the file has a timeslot recycler view (only present on tablet layout)
            timeSlotView.setLayoutManager(new LinearLayoutManager(this));
            adapter = new TimeSlotAdapter(timeSlots);
            timeSlotView.setAdapter(adapter);

            Button btnDateInput = findViewById(R.id.btnDateInput);
            if (btnDateInput != null) {
                btnDateInput.setOnClickListener(v -> {
                    DialogFragment dateFragment = new DatePickerFragment();
                    dateFragment.show(getSupportFragmentManager(), "datePicker");
                });
                final Calendar c = Calendar.getInstance();
                int year = c.get(Calendar.YEAR);
                int month = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);
                btnDateInput.setText(day + "/" + (month + 1) + "/" + year);
            }

            loadTimeSlotsForRoom(roomName);

            // Cancel button for managers on tablet layout/ not visible to employees
            Button btnCancel = findViewById(R.id.btnCancel);
                if (manager) {
                    btnCancel.setVisibility(View.VISIBLE);
                    btnCancel.setOnClickListener(v -> {
                        if (adapter == null) return;
                        TimeSlot chosenSlot = adapter.getSelectedSlot();
                        if (chosenSlot == null) {
                            Toast.makeText(this, "Please select a time slot first", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if ("Available".equalsIgnoreCase(chosenSlot.status)) {
                            Toast.makeText(this, "This slot is already available", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Button btnDateInputSub = findViewById(R.id.btnDateInput);
                        String date = btnDateInputSub != null ? btnDateInputSub.getText().toString() : "";

                        executorService.execute(() -> {
                            try (DatabaseHelper dbHelper = new DatabaseHelper(this)) {
                                boolean success = dbHelper.cancelBookingBySlot(roomName, date, chosenSlot.time);
                                runOnUiThread(() -> {
                                    if (success) {
                                        Toast.makeText(this, "Booking cancelled successfully", Toast.LENGTH_SHORT).show();
                                        loadTimeSlotsForRoom(roomName);
                                    } else {
                                        Toast.makeText(this, "Failed to cancel booking", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });
                    });
                } else {
                    btnCancel.setVisibility(View.GONE);
                }

            Button btnBook = findViewById(R.id.btnBook);
            if (btnBook != null) {
                btnBook.setOnClickListener(v -> {
                    if (adapter == null) return;
                    TimeSlot chosenSlot = adapter.getSelectedSlot();
                    if (chosenSlot == null) {
                        Toast.makeText(this, "Please Select an available time slot", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (manager && !"Available".equalsIgnoreCase(chosenSlot.status)) {
                        Toast.makeText(this, "Please cancel the existing booking first before booking this slot", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Button btnDateInputSub = findViewById(R.id.btnDateInput);
                    String date = btnDateInputSub != null ? btnDateInputSub.getText().toString() : "Today";

                    Class<?> bookActivity = manager ? man_04_book.class : emp_04_book.class;
                    Intent intent = new Intent(this, bookActivity);
                    intent.putExtra("roomName", roomName);
                    intent.putExtra("roomType", roomType);
                    intent.putExtra("date", date);
                    intent.putExtra("timeSlot", chosenSlot.time);
                    intent.putExtra("username", getSharedPreferences("UserSession", MODE_PRIVATE).getString("username", ""));
                    intent.putExtra("fname", getSharedPreferences("UserSession", MODE_PRIVATE).getString("fname", ""));
                    intent.putExtra("lname", getSharedPreferences("UserSession", MODE_PRIVATE).getString("lname", ""));
                    startActivity(intent);
                });
            }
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
        RecyclerView timeSlotView = findViewById(R.id.timeSlotView);
        if (timeSlotView != null) {
            // Tablet mode update timeslots
            roomType = type;
            roomName = name;
            TextView textView = findViewById(R.id.textView);
            textView.setText(roomName + " " + roomType);
            loadTimeSlotsForRoom(name);
        } else {
            //phone mode, open separate page for timeslots
            Class<?> targetActivity = "Manager".equalsIgnoreCase(role) ? man_03_room.class : emp_03_room.class;
            Intent intent = new Intent(this, targetActivity);
            intent.putExtra("roomType", type);
            intent.putExtra("roomName", name);
            startActivity(intent);
        }
    }

    public void loadTimeSlotsForRoom(String rName) {
        String username = getSharedPreferences("UserSession", MODE_PRIVATE).getString("username", "");
        Button btnDateInput = findViewById(R.id.btnDateInput);
        String date = btnDateInput.getText().toString();

        executorService.execute(() -> {
            try (DatabaseHelper dbHelper = new DatabaseHelper(this)) {
                ArrayList<TimeSlot> threadTimeSlots = new ArrayList<>();
                threadTimeSlots.add(new TimeSlot("8:00 - 9:00", dbHelper.isRoomBooked(rName, date, "8:00 - 9:00", username)));
                threadTimeSlots.add(new TimeSlot("9:00 - 10:00", dbHelper.isRoomBooked(rName, date, "9:00 - 10:00", username)));
                threadTimeSlots.add(new TimeSlot("10:00 - 11:00", dbHelper.isRoomBooked(rName, date, "10:00 - 11:00", username)));
                threadTimeSlots.add(new TimeSlot("11:00 - 12:00", dbHelper.isRoomBooked(rName, date, "11:00 - 12:00", username)));
                threadTimeSlots.add(new TimeSlot("12:00 - 13:00", dbHelper.isRoomBooked(rName, date, "12:00 - 13:00", username)));
                threadTimeSlots.add(new TimeSlot("13:00 - 14:00", dbHelper.isRoomBooked(rName, date, "13:00 - 14:00", username)));
                threadTimeSlots.add(new TimeSlot("14:00 - 15:00", dbHelper.isRoomBooked(rName, date, "14:00 - 15:00", username)));
                threadTimeSlots.add(new TimeSlot("15:00 - 16:00", dbHelper.isRoomBooked(rName, date, "15:00 - 16:00", username)));
                threadTimeSlots.add(new TimeSlot("16:00 - 17:00", dbHelper.isRoomBooked(rName, date, "16:00 - 17:00", username)));
                threadTimeSlots.add(new TimeSlot("17:00 - 18:00", dbHelper.isRoomBooked(rName, date, "17:00 - 18:00", username)));

                runOnUiThread(() -> {
                    timeSlots.clear();
                    timeSlots.addAll(threadTimeSlots);
                    if (adapter != null) {
                        adapter.clearSelection();
                        adapter.notifyDataSetChanged();
                    }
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

    public static class DatePickerFragment extends DialogFragment
            implements DatePickerDialog.OnDateSetListener {

        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);
            return new DatePickerDialog(requireContext(), this, year, month, day);
        }

        public void onDateSet(DatePicker view, int year, int month, int day) {
            emp_02_search activity = (emp_02_search) getActivity();
            if (activity != null) {
                Button btnDateInput = activity.findViewById(R.id.btnDateInput);
                if (btnDateInput != null) {
                    btnDateInput.setText(day + "/" + (month + 1) + "/" + year);
                    activity.loadTimeSlotsForRoom(activity.roomName);
                }
            }
        }
    }
}
