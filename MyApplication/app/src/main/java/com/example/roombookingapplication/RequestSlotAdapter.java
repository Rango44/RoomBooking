package com.example.roombookingapplication;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RequestSlotAdapter extends RecyclerView.Adapter<RequestSlotAdapter.RequestViewHolder> {

    private List<RequestSlot> requestSlots;

    private int selectedPosition = -1;

    public RequestSlotAdapter(List<RequestSlot> requestSlots) {
        this.requestSlots = requestSlots;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.request_slot, parent, false);
        return new RequestViewHolder(view);
    }



    public static String getRoomWithType(String roomName) {
        if (roomName == null || roomName.isEmpty()) return "";
        if (roomName.toLowerCase().contains("seminar") || roomName.toLowerCase().contains("meeting")) {
            return roomName;
        }
        if ("Charles".equalsIgnoreCase(roomName) || "Levinsky".equalsIgnoreCase(roomName)) {
            return roomName + " Seminar room";
        } else if ("Rolle".equalsIgnoreCase(roomName) || "Babbage".equalsIgnoreCase(roomName) ||
                   "Smeaton".equalsIgnoreCase(roomName) || "Library".equalsIgnoreCase(roomName) ||
                   "Portland".equalsIgnoreCase(roomName)) {
            return roomName + " Meeting room";
        }
        return roomName;
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        RequestSlot currentSlot = requestSlots.get(position); // value ids from requestSlot.java
        holder.roomText.setText(getRoomWithType(currentSlot.roomName));
        holder.timeText.setText(currentSlot.date + " \n " + currentSlot.timeSlot);
        holder.statusText.setText(currentSlot.status);



        // Color code status text
        if ("Pending".equalsIgnoreCase(currentSlot.status) || "Cancel pending".equalsIgnoreCase(currentSlot.status)) {
            holder.statusText.setTextColor(Color.parseColor("#FFA500"));
        } else if ("Approved".equalsIgnoreCase(currentSlot.status) || "Booked".equalsIgnoreCase(currentSlot.status)) {
            holder.statusText.setTextColor(Color.GREEN);
        } else if ("Rejected".equalsIgnoreCase(currentSlot.status)) {
            holder.statusText.setTextColor(Color.RED);
        } else if ("Cancelled".equalsIgnoreCase(currentSlot.status)) {
            holder.statusText.setTextColor(Color.WHITE);
        } else {
            holder.statusText.setTextColor(Color.WHITE);
        }
        if (position == selectedPosition) {
            holder.btnSlotItem.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#a9a9a9")));
        } else {
        holder.btnSlotItem.setBackgroundTintList(ColorStateList.valueOf(Color.GRAY));
    }



        holder.btnSlotItem.setOnClickListener(v -> {
            String role = v.getContext().getSharedPreferences("UserSession", android.content.Context.MODE_PRIVATE).getString("role", "");

            if ("Rejected".equalsIgnoreCase(currentSlot.status) && !"Manager".equalsIgnoreCase(role)) { // if the slot is rejected and the user isnt a manager
                return; // not selectable
            }

            if ("Cancelled".equalsIgnoreCase(currentSlot.status) && !"Manager".equalsIgnoreCase(role)) {
                return;
            }

            int clickedPos = holder.getAdapterPosition();
            if (selectedPosition == clickedPos) { //if the slot is already selected
                selectedPosition = -1; //unselect
            } else {
                selectedPosition = clickedPos; // select this slot
            }
            notifyDataSetChanged(); // redraw rows to show select/unselect colour change
        });
    }
    public RequestSlot getSelectedSlot() {
        if (selectedPosition != -1) {
            return requestSlots.get(selectedPosition);
        } else {
            return null;
        }
    }


    @Override
    public int getItemCount() {
        return requestSlots.size();
    }



    static class RequestViewHolder extends RecyclerView.ViewHolder {
        Button btnSlotItem;
        TextView timeText;
        TextView statusText;
        TextView roomText;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            btnSlotItem = itemView.findViewById(R.id.btnSlotItem);
            timeText = itemView.findViewById(R.id.timeText);
            roomText = itemView.findViewById(R.id.roomText);
            statusText = itemView.findViewById(R.id.statusText);
        }
    }
}


