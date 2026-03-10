package com.example.enterprise02;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RequestsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RequestAdapter adapter;
    private List<PurchaseRequest> requestList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_requests);

        dbHelper = DatabaseHelper.getInstance(this);

        RecyclerView rvRequests = findViewById(R.id.rvRequests);
        SearchView searchView = findViewById(R.id.searchView);

        setupRecyclerView(rvRequests); // передаём RecyclerView как параметр
        loadRequests();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText.trim());
                return true;
            }
        });
    }

    private void setupRecyclerView(RecyclerView rvRequests) {
        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestAdapter(null);
        adapter.setOnRequestClickListener(request -> {
            Intent intent = new Intent(RequestsActivity.this, CreateRequestActivity.class);
            intent.putExtra("request_id", request.getId());
            startActivity(intent);
        });
        adapter.setOnRequestLongClickListener(this::showStatusChangeDialog);
        rvRequests.setAdapter(adapter);
    }

    private void loadRequests() {
        dbHelper.getAllPurchaseRequestsAsync(requests -> {
            if (!isFinishing()) {
                runOnUiThread(() -> {
                    requestList = requests;
                    adapter.updateList(requests);
                });
            }
        });
    }

    private void showStatusChangeDialog(PurchaseRequest request) {
        String[] statuses = {
                PurchaseRequest.STATUS_CREATED,
                PurchaseRequest.STATUS_IN_PROGRESS,
                PurchaseRequest.STATUS_COMPLETED,
                PurchaseRequest.STATUS_CANCELLED
        };

        new AlertDialog.Builder(this)
                .setTitle("Изменить статус заявки")
                .setItems(statuses, (dialog, which) -> {
                    String newStatus = statuses[which];
                    updateRequestStatus(request, newStatus);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void updateRequestStatus(PurchaseRequest request, String newStatus) {
        dbHelper.updatePurchaseRequestStatus(request.getId(), newStatus, success ->
                runOnUiThread(() -> {
                    if (success) {
                        request.setStatus(newStatus);
                        adapter.updateList(requestList);
                        Toast.makeText(this, "Статус обновлён", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Ошибка обновления статуса", Toast.LENGTH_SHORT).show();
                    }
                }));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRequests();
    }
}