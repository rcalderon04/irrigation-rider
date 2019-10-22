package com.forx.irrigation.rider.adapters;


import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.JobItem;
import com.github.curioustechizen.ago.RelativeTimeTextView;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.util.List;

import static com.forx.irrigation.rider.utils.Utils.formatTime;

public class JobsAdapter extends RecyclerView.Adapter<JobsAdapter.ViewHolder> {

    private final Activity activity;
    private final List<JobItem> jobs;

    public JobsAdapter(Activity activity, List<JobItem> jobs) {
        this.activity = activity;
        this.jobs = jobs;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.job_list_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, final int position) {
        final JobItem job = jobs.get(position);

        holder.tvRiderName.setText(job.getRiderName());
        holder.tvFarmerName.setText(job.getFarmerName());
        holder.tvSoilType.setText(job.getSoilType());
        holder.tvLocation.setText(job.getLocation());
        holder.tvTime.setReferenceTime(formatTime(job.getTime()).getTime());

        switch (job.getStatus()) {
            case 0:
                holder.tvStatus.setText(R.string.text_unassigned);
                break;
            case 1:
                holder.tvStatus.setText(R.string.text_assigned);
                break;
            case 2:
                holder.tvStatus.setText(R.string.text_active);
                break;
            case 3:
                holder.tvStatus.setText(R.string.text_completed);
                break;
            case 4:
                holder.tvStatus.setText(R.string.text_paid);
                break;
            case 5:
                holder.tvStatus.setText(R.string.text_closed);
                break;
        }
    }

    @Override
    public int getItemCount() {
        return jobs.size();
    }

    @SuppressWarnings("FieldCanBeLocal")
    class ViewHolder extends RecyclerView.ViewHolder {

        private CircularImageView ivRiderPicture;
        private TextView tvRiderName, tvFarmerName, tvSoilType, tvLocation, tvStatus;
        private RelativeTimeTextView tvTime;

        ViewHolder(View rootView) {
            super(rootView);

            ivRiderPicture = itemView.findViewById(R.id.ivRiderPicture);
            tvRiderName = itemView.findViewById(R.id.tvRiderName);
            tvFarmerName = itemView.findViewById(R.id.tvFarmerName);
            tvSoilType = itemView.findViewById(R.id.tvSoilType);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}
