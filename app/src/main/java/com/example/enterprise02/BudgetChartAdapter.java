package com.example.enterprise02;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Random;

public class BudgetChartAdapter extends RecyclerView.Adapter<BudgetChartAdapter.ViewHolder> {

    private final ArrayList<BudgetCategory> categories;
    private final FormatCurrencyCallback formatCallback;
    private final Random random = new Random();

    public interface FormatCurrencyCallback {
        String formatCurrency(double amount);
    }

    public BudgetChartAdapter(ArrayList<BudgetCategory> categories, FormatCurrencyCallback callback) {
        this.categories = categories;
        this.formatCallback = callback;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_budget_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BudgetCategory category = categories.get(position);
        holder.tvName.setText(category.getName());
        holder.tvAmount.setText(formatCallback.formatCurrency(category.getSpent()));

        int color = Color.argb(255, random.nextInt(256), random.nextInt(256), random.nextInt(256));
        holder.viewFill.setBackgroundColor(color);

        ViewGroup.LayoutParams params = holder.viewFill.getLayoutParams();
        params.width = (int) (holder.container.getWidth() * (category.getPercent() / 100.0));
        holder.viewFill.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAmount;
        View viewFill, viewBackground;
        ViewGroup container;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCategoryName);
            tvAmount = itemView.findViewById(R.id.tvCategoryAmount);
            viewFill = itemView.findViewById(R.id.viewBarFill);
            viewBackground = itemView.findViewById(R.id.viewBarBackground);
            container = (ViewGroup) viewBackground.getParent();
        }
    }
}