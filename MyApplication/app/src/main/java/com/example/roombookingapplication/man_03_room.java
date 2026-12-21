package com.example.roombookingapplication;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;

import android.os.Bundle;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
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


public class man_03_room extends AppCompatActivity {



    TimeSlotAdapter adapter;
    ArrayList<TimeSlot> timeSlots = new ArrayList<>();
    String roomName;
    String roomType;
    Button btnDateInput;

    String username;
    String fname;
    String lname;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor(); // thread for db loading

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.man_03_room);

        Intent intent = getIntent();
        roomType = intent.getStringExtra("roomType");
        roomName = intent.getStringExtra("roomName");
        username = getSharedPreferences("UserSession", MODE_PRIVATE).getString("username", "");
        fname = getSharedPreferences("UserSession", MODE_PRIVATE).getString("fname", "");
        lname = getSharedPreferences("UserSession", MODE_PRIVATE).getString("lname", "");

        TextView textView = findViewById(R.id.textView);
        textView.setText(roomName + " " + roomType);

        btnDateInput = findViewById(R.id.btnDateInput);


        btnDateInput.setOnClickListener(v -> {
            DialogFragment dateFragment = new DatePickerFragment();
            dateFragment.show(getSupportFragmentManager(), "datePicker");
        });

        //calendar init
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);
        btnDateInput.setText(day + "/" + (month + 1) + "/" + year);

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

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RecyclerView timeSlotView = findViewById(R.id.timeSlotView);
        timeSlotView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TimeSlotAdapter(timeSlots);
        timeSlotView.setAdapter(adapter);

        loadTimeSlots(); //load timeslots on page load

        Button btnCancel = findViewById(R.id.btnCancel);
        btnCancel.setOnClickListener(v -> {
            TimeSlot chosenSlot = adapter.getSelectedSlot();
            if (chosenSlot == null) {
                Toast.makeText(this, "Please select a time slot first", Toast.LENGTH_SHORT).show();
                return;
            }
            if ("Available".equalsIgnoreCase(chosenSlot.status)) {
                Toast.makeText(this, "This slot is already available", Toast.LENGTH_SHORT).show();
                return;
            }
            String date = btnDateInput.getText().toString();
            executorService.execute(() -> {
                try {
                    DatabaseHelper dbHelper = new DatabaseHelper(this);
                    boolean success = dbHelper.cancelBookingBySlot(roomName, date, chosenSlot.time);
                    runOnUiThread(() -> {
                        if (success) {
                            Toast.makeText(this, "Booking cancelled successfully", Toast.LENGTH_SHORT).show();
                            loadTimeSlots(); // Refresh slot list
                        } else {
                            Toast.makeText(this, "Failed to cancel booking", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        });


        Button btnBook = findViewById(R.id.btnBook);
        btnBook.setOnClickListener(v -> {
            TimeSlot chosenSlot = adapter.getSelectedSlot();

            if (chosenSlot == null) {
                Toast.makeText(this, "Please Select an available time slot", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!"Available".equalsIgnoreCase(chosenSlot.status)) {
                Toast.makeText(this, "Please cancel the existing booking first before booking this slot", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent2 = new Intent(this, man_04_book.class);
            intent2.putExtra("roomName", roomName);
            intent2.putExtra("roomType", roomType);
            intent2.putExtra("date", btnDateInput.getText().toString());
            intent2.putExtra("timeSlot", chosenSlot.time);
            intent2.putExtra("username", username); //intent instead of shared pref used here so username is handled like other attributes
            intent2.putExtra("fname", fname);
            intent2.putExtra("lname", lname);

            startActivity(intent2);

        });
    }

        public void loadTimeSlots() {
            if (btnDateInput == null || roomName == null) return; // if date or room not selected
            String date = btnDateInput.getText().toString(); // get selected date

            executorService.execute(() -> {// database read on background thread
            try {
                DatabaseHelper dbHelper = new DatabaseHelper(this);

                //populate time slots
                ArrayList<TimeSlot> threadTimeSlots = new ArrayList<>();
                threadTimeSlots.add(new TimeSlot("8:00 - 9:00", dbHelper.isRoomBooked(roomName, date, "8:00 - 9:00", username)));
                threadTimeSlots.add(new TimeSlot("9:00 - 10:00", dbHelper.isRoomBooked(roomName, date, "9:00 - 10:00", username)));
                threadTimeSlots.add(new TimeSlot("10:00 - 11:00", dbHelper.isRoomBooked(roomName, date, "10:00 - 11:00", username)));
                threadTimeSlots.add(new TimeSlot("11:00 - 12:00", dbHelper.isRoomBooked(roomName, date, "11:00 - 12:00", username)));
                threadTimeSlots.add(new TimeSlot("12:00 - 13:00", dbHelper.isRoomBooked(roomName, date, "12:00 - 13:00", username)));
                threadTimeSlots.add(new TimeSlot("13:00 - 14:00", dbHelper.isRoomBooked(roomName, date, "13:00 - 14:00", username)));
                threadTimeSlots.add(new TimeSlot("14:00 - 15:00", dbHelper.isRoomBooked(roomName, date, "14:00 - 15:00", username)));
                threadTimeSlots.add(new TimeSlot("15:00 - 16:00", dbHelper.isRoomBooked(roomName, date, "15:00 - 16:00", username)));
                threadTimeSlots.add(new TimeSlot("16:00 - 17:00", dbHelper.isRoomBooked(roomName, date, "16:00 - 17:00", username)));
                threadTimeSlots.add(new TimeSlot("17:00 - 18:00", dbHelper.isRoomBooked(roomName, date, "17:00 - 18:00", username)));

                runOnUiThread(() -> {
                    timeSlots.clear();
                    timeSlots.addAll(threadTimeSlots); //replace time slot list with new ones
                    if (adapter != null) {
                        adapter.clearSelection();
                        adapter.notifyDataSetChanged();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace(); // log error
                runOnUiThread(() -> Toast.makeText(this, "Error loading time slots", Toast.LENGTH_SHORT).show()); // notify user of error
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


    public static class DatePickerFragment extends DialogFragment
            implements DatePickerDialog.OnDateSetListener {

        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            // Use the current date as the default date in the picker.
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            // Create a new instance of DatePickerDialog and return it.
            return new DatePickerDialog(requireContext(), this, year, month, day);
        }

        public void onDateSet(DatePicker view, int year, int month, int day) {
            man_03_room activity = (man_03_room) getActivity();
            if (activity != null) { //
                Button btnDateInput = activity.findViewById(R.id.btnDateInput);
                btnDateInput.setText(day + "/" + (month + 1) + "/" + year);
                // Reload time slots for the newly selected date
                activity.loadTimeSlots();
            }

        }
    }
}



