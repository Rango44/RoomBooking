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

public class TimeSlotAdapter extends RecyclerView.Adapter<TimeSlotAdapter.SlotViewHolder> {

    private List<TimeSlot> timeSlots;
    private int selectedPosition = -1;

    public TimeSlotAdapter(List<TimeSlot> timeSlots) {
        this.timeSlots = timeSlots;
    }


    @NonNull
    @Override
    public SlotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.time_slot, parent, false);
        return new SlotViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SlotViewHolder holder, int position) {
        TimeSlot currentSlot = timeSlots.get(position); // value ids from timeSlot.java

        holder.timeText.setText(currentSlot.time);
        holder.statusText.setText(currentSlot.status);

        if ("Booked".equalsIgnoreCase(currentSlot.status)) {
            holder.btnSlotItem.setBackgroundTintList(ColorStateList.valueOf(Color.RED));
        } else if ("Pending".equalsIgnoreCase(currentSlot.status) || "Cancel pending".equalsIgnoreCase(currentSlot.status) || "Cancel Pending".equalsIgnoreCase(currentSlot.status)) {
            holder.btnSlotItem.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFA500")));
        } else if ("Approved".equalsIgnoreCase(currentSlot.status)) {
            holder.btnSlotItem.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#12BE80")));
        } else {
            holder.btnSlotItem.setBackgroundTintList(ColorStateList.valueOf(Color.GRAY));
        }

        if (position == selectedPosition) {
            holder.btnSlotItem.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#a9a9a9")));
        }

        holder.btnSlotItem.setOnClickListener(v -> {
            String role = v.getContext().getSharedPreferences("UserSession", android.content.Context.MODE_PRIVATE).getString("role", "");

            if (!currentSlot.status.equalsIgnoreCase("Available") && !"Manager".equalsIgnoreCase(role)) return; // If not manager, only allow selecting available slots

            int clickedPos = holder.getAdapterPosition();
            if (selectedPosition == clickedPos) { //if the slot is already selected
               selectedPosition = -1; //unselect
            } else {
                selectedPosition = clickedPos; // select this slot
            }
            notifyDataSetChanged(); // redraw rows to show select/unselect colour change
        });
    }

    public TimeSlot getSelectedSlot() {
        if (selectedPosition != -1) {
            return timeSlots.get(selectedPosition);
        } else {
            return null;
        }
    }

    public void clearSelection() {
        selectedPosition = -1;
    }

    @Override
    public int getItemCount() {
        return timeSlots.size();
    }
    static class SlotViewHolder extends RecyclerView.ViewHolder {
        Button btnSlotItem;
        TextView timeText;
        TextView statusText;



        public SlotViewHolder(@NonNull View itemView) {
            super(itemView);
            btnSlotItem = itemView.findViewById(R.id.btnSlotItem);
            timeText = itemView.findViewById(R.id.timeText);
            statusText = itemView.findViewById(R.id.statusText);
        }
    }


}


