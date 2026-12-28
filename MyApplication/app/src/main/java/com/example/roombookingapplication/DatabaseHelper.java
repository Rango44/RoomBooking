package com.example.roombookingapplication;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TABLE_BOOKINGS = "bookings";
    private static final String COL_ID = "id";
    private static final String COL_ROOM = "room_name";
    private static final String COL_DATE = "booking_date";
    private static final String COL_TIME = "time_slot";
    private static final String COL_NOTES = "notes";
    private static final String COL_STATUS = "status";
    private static final String COL_USER = "username";
    private static final String COL_FNAME = "firstname";
    private static final String COL_LNAME = "lastname";

    public DatabaseHelper(@Nullable Context context) {
        super(context, "RoomBooking.db", null, 5);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable =
                "CREATE TABLE " + TABLE_BOOKINGS + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_ROOM + " TEXT, " +
                        COL_DATE + " TEXT, " +
                        COL_TIME + " TEXT," +
                        COL_NOTES + " TEXT," +
                        COL_STATUS + " TEXT," +
                        COL_USER + " TEXT, " +
                        COL_FNAME + " TEXT, " +
                        COL_LNAME + " TEXT)";
        db.execSQL(createTable);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        String dropTable = "DROP TABLE IF EXISTS " + TABLE_BOOKINGS;
        db.execSQL(dropTable);
        onCreate(db);

    }

    public boolean addBooking(String room, String date, String time, String notes, String username, String fname, String lname, String status) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_ROOM, room != null ? room : "Unknown Room");
        cv.put(COL_DATE, date != null ? date : "Unknown Date");
        cv.put(COL_TIME, time != null ? time : "Unknown Time");
        cv.put(COL_STATUS, status != null ? status : "Pending");
        cv.put(COL_NOTES, notes != null ? notes : "");
        cv.put(COL_USER, username != null ? username : "Unknown");
        cv.put(COL_FNAME, fname != null ? username : "Unknown");
        cv.put(COL_LNAME, lname != null ? username : "Unknown");


        long result = db.insert(TABLE_BOOKINGS, null, cv);
        if (result == -1) {
            return false;
        } else {
            return true; // Returns true if insert succeeded
        }
    }

    public boolean cancelBookingBySlot(String room, String date, String time) { // for managers cancelling bookings from a timeslot (room page)
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_STATUS, "Cancelled");
        int rows = db.update(TABLE_BOOKINGS, cv, COL_ROOM + " = ? AND " + COL_DATE + " = ? AND " + COL_TIME + " = ?", new String[]{room, date, time});
        return rows > 0;
    }

    public boolean deleteBooking(int bookingId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_BOOKINGS, COL_ID + " = ?", new String[]{String.valueOf(bookingId)});
        return rows > 0; // return true if booking was deleted
    }

    public boolean updateBookingStatus(int bookingId, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_STATUS, newStatus);
        int rows = db.update(TABLE_BOOKINGS, cv, COL_ID + " = ?", new String[]{String.valueOf(bookingId)});
        return rows > 0; // return true if booking was updated
    }

    public String isRoomBooked(String room, String date, String time, String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_STATUS + ", " + COL_USER + " FROM " + TABLE_BOOKINGS +
                " WHERE " + COL_ROOM + " =? AND " +
                COL_DATE + " =? AND " +
                COL_TIME + " =? AND " +
                COL_STATUS + " NOT IN ('Rejected', 'Declined', 'Cancelled') " +
                " ORDER BY " + COL_ID + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{room, date, time});
        if (cursor.getCount() == 0) { // If no active bookings found
            cursor.close();
            return "Available";
        } else {
            cursor.moveToFirst(); // move to found active booking row
            String status = cursor.getString(cursor.getColumnIndex(COL_STATUS));
            String owner = cursor.getString(cursor.getColumnIndex(COL_USER));
            cursor.close();

            if ("Approved".equalsIgnoreCase(status)) {
                return owner.equalsIgnoreCase(username) ? "Approved" : "Booked";
            } else if ("Pending".equalsIgnoreCase(status)) {
                return owner.equalsIgnoreCase(username) ? "Pending" : "Booked";
            } else if ("Cancel pending".equalsIgnoreCase(status)) {
                return owner.equalsIgnoreCase(username) ? "Cancel Pending" : "Booked";
            } else if ("Cancelled".equalsIgnoreCase(status)) {
                return owner.equalsIgnoreCase(username) ? "Cancelled" : "Available";
            } else {
                return status;
            }
        }
    }



    public List<RequestSlot> getUserBookings(String username) {
        List<RequestSlot> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BOOKINGS +
                " WHERE " + COL_USER + " =? ORDER BY " + COL_ID + " DESC", new String[]{username});

        if (cursor.moveToFirst()) { // move to first row
            do {
                int id = cursor.getInt(cursor.getColumnIndex(COL_ID));
                String room = cursor.getString(cursor.getColumnIndex(COL_ROOM));
                String date = cursor.getString(cursor.getColumnIndex(COL_DATE));
                String time = cursor.getString(cursor.getColumnIndex(COL_TIME));
                String notes = cursor.getString(cursor.getColumnIndex(COL_NOTES));
                String status = cursor.getString(cursor.getColumnIndex(COL_STATUS));
                username = cursor.getString(cursor.getColumnIndex(COL_USER));
                String fname = cursor.getString(cursor.getColumnIndex(COL_FNAME));
                String lname = cursor.getString(cursor.getColumnIndex(COL_LNAME));


                list.add(new RequestSlot(id, room, date, time, status != null ? status : "Pending", notes, username, fname, lname));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }


public List<RequestSlot> getAllBookings() { // for managers
    List<RequestSlot> list = new ArrayList<>();
    SQLiteDatabase db = this.getReadableDatabase();
    Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BOOKINGS + " ORDER BY " + COL_ID + " DESC", null);

    if (cursor.moveToFirst()) { // move to first row
        do {
            int id = cursor.getInt(cursor.getColumnIndex(COL_ID));
            String room = cursor.getString(cursor.getColumnIndex(COL_ROOM));
            String date = cursor.getString(cursor.getColumnIndex(COL_DATE));
            String time = cursor.getString(cursor.getColumnIndex(COL_TIME));
            String notes = cursor.getString(cursor.getColumnIndex(COL_NOTES));
            String status = cursor.getString(cursor.getColumnIndex(COL_STATUS));
            String username = cursor.getString(cursor.getColumnIndex(COL_USER));
            String fname = cursor.getString(cursor.getColumnIndex(COL_FNAME));
            String lname = cursor.getString(cursor.getColumnIndex(COL_LNAME));

            list.add(new RequestSlot(id, room, date, time, status != null ? status : "Pending", notes, username, fname, lname));
        } while (cursor.moveToNext());
    }
    cursor.close();
    return list;
}

    public List<RequestSlot> getUpcomingUserBookings(String username) {
        List<RequestSlot> bookings = getUserBookings(username);
        List<RequestSlot> activeMeetings = new ArrayList<>();

        SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy", Locale.getDefault());
        Date today;
        try {
            today = sdf.parse(sdf.format(new Date()));
        } catch (Exception e) {
            today = new Date();
        }

        for (RequestSlot slot : bookings) {
            if ("Approved".equalsIgnoreCase(slot.status) || "Cancel pending".equalsIgnoreCase(slot.status)) {
                try {
                    Date bookingDate = sdf.parse(slot.date.trim());
                    if (bookingDate != null && !bookingDate.before(today)) {
                        activeMeetings.add(slot);
                    }
                } catch (Exception e) {
                    activeMeetings.add(slot);
                }
            }
        }

        activeMeetings.sort((s1, s2) -> {
            try {
                Date d1 = sdf.parse(s1.date.trim());
                Date d2 = sdf.parse(s2.date.trim());
                if (d1 != null && d2 != null) {
                    return d1.compareTo(d2);
                }
            } catch (Exception ignored) {}
            return 0;
        });

        return activeMeetings;
    }
}
