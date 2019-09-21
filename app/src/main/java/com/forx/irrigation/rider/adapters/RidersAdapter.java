package com.forx.irrigation.rider.adapters;


import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.RiderItem;
import com.github.curioustechizen.ago.RelativeTimeTextView;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.util.List;

public class RidersAdapter extends RecyclerView.Adapter<RidersAdapter.ViewHolder> {

    private final Activity activity;
    private final List<RiderItem> riders;

    public RidersAdapter(Activity activity, List<RiderItem> riders) {
        this.activity = activity;
        this.riders = riders;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.rider_list_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, final int position) {
        final RiderItem rider = riders.get(position);

        holder.tvRiderName.setText(rider.getName());
        holder.tvAmountOwed.setText(rider.getAmountOwed());
        holder.tvRiderStatus.setText("Active");
        holder.tvLastRiderOrder.setText("Last order 2 days ago");
    }

    @Override
    public int getItemCount() {
        return riders.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        private CircularImageView ivRiderPicture;
        private TextView tvRiderName, tvAmountOwed, tvRiderStatus;
        private RelativeTimeTextView tvLastRiderOrder;

        ViewHolder(View rootView) {
            super(rootView);

            ivRiderPicture = itemView.findViewById(R.id.ivRiderPicture);
            tvRiderName = itemView.findViewById(R.id.tvRiderName);
            tvAmountOwed = itemView.findViewById(R.id.tvAmountOwed);
            tvRiderStatus = itemView.findViewById(R.id.tvRiderStatus);
            tvLastRiderOrder = itemView.findViewById(R.id.tvLastRiderOrder);
        }
    }
}
