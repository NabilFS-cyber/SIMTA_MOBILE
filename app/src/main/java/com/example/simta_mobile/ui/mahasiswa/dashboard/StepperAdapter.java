package com.example.simta_mobile.ui.mahasiswa.dashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simta_mobile.R;

import java.util.List;

public class StepperAdapter extends RecyclerView.Adapter<StepperAdapter.ViewHolder> {

    private List<StepItem> steps;

    public StepperAdapter(List<StepItem> steps) {
        this.steps = steps;
    }

    public void updateData(List<StepItem> steps) {
        this.steps = steps;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stepper, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StepItem step = steps.get(position);
        
        holder.tvStepNumber.setText(String.valueOf(position + 1));
        holder.tvStepName.setText(step.getName());

        // Handle Line Visibility
        if (position == 0) {
            holder.lineLeft.setVisibility(View.INVISIBLE);
        } else {
            holder.lineLeft.setVisibility(View.VISIBLE);
        }

        if (position == steps.size() - 1) {
            holder.lineRight.setVisibility(View.INVISIBLE);
        } else {
            holder.lineRight.setVisibility(View.VISIBLE);
        }

        // Handle Colors based on status
        int colorEmerald = ContextCompat.getColor(holder.itemView.getContext(), R.color.emerald_500);
        int colorGray = ContextCompat.getColor(holder.itemView.getContext(), R.color.gray_200);

        if (step.isCompleted()) {
            holder.circleContainer.setBackgroundResource(R.drawable.shape_circle_emerald);
            holder.tvStepName.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.black));
            holder.tvStepName.setTypeface(null, android.graphics.Typeface.BOLD);
            
            // Left line is green if completed (unless it's the first step)
            if (position > 0) {
                holder.lineLeft.setBackgroundColor(colorEmerald);
            }
            
            // Right line is green if the NEXT step is also completed
            if (position < steps.size() - 1 && steps.get(position + 1).isCompleted()) {
                holder.lineRight.setBackgroundColor(colorEmerald);
            } else {
                holder.lineRight.setBackgroundColor(colorGray);
            }
            
        } else {
            holder.circleContainer.setBackgroundResource(R.drawable.shape_circle_gray);
            holder.tvStepName.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.gray_500));
            holder.tvStepName.setTypeface(null, android.graphics.Typeface.NORMAL);
            
            if (position > 0) {
                // If this is incomplete but previous is completed, left line should be half green
                // (Actually just keep it gray for simplicity, or green if previous is completed.
                // In our logic above, if previous is completed, it already colored its own lineRight green,
                // But lineLeft of THIS item will be gray. We need to match.)
                if (steps.get(position - 1).isCompleted()) {
                    holder.lineLeft.setBackgroundColor(colorEmerald);
                } else {
                    holder.lineLeft.setBackgroundColor(colorGray);
                }
            }
            if (position < steps.size() - 1) {
                holder.lineRight.setBackgroundColor(colorGray);
            }
        }
    }

    @Override
    public int getItemCount() {
        return steps != null ? steps.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View lineLeft, lineRight;
        FrameLayout circleContainer;
        TextView tvStepNumber, tvStepName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            lineLeft = itemView.findViewById(R.id.lineLeft);
            lineRight = itemView.findViewById(R.id.lineRight);
            circleContainer = itemView.findViewById(R.id.circleContainer);
            tvStepNumber = itemView.findViewById(R.id.tvStepNumber);
            tvStepName = itemView.findViewById(R.id.tvStepName);
        }
    }
}

