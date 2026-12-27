package com.example.bvrouteease;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.RadioButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RideAdapter extends RecyclerView.Adapter<RideAdapter.ViewHolder> {

    private List<RideItems> rideList;
    private OnRideActionListener listener;

    public interface OnRideActionListener {
        void onAcceptClick(int position);
        void onRejectClick(int position);
    }

    public RideAdapter(List<RideItems> rideList, OnRideActionListener listener) {
        this.rideList = rideList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_ride_items, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        RideItems ride = rideList.get(position);

        holder.txtPickup.setText("Pickup: " + ride.getPickup());
        holder.txtDrop.setText("Drop: " + ride.getDrop());

        holder.radioSelect.setOnClickListener(v -> holder.buttonLayout.setVisibility(View.VISIBLE));

        holder.btnConfirm.setOnClickListener(v -> listener.onAcceptClick(position));

        holder.btnCancel.setOnClickListener(v -> listener.onRejectClick(position));
    }

    @Override
    public int getItemCount() {
        return rideList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtPickup, txtDrop;
        Button btnConfirm, btnCancel;
        RadioButton radioSelect;
        View buttonLayout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtPickup = itemView.findViewById(R.id.txtPickup);
            txtDrop = itemView.findViewById(R.id.txtDrop);
            btnConfirm = itemView.findViewById(R.id.btnConfirm);
            btnCancel = itemView.findViewById(R.id.btnCancel);
            radioSelect = itemView.findViewById(R.id.radioSelect);
            buttonLayout = itemView.findViewById(R.id.buttonLayout);
        }
    }
}