package com.example.enterprise02;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditCounterpartyActivity extends AppCompatActivity {

    private EditText edtName, edtPhone, edtEmail, edtAddress;
    private Button btnSave, btnCancel;
    private DatabaseHelper dbHelper;
    private int counterpartyId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_counterparty);

        dbHelper = DatabaseHelper.getInstance(this);
        initViews();

        counterpartyId = getIntent().getIntExtra("counterparty_id", -1);
        if (counterpartyId != -1) {
            loadCounterpartyData();
        }

        btnSave.setOnClickListener(v -> saveCounterparty());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void initViews() {
        edtName = findViewById(R.id.edtCounterpartyName);
        edtPhone = findViewById(R.id.edtCounterpartyPhone);
        edtEmail = findViewById(R.id.edtCounterpartyEmail);
        edtAddress = findViewById(R.id.edtCounterpartyAddress);
        btnSave = findViewById(R.id.btnSaveCounterparty);
        btnCancel = findViewById(R.id.btnCancelCounterparty);
    }

    private void loadCounterpartyData() {
        Counterparty c = dbHelper.getCounterpartyById(counterpartyId);
        if (c != null) {
            edtName.setText(c.getName());
            edtPhone.setText(c.getPhone());
            edtEmail.setText(c.getEmail());
            edtAddress.setText(c.getAddress());
        } else {
            Toast.makeText(this, "Контрагент не найден", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void saveCounterparty() {
        String name = edtName.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String address = edtAddress.getText().toString().trim();

        // Сброс предыдущих ошибок
        edtName.setError(null);
        edtPhone.setError(null);
        edtEmail.setError(null);

        // Валидация имени
        if (name.isEmpty()) {
            edtName.setError("Введите наименование");
            edtName.requestFocus();
            return;
        }

        // Валидация email
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Некорректный email");
            edtEmail.requestFocus();
            return;
        }

        // Валидация телефона
        String digitsOnly = phone.replaceAll("\\D","");
        if (!phone.isEmpty() && digitsOnly.length() < 10) {
            edtPhone.setError("Телефон должен содержать не менее 10 цифр");
            edtPhone.requestFocus();
            return;
        }

        Counterparty counterparty = new Counterparty(counterpartyId, name, phone, email, address);

        boolean success;
        if (counterpartyId == -1) {
            success = dbHelper.insertCounterparty(counterparty);
        } else {
            success = dbHelper.updateCounterparty(counterparty);
        }

        if (success) {
            Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Ошибка сохранения", Toast.LENGTH_SHORT).show();
        }
    }
}