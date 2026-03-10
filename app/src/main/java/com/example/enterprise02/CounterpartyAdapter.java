package com.example.enterprise02;

import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

public class CounterpartyAdapter extends RecyclerView.Adapter<CounterpartyAdapter.ViewHolder> {

    public interface OnCounterpartyActionListener {
        void onEdit(Counterparty counterparty);
        void onDelete(Counterparty counterparty);
    }

    private final List<Counterparty> fullList;
    private final List<Counterparty> filteredList;
    private final OnCounterpartyActionListener listener;
    private final ExecutorService executor = App.getExecutor();

    public CounterpartyAdapter(List<Counterparty> counterparties, OnCounterpartyActionListener listener) {
        this.fullList = counterparties != null ? new ArrayList<>(counterparties) : new ArrayList<>();
        this.filteredList = new ArrayList<>(this.fullList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_counterparty, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Counterparty counterparty = filteredList.get(position);

        holder.tvName.setText(counterparty.getName());
        holder.tvPhone.setText(counterparty.getPhone() != null ? counterparty.getPhone() : "");
        holder.tvEmail.setText(counterparty.getEmail() != null ? counterparty.getEmail() : "");
        holder.tvAddress.setText(counterparty.getAddress() != null ? counterparty.getAddress() : "");

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(counterparty);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(counterparty);
        });
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public void updateData(List<Counterparty> newCounterparties) {
        List<Counterparty> newFullList = newCounterparties != null ? new ArrayList<>(newCounterparties) : new ArrayList<>();
        List<Counterparty> newFilteredList = new ArrayList<>(newFullList);

        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new CounterpartyDiffCallback(filteredList, newFilteredList));

        fullList.clear();
        fullList.addAll(newFullList);

        diffResult.dispatchUpdatesTo(this);

        filteredList.clear();
        filteredList.addAll(newFilteredList);
    }

    public void filterAsync(String query) {
        executor.execute(() -> {
            List<Counterparty> filtered = new ArrayList<>();
            if (query.isEmpty()) {
                filtered.addAll(fullList);
            } else {
                String lowerQuery = query.toLowerCase();
                for (Counterparty item : fullList) {
                    if (item.getName().toLowerCase().contains(lowerQuery) ||
                            (item.getPhone() != null && item.getPhone().toLowerCase().contains(lowerQuery)) ||
                            (item.getEmail() != null && item.getEmail().toLowerCase().contains(lowerQuery)) ||
                            (item.getAddress() != null && item.getAddress().toLowerCase().contains(lowerQuery))) {
                        filtered.add(item);
                    }
                }
            }


            new Handler(Looper.getMainLooper()).post(() -> {
                DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new CounterpartyDiffCallback(filteredList, filtered));
                diffResult.dispatchUpdatesTo(this);
                filteredList.clear();
                filteredList.addAll(filtered);
            });
        });
    }

    private static class CounterpartyDiffCallback extends DiffUtil.Callback {
        private final List<Counterparty> oldList;
        private final List<Counterparty> newList;

        CounterpartyDiffCallback(List<Counterparty> oldList, List<Counterparty> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override
        public int getOldListSize() {
            return oldList.size();
        }

        @Override
        public int getNewListSize() {
            return newList.size();
        }

        @Override
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            Counterparty oldItem = oldList.get(oldItemPosition);
            Counterparty newItem = newList.get(newItemPosition);
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            Counterparty oldItem = oldList.get(oldItemPosition);
            Counterparty newItem = newList.get(newItemPosition);
            return oldItem.getName().equals(newItem.getName()) &&
                    (oldItem.getPhone() != null ? oldItem.getPhone().equals(newItem.getPhone()) : newItem.getPhone() == null) &&
                    (oldItem.getEmail() != null ? oldItem.getEmail().equals(newItem.getEmail()) : newItem.getEmail() == null) &&
                    (oldItem.getAddress() != null ? oldItem.getAddress().equals(newItem.getAddress()) : newItem.getAddress() == null);
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {  // теперь public
        TextView tvName, tvPhone, tvEmail, tvAddress;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCounterpartyName);
            tvPhone = itemView.findViewById(R.id.tvCounterpartyPhone);
            tvEmail = itemView.findViewById(R.id.tvCounterpartyEmail);
            tvAddress = itemView.findViewById(R.id.tvCounterpartyAddress);
            btnEdit = itemView.findViewById(R.id.btnEditCounterparty);
            btnDelete = itemView.findViewById(R.id.btnDeleteCounterparty);
        }
    }
}