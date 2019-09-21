package com.forx.irrigation.rider.adapters;


import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.InventoryItem;
import com.github.curioustechizen.ago.RelativeTimeTextView;

import java.util.List;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {

    private final Activity activity;
    private final List<InventoryItem> inventory;

    public InventoryAdapter(Activity activity, List<InventoryItem> inventory) {
        this.activity = activity;
        this.inventory = inventory;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.inventory_list_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, final int position) {
        final InventoryItem inventoryItem = inventory.get(position);

        holder.tvInventoryName.setText(inventoryItem.getInventoryName());
        holder.tvInventoryRiderName.setText(inventoryItem.getRiderName());
        holder.tvInventoryStatus.setText("Active");
        holder.tvInventoryLastTaken.setText("Taken 2 hours ago");
    }

    @Override
    public int getItemCount() {
        return inventory.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        private TextView tvInventoryName, tvInventoryRiderName, tvInventoryStatus;
        private RelativeTimeTextView tvInventoryLastTaken;

        ViewHolder(View rootView) {
            super(rootView);

            tvInventoryName = itemView.findViewById(R.id.tvInventoryName);
            tvInventoryRiderName = itemView.findViewById(R.id.tvInventoryRiderName);
            tvInventoryStatus = itemView.findViewById(R.id.tvInventoryStatus);
            tvInventoryLastTaken = itemView.findViewById(R.id.tvInventoryLastTaken);
        }
    }
}
