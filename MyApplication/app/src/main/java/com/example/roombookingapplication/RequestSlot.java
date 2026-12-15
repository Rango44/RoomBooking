package com.example.roombookingapplication;

public class RequestSlot {
        public int id;
        public String roomName;
        public String date;
        public String timeSlot;
        public String status;
        public String notes;
        public String username;
        public String fname;
        public String lname;

        public RequestSlot(int id, String roomName, String date, String timeSlot, String status, String notes, String username, String fname, String lname) {
            this.id = id;
            this.roomName = roomName;
            this.date = date;
            this.timeSlot = timeSlot;
            this.status = status;
            this.notes = notes;
            this.username = username;
            this.fname = fname;
            this.lname = lname;

        }
    }

