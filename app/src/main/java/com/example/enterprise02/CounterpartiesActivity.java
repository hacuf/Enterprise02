package com.example.enterprise02;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class CounterpartiesActivity extends AppCompatActivity implements CounterpartyAdapter.OnCounterpartyActionListener {

    private RecyclerView rvCounterparties;
    private FloatingActionButton fabAdd;
    private CounterpartyAdapter adapter;
    private DatabaseHelper dbHelper;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_counterparties);

        dbHelper = DatabaseHelper.getInstance(this);
        initViews();
        setupRecyclerView();
        loadCounterparties();

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditCounterpartyActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCounterparties();
    }

    private void initViews() {
        rvCounterparties = findViewById(R.id.rvCounterparties);
        if (rvCounterparties == null) {
            Toast.makeText(this, "RecyclerView не найден в layout", Toast.LENGTH_SHORT).show();
            return;
        }

        fabAdd = findViewById(R.id.fabAddCounterparty);
        if (fabAdd == null) {
            Toast.makeText(this, "FloatingActionButton не найден в layout", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupRecyclerView() {
        adapter = new CounterpartyAdapter(new ArrayList<>(), this);
        rvCounterparties.setLayoutManager(new LinearLayoutManager(this));
        rvCounterparties.setAdapter(adapter);
    }

    private void loadCounterparties() {
        dbHelper.getAllCounterpartiesAsync(counterparties -> {
            if (!isFinishing()) {
                runOnUiThread(() -> {
                    if (adapter != null) {
                        adapter.updateData(counterparties);
                    }
                });
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_search, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null) {
            searchView = (SearchView) searchItem.getActionView();
            if (searchView != null) {
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        return false;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        if (adapter != null) {
                            adapter.filterAsync(newText.trim());
                        }
                        return true;
                    }
                });
            }
        }

        return true;
    }

    @Override
    public void onEdit(Counterparty counterparty) {
        Intent intent = new Intent(this, AddEditCounterpartyActivity.class);
        intent.putExtra("counterparty_id", counterparty.getId());
        startActivity(intent);
    }

    @Override
    public void onDelete(Counterparty counterparty) {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Удалить контрагента")
                .setMessage(String.format("Вы уверены, что хотите удалить «%s»?", counterparty.getName()))
                .setPositiveButton("Удалить", (dialog, which) ->
                        dbHelper.deleteCounterpartyAsync(counterparty.getId(), success ->
                            runOnUiThread(() -> {
                                if (success) {
                                    loadCounterparties();
                                    Toast.makeText(this, "Контрагент удалён", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(this, "Ошибка при удалении", Toast.LENGTH_SHORT).show();
                                }
                            })
                        )
                )
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (searchView != null) {
            searchView.setOnQueryTextListener(null);
        }
    }
}