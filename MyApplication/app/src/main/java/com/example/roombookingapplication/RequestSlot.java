package com.example.roombookingapplication;

public class RequestSlot {
        public int id;
        public String roomName;
        public String date;
        public String timeSlot;
        public String status;
        public String notes;

        public RequestSlot(int id, String roomName, String date, String timeSlot, String status, String notes) {
            this.id = id;
            this.roomName = roomName;
            this.date = date;
            this.timeSlot = timeSlot;
            this.status = status;
            this.notes = notes;
        }
    }

