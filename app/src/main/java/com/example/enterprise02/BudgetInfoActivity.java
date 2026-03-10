package com.example.enterprise02;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

public class BudgetInfoActivity extends AppCompatActivity{

    private TextView tvBudgetTotal, tvBudgetSpent, tvBudgetRemaining;
    private LinearProgressIndicator progressBarBudget;
    private RecyclerView rvBudgetChart;
    private NumberFormat currencyFormat;
    private DatabaseHelper dbHelper;
    private SharedPreferences prefs;

    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_BUDGET_LIMIT = "budget_limit";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget_info);

        dbHelper = DatabaseHelper.getInstance(this);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        initViews();
        currencyFormat = NumberFormat.getCurrencyInstance(new Locale("ru", "RU"));
        currencyFormat.setMaximumFractionDigits(0);

        displayBudgetInfo();
        loadBudgetChartData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayBudgetInfo();
        loadBudgetChartData();
    }

    private void initViews() {
        tvBudgetTotal = findViewById(R.id.tvBudgetTotal);
        tvBudgetSpent = findViewById(R.id.tvBudgetSpent);
        tvBudgetRemaining = findViewById(R.id.tvBudgetRemaining);
        progressBarBudget = findViewById(R.id.progressBarBudget);
        rvBudgetChart = findViewById(R.id.rvBudgetChart);

        if (tvBudgetTotal == null || tvBudgetSpent == null || tvBudgetRemaining == null ||
                progressBarBudget == null || rvBudgetChart == null) {
            throw new RuntimeException("Не все View найдены в activity_budget_info.xml");
        }
    }

    private void displayBudgetInfo() {
        double totalBudget = prefs.getFloat(KEY_BUDGET_LIMIT, 150000f);
        dbHelper.getTotalAmountOfAllRequestsAsync(spentAmount -> {
            if (!isFinishing()) {
                runOnUiThread(() -> {
                    double remaining = totalBudget - spentAmount;
                    tvBudgetTotal.setText(formatCurrency(totalBudget));
                    tvBudgetSpent.setText(formatCurrency(spentAmount));

                    if (remaining < 0) {
                        tvBudgetRemaining.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
                        tvBudgetRemaining.setText(getString(R.string.budget_exceeded_with_amount, formatCurrency(Math.abs(remaining))));                    } else {
                        tvBudgetRemaining.setTextColor(ContextCompat.getColor(this, R.color.green_700));
                        tvBudgetRemaining.setText(formatCurrency(remaining));
                    }

                    int progress = 0;
                    if (totalBudget > 0) {
                        progress = (int) ((spentAmount / totalBudget) * 100);
                        if (progress > 100) progress = 100;
                    }
                    progressBarBudget.setProgress(progress);
                });
            }
        });
    }

    private void loadBudgetChartData() {
        dbHelper.getAmountsByCounterpartyAsync(byCounterparty -> {
            if (!isFinishing()) {
                runOnUiThread(() -> {
                    ArrayList<BudgetCategory> categories = new ArrayList<>();

                    if (!byCounterparty.isEmpty()) {
                        double totalSpent = byCounterparty.values().stream().mapToDouble(Double::doubleValue).sum();

                        for (Map.Entry<String, Double> entry : byCounterparty.entrySet()) {
                            String name = entry.getKey();
                            double spent = entry.getValue();
                            double percent = totalSpent > 0 ? (spent / totalSpent) * 100 : 0;
                            categories.add(new BudgetCategory(name, spent, percent));
                        }
                    }

                    setupRecyclerView(categories);
                });
            }
        });
    }

    private void setupRecyclerView(ArrayList<BudgetCategory> categories) {
        rvBudgetChart.setLayoutManager(new LinearLayoutManager(this));
        BudgetChartAdapter adapter = new BudgetChartAdapter(categories, this::formatCurrency);
        rvBudgetChart.setAdapter(adapter);
    }

    private String formatCurrency(double amount) {
     return currencyFormat.format(amount);
    }
}