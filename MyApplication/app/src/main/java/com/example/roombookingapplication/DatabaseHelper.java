package com.example.roombookingapplication;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TABLE_BOOKINGS = "bookings";
    private static final String COL_ID = "id";
    private static final String COL_ROOM = "room_name";
    private static final String COL_DATE = "booking_date";
    private static final String COL_TIME = "time_slot";
    private static final String COL_NOTES = "notes";

    public DatabaseHelper(@Nullable Context context) {
        super(context, "RoomBooking.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable =
                "CREATE TABLE " + TABLE_BOOKINGS + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_ROOM + " TEXT, " +
                        COL_DATE + " TEXT, " +
                        COL_TIME + " TEXT," +
                        COL_NOTES + " TEXT)";
        db.execSQL(createTable);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        String dropTable = "DROP TABLE IF EXISTS " + TABLE_BOOKINGS;
        db.execSQL(dropTable);
        onCreate(db);

    }

    public boolean addBooking(String room, String date, String time, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_ROOM, room);
        cv.put(COL_DATE, date);
        cv.put(COL_TIME, time);
        cv.put(COL_NOTES, notes);

        long result = db.insert(TABLE_BOOKINGS, null, cv);
        if(result == -1){
            return false;
        }else{
            return true; // Returns true if insert succeeded
        }
    }

    public boolean isRoomBooked(String room, String date, String time) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_BOOKINGS +
                " WHERE " + COL_ROOM + " =? AND " +
                COL_DATE + " =? AND " +
                COL_TIME + " =? ";

        Cursor cursor = db.rawQuery(query, new String[]{room, date, time});
        if(cursor.getCount() == 0) { // If no bookings found
            cursor.close();
            return false;
        } else {
            cursor.close();
            return true;
        }
    }

}
