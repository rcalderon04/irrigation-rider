package com.forx.irrigation.rider.adapters;


import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.FarmerItem;
import com.github.curioustechizen.ago.RelativeTimeTextView;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.util.List;

public class FarmersAdapter extends RecyclerView.Adapter<FarmersAdapter.ViewHolder> {

    private final Activity activity;
    private final List<FarmerItem> farmers;

    public FarmersAdapter(Activity activity, List<FarmerItem> farmers) {
        this.activity = activity;
        this.farmers = farmers;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.farmer_list_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, final int position) {
        final FarmerItem farmer = farmers.get(position);

        holder.tvFarmerName.setText(farmer.getName());
        holder.tvSoilType.setText(farmer.getSoilType());
        holder.tvLocation.setText(farmer.getPhysicalAddress());
        holder.tvFarmerStatus.setText("Active");
        holder.tvLastFarmerOrder.setText("Last order 2 days ago");
    }

    @Override
    public int getItemCount() {
        return farmers.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        private CircularImageView ivFarmerPicture;
        private TextView tvFarmerName, tvSoilType, tvLocation, tvFarmerStatus;
        private RelativeTimeTextView tvLastFarmerOrder;

        ViewHolder(View rootView) {
            super(rootView);

            ivFarmerPicture = itemView.findViewById(R.id.ivFarmerPicture);
            tvFarmerName = itemView.findViewById(R.id.tvFarmerName);
            tvSoilType = itemView.findViewById(R.id.tvSoilType);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvFarmerStatus = itemView.findViewById(R.id.tvFarmerStatus);
            tvLastFarmerOrder = itemView.findViewById(R.id.tvLastFarmerOrder);
        }
    }
}
