package com.example.enterprise02;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;

public class ReportsActivity extends AppCompatActivity {

    private TextView tvTotalRequests, tvTotalAmount, tvByStatus, tvByCounterparty;
    private DatabaseHelper dbHelper;
    private NumberFormat currencyFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        dbHelper = DatabaseHelper.getInstance(this);
        currencyFormat = NumberFormat.getCurrencyInstance(new Locale("ru", "RU"));
        currencyFormat.setMaximumFractionDigits(0);

        initViews();
        loadStatistics();
    }

    private void initViews() {
        tvTotalRequests = findViewById(R.id.tvTotalRequests);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvByStatus = findViewById(R.id.tvByStatus);
        tvByCounterparty = findViewById(R.id.tvByCounterparty);

        // Проверка, что все View найдены
        if (tvTotalRequests == null || tvTotalAmount == null ||
                tvByStatus == null || tvByCounterparty == null) {
            throw new RuntimeException("Не удалось найти один из TextView в activity_reports.xml");
        }
    }

    private void loadStatistics() {
        dbHelper.getTotalRequestsCountAsync(count -> {
            if (!isFinishing()) {
                runOnUiThread(() -> tvTotalRequests.setText(getString(R.string.total_requests, count)));
            }
        });

        dbHelper.getTotalAmountOfAllRequestsAsync(total -> {
            if (!isFinishing()) {
                runOnUiThread(() -> tvTotalAmount.setText(getString(R.string.total_amount, currencyFormat.format(total))));
            }
        });

        dbHelper.getAmountsByStatusAsync(byStatus -> {
            if (!isFinishing()) {
                runOnUiThread(() -> tvByStatus.setText(formatStatus(byStatus)));
            }
        });

        dbHelper.getAmountsByCounterpartyAsync(byCounterparty -> {
            if (!isFinishing()) {
                runOnUiThread(() -> tvByCounterparty.setText(formatCounterparty(byCounterparty)));
            }
        });
    }

    private String formatStatus(Map<String, Double> byStatus) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Double> entry : byStatus.entrySet()) {
            sb.append(entry.getKey())
                    .append(": ")
                    .append(currencyFormat.format(entry.getValue()))
                    .append("\n");
        }
        return sb.toString().trim();
    }

    private String formatCounterparty(Map<String, Double> byCounterparty) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Double> entry : byCounterparty.entrySet()) {
            sb.append(entry.getKey())
                    .append(": ")
                    .append(currencyFormat.format(entry.getValue()))
                    .append("\n");
        }
        return sb.toString().trim();
    }
}