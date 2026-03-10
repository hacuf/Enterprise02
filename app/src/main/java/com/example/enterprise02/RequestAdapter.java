package com.example.enterprise02;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> implements Filterable {

    private final List<PurchaseRequest> requestList;
    private final List<PurchaseRequest> requestListFull;
    private OnRequestClickListener clickListener;
    private OnRequestLongClickListener longClickListener;

    public interface OnRequestClickListener {
        void onRequestClick(PurchaseRequest request);
    }

    public interface OnRequestLongClickListener {
        void onRequestLongClick(PurchaseRequest request);
    }

    public RequestAdapter(List<PurchaseRequest> requestList) {
        this.requestList = requestList != null ? new ArrayList<>(requestList) : new ArrayList<>();
        this.requestListFull = new ArrayList<>(this.requestList);
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        PurchaseRequest request = requestList.get(position);
        holder.bind(request);
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void updateList(List<PurchaseRequest> newList) {
        requestList.clear();
        if (newList != null) {
            requestList.addAll(newList);
        }
        requestListFull.clear();
        requestListFull.addAll(requestList);
        notifyDataSetChanged();
    }

    public void setOnRequestClickListener(OnRequestClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnRequestLongClickListener(OnRequestLongClickListener listener) {
        this.longClickListener = listener;
    }

    @Override
    public Filter getFilter() {
        return requestFilter;
    }

    private final Filter requestFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<PurchaseRequest> filteredList = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(requestListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase(Locale.ROOT).trim();

                for (PurchaseRequest request : requestListFull) {
                    boolean matches = false;

                    // По ID заявки
                    if (String.valueOf(request.getId()).contains(filterPattern)) {
                        matches = true;
                    }
                    // По имени поставщика
                    else if (request.getSupplierName() != null &&
                            request.getSupplierName().toLowerCase(Locale.ROOT).contains(filterPattern)) {
                        matches = true;
                    }
                    // По статусу
                    else if (request.getStatus() != null &&
                            request.getStatus().toLowerCase(Locale.ROOT).contains(filterPattern)) {
                        matches = true;
                    }
                    // По комментарию
                    else if (request.getComment() != null &&
                            request.getComment().toLowerCase(Locale.ROOT).contains(filterPattern)) {
                        matches = true;
                    }

                    if (matches) {
                        filteredList.add(request);
                    }
                }
            }

            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @SuppressWarnings("unchecked")
        @SuppressLint("NotifyDataSetChanged")
        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            requestList.clear();
            requestList.addAll((List<PurchaseRequest>) results.values);
            notifyDataSetChanged();
        }
    };

    public void filter(String query) {
        getFilter().filter(query);
    }

    // Внутренний класс с доступом на уровне пакета (не private)
    class RequestViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvRequestInfo;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRequestInfo = itemView.findViewById(R.id.tvRequestInfo);

            itemView.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION && clickListener != null) {
                    clickListener.onRequestClick(requestList.get(position));
                }
            });

            itemView.setOnLongClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION && longClickListener != null) {
                    longClickListener.onRequestLongClick(requestList.get(position));
                    return true;
                }
                return false;
            });
        }

        public void bind(PurchaseRequest request) {
            String supplierName = request.getSupplierName();
            if (supplierName == null || supplierName.isEmpty()) {
                supplierName = "Не указан";
            }

            tvRequestInfo.setText(String.format(Locale.getDefault(),
                    "Заявка #%d\nПоставщик: %s\nСтатус: %s",
                    request.getId(),
                    supplierName,
                    request.getStatus()
            ));
        }
    }
}