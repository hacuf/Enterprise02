package com.example.enterprise02;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class RequestItemAdapter extends RecyclerView.Adapter<RequestItemAdapter.ViewHolder> {

    private final List<PurchaseRequestItem> items;
    private OnItemClickListener listener;

    public RequestItemAdapter(List<PurchaseRequestItem> items) {
        this.items = items;
    }

    public interface OnItemClickListener {
        void onEditClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PurchaseRequestItem item = items.get(position);
        Context context = holder.itemView.getContext();

        holder.tvProduct.setText(item.getProductName());

        String quantityText = context.getString(R.string.quantity, item.getQuantity());
        holder.tvQty.setText(quantityText);

        String priceFormatted = String.format(Locale.getDefault(), "%.2f", item.getPrice());
        String priceText = context.getString(R.string.price, priceFormatted);
        holder.tvPrice.setText(priceText);

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(position);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProduct, tvQty, tvPrice;
        Button btnEdit;

        ViewHolder(View itemView) {
            super(itemView);
            tvProduct = itemView.findViewById(R.id.tvProduct);
            tvQty = itemView.findViewById(R.id.tvQty);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}