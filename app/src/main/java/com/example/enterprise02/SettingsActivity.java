package com.example.enterprise02;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.textfield.TextInputEditText;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_NIGHT_MODE = "night_mode";
    private static final String KEY_BUDGET_LIMIT = "budget_limit";

    private TextInputEditText edtBudgetLimit;
    private Button btnSaveBudget;
    private Button themeToggleBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isNight = prefs.getBoolean(KEY_NIGHT_MODE, false);
        AppCompatDelegate.setDefaultNightMode(isNight ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initViews();
        loadCurrentBudgetLimit();
        setupListeners();
    }

    private void initViews() {
        edtBudgetLimit = findViewById(R.id.edtBudgetLimit);
        btnSaveBudget = findViewById(R.id.btnSaveBudget);
        themeToggleBtn = findViewById(R.id.themeToggleBtn);

        if (edtBudgetLimit == null || btnSaveBudget == null || themeToggleBtn == null) {
            throw new RuntimeException("Не найдены необходимые View в activity_settings.xml");
        }
    }

    private void loadCurrentBudgetLimit() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        float limit = prefs.getFloat(KEY_BUDGET_LIMIT, 150000f);
        edtBudgetLimit.setText(String.valueOf((int) limit));
    }

    private void setupListeners() {
        btnSaveBudget.setOnClickListener(v -> saveBudgetLimit());
        themeToggleBtn.setOnClickListener(v -> toggleTheme());
    }

    private void saveBudgetLimit() {
        CharSequence text = edtBudgetLimit.getText();
        if (text == null) {
            Toast.makeText(this, "Ошибка ввода", Toast.LENGTH_SHORT).show();
            return;
        }
        String limitStr = text.toString().trim();
        if (limitStr.isEmpty()) {
            Toast.makeText(this, "Введите лимит бюджета", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            float limit = Float.parseFloat(limitStr);
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                    .edit()
                    .putFloat(KEY_BUDGET_LIMIT, limit)
                    .apply();
            Toast.makeText(this, "Лимит сохранён", Toast.LENGTH_SHORT).show();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Некорректное число", Toast.LENGTH_SHORT).show();
        }
    }

    private void toggleTheme() {
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isNight = (currentNightMode == Configuration.UI_MODE_NIGHT_YES);
        AppCompatDelegate.setDefaultNightMode(isNight ? AppCompatDelegate.MODE_NIGHT_NO : AppCompatDelegate.MODE_NIGHT_YES);
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_NIGHT_MODE, !isNight)
                .apply();
        recreate();
    }
}