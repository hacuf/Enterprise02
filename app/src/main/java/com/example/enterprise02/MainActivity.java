package com.example.enterprise02;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View mainView = findViewById(R.id.main);
        if (mainView == null) {
            throw new RuntimeException("View с ID @id/main не найден в activity_main.xml. Проверьте файл разметки.");
        }

        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Инициализация кнопок
        Button btnSuppliers = findViewById(R.id.suppliersButton);
        Button btnCreateRequest = findViewById(R.id.createRequestButton);
        Button btnRequests = findViewById(R.id.requestsButton);
        Button btnReports = findViewById(R.id.reportsButton);
        Button btnSettings = findViewById(R.id.settingsButton);
        Button btnInfo = findViewById(R.id.infoButton);

        // Проверка кнопок
        if (btnSuppliers == null) throw new RuntimeException("Кнопка suppliersButton не найдена!");
        if (btnCreateRequest == null) throw new RuntimeException("Кнопка createRequestButton не найдена!");
        if (btnRequests == null) throw new RuntimeException("Кнопка requestsButton не найдена!");
        if (btnReports == null) throw new RuntimeException("Кнопка reportsButton не найдена!");
        if (btnSettings == null) throw new RuntimeException("Кнопка settingsButton не найдена!");
        if (btnInfo == null) throw new RuntimeException("Кнопка infoButton не найдена!");

        // Обработчики нажатий
        setOnClick(btnSuppliers, CounterpartiesActivity.class);
        setOnClick(btnCreateRequest, CreateRequestActivity.class);
        setOnClick(btnRequests, RequestsActivity.class);
        setOnClick(btnReports, ReportsActivity.class);
        setOnClick(btnSettings, SettingsActivity.class);
        setOnClick(btnInfo, BudgetInfoActivity.class);
    }

    private void setOnClick(Button button, Class<?> target) {
        button.setOnClickListener(v -> {
            try {
                startActivity(new Intent(this, target));
            } catch (Exception e) {
                throw new RuntimeException("Не удалось запустить активность: " + target.getSimpleName(), e);
            }
        });
    }
}