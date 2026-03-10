package com.example.enterprise02;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CreateRequestActivity extends AppCompatActivity {

    private Spinner spinnerEnterprise;
    private RecyclerView rvRequestItems;
    private Button btnAddItem, btnSaveRequest, btnCancel;
    private EditText edtComment;
    private RequestItemAdapter itemAdapter;
    private List<PurchaseRequestItem> requestItems;
    private DatabaseHelper dbHelper;
    private int editRequestId = -1;
    private List<Counterparty> enterprises;
    private ArrayAdapter<Counterparty> spinnerAdapter;

    private final ActivityResultLauncher<Intent> counterpartyLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadEnterprises();
                    if (editRequestId != -1) {
                        loadRequestData(editRequestId);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_request);

        dbHelper = DatabaseHelper.getInstance(this);
        requestItems = new ArrayList<>();
        enterprises = new ArrayList<>();

        initViews();
        loadEnterprises();
        setupRecyclerView();

        editRequestId = getIntent().getIntExtra("request_id", -1);
        if (editRequestId != -1) {
            loadRequestData(editRequestId);
        }

        btnAddItem.setOnClickListener(v -> showAddItemDialog());
        btnSaveRequest.setOnClickListener(v -> saveRequest());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void initViews() {
        spinnerEnterprise = findViewById(R.id.spinnerEnterprise);
        rvRequestItems = findViewById(R.id.rvRequestItems);
        btnAddItem = findViewById(R.id.btnAddItem);
        btnSaveRequest = findViewById(R.id.btnSaveRequest);
        btnCancel = findViewById(R.id.btnCancel);
        edtComment = findViewById(R.id.edtComment);
    }

    private void loadEnterprises() {
        dbHelper.getAllCounterpartiesAsync(counterparties -> {
            if (!isFinishing()) {
                runOnUiThread(() -> {
                    enterprises.clear();
                    enterprises.addAll(counterparties);

                    if (spinnerAdapter == null) {
                        spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, enterprises) {
                            @NonNull
                            @Override
                            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                                TextView textView = (TextView) super.getView(position, convertView, parent);
                                Counterparty item = getItem(position);
                                if (item != null) {
                                    textView.setText(item.getName());
                                }
                                return textView;
                            }

                            @NonNull
                            @Override
                            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                                TextView textView = (TextView) super.getDropDownView(position, convertView, parent);
                                Counterparty item = getItem(position);
                                if (item != null) {
                                    textView.setText(item.getName());
                                }
                                return textView;
                            }
                        };
                        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerEnterprise.setAdapter(spinnerAdapter);
                    } else {
                        spinnerAdapter.notifyDataSetChanged();
                    }

                    if (enterprises.isEmpty()) {
                        Toast.makeText(this,
                                "Нет предприятий. Сначала добавьте контрагента.",
                                Toast.LENGTH_LONG).show();
                        btnSaveRequest.setEnabled(false);
                        if (editRequestId == -1) {
                            showNoEnterprisesDialogForNew();
                        } else {
                            showNoEnterprisesDialogForEdit();
                        }
                    } else {
                        btnSaveRequest.setEnabled(true);
                    }
                });
            }
        });
    }

    private void showNoEnterprisesDialogForNew() {
        new AlertDialog.Builder(this)
                .setTitle("Нет контрагентов")
                .setMessage("Для создания заявки необходимо добавить хотя бы одного контрагента.")
                .setPositiveButton("Создать контрагента", (dialog, which) -> {
                    Intent intent = new Intent(CreateRequestActivity.this, AddEditCounterpartyActivity.class);
                    counterpartyLauncher.launch(intent);
                })
                .setNegativeButton("Отмена", (dialog, which) -> finish())
                .show();
    }

    private void showNoEnterprisesDialogForEdit() {
        new AlertDialog.Builder(this)
                .setTitle("Нет контрагентов")
                .setMessage("Список контрагентов пуст. Для редактирования заявки необходимо добавить хотя бы одного контрагента.")
                .setPositiveButton("Создать", (dialog, which) -> {
                    Intent intent = new Intent(CreateRequestActivity.this, AddEditCounterpartyActivity.class);
                    counterpartyLauncher.launch(intent);
                })
                .setNegativeButton("Закрыть", (dialog, which) -> finish())
                .show();
    }

    private void setupRecyclerView() {
        itemAdapter = new RequestItemAdapter(requestItems);
        rvRequestItems.setLayoutManager(new LinearLayoutManager(this));
        rvRequestItems.setAdapter(itemAdapter);
        itemAdapter.setOnItemClickListener(this::editItem);
    }

    private void editItem(int position) {
        PurchaseRequestItem item = requestItems.get(position);
        showAddItemDialogForEdit(position, item);
    }

    private void showAddItemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Добавить позицию");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_item, null);
        EditText edtProductName = view.findViewById(R.id.edtProductName);
        EditText edtQuantity = view.findViewById(R.id.edtQuantity);
        EditText edtPrice = view.findViewById(R.id.edtPrice);

        builder.setView(view);
        builder.setPositiveButton("Добавить", (dialog, which) -> {
            String name = edtProductName.getText().toString().trim();
            String qty = edtQuantity.getText().toString().trim();
            String price = edtPrice.getText().toString().trim();

            if (name.isEmpty() || qty.isEmpty() || price.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int q = Integer.parseInt(qty);
                double p = Double.parseDouble(price);
                requestItems.add(new PurchaseRequestItem(name, q, p));
                itemAdapter.notifyItemInserted(requestItems.size() - 1);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Введите корректные числа", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void showAddItemDialogForEdit(int pos, PurchaseRequestItem item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Редактировать позицию");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_item, null);
        EditText edtProductName = view.findViewById(R.id.edtProductName);
        EditText edtQuantity = view.findViewById(R.id.edtQuantity);
        EditText edtPrice = view.findViewById(R.id.edtPrice);

        edtProductName.setText(item.getProductName());
        edtQuantity.setText(String.valueOf(item.getQuantity()));
        edtPrice.setText(String.format(Locale.US, "%.2f", item.getPrice()));

        builder.setView(view);
        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String name = edtProductName.getText().toString().trim();
            String qty = edtQuantity.getText().toString().trim();
            String price = edtPrice.getText().toString().trim();

            if (name.isEmpty() || qty.isEmpty() || price.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int q = Integer.parseInt(qty);
                double p = Double.parseDouble(price);
                PurchaseRequestItem updatedItem = new PurchaseRequestItem(name, q, p);
                updatedItem.setId(item.getId());
                updatedItem.setRequestId(item.getRequestId());
                requestItems.set(pos, updatedItem);
                itemAdapter.notifyItemChanged(pos);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Введите корректные числа", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNeutralButton("Удалить", (dialog, which) -> {
            requestItems.remove(pos);
            itemAdapter.notifyItemRemoved(pos);
            Toast.makeText(this, "Позиция удалена", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void loadRequestData(int id) {
        dbHelper.getPurchaseRequestByIdAsync(id, request -> {
            if (!isFinishing()) {
                runOnUiThread(() -> {
                    if (request == null) {
                        Toast.makeText(this, "Заявка не найдена", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    if (enterprises.isEmpty()) {
                        showNoEnterprisesDialogForEdit();
                        return;
                    }

                    int position = -1;
                    for (int i = 0; i < enterprises.size(); i++) {
                        if (enterprises.get(i).getId() == request.getSupplierId()) {
                            position = i;
                            break;
                        }
                    }

                    if (position >= 0) {
                        spinnerEnterprise.setSelection(position);
                    } else {
                        showSupplierMissingDialog();
                        return;
                    }

                    edtComment.setText(request.getComment());

                    // Эффективное обновление RecyclerView
                    int oldSize = requestItems.size();
                    requestItems.clear();
                    if (oldSize > 0) {
                        itemAdapter.notifyItemRangeRemoved(0, oldSize);
                    }
                    requestItems.addAll(request.getItems());
                    if (!requestItems.isEmpty()) {
                        itemAdapter.notifyItemRangeInserted(0, requestItems.size());
                    }
                });
            }
        });
    }

    private void showSupplierMissingDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Контрагент не найден")
                .setMessage("Контрагент, указанный в заявке, был удалён. Что вы хотите сделать?")
                .setPositiveButton("Выбрать другого", (dialog, which) -> {
                    spinnerEnterprise.requestFocus();
                    Toast.makeText(this, "Выберите контрагента из списка", Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton("Создать нового", (dialog, which) -> {
                    Intent intent = new Intent(CreateRequestActivity.this, AddEditCounterpartyActivity.class);
                    counterpartyLauncher.launch(intent);
                })
                .setNegativeButton("Отменить редактирование", (dialog, which) -> finish())
                .show();
    }

    private void saveRequest() {
        if (requestItems.isEmpty()) {
            Toast.makeText(this, "Добавьте хотя бы одну позицию", Toast.LENGTH_SHORT).show();
            return;
        }

        Counterparty selected = (Counterparty) spinnerEnterprise.getSelectedItem();
        if (selected == null) {
            Toast.makeText(this, "Выберите предприятие", Toast.LENGTH_SHORT).show();
            return;
        }

        int supplierId = selected.getId();
        String comment = edtComment.getText().toString().trim();

        PurchaseRequest request = new PurchaseRequest(supplierId, requestItems, comment);
        request.setStatus(PurchaseRequest.STATUS_CREATED);
        request.setCreatedAt(System.currentTimeMillis());

        if (editRequestId != -1) {
            request.setId(editRequestId);
            dbHelper.updatePurchaseRequestAsync(request, success ->
                runOnUiThread(() -> {
                    if (success) {
                        Toast.makeText(this, "Заявка обновлена", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(this, "Ошибка при обновлении", Toast.LENGTH_SHORT).show();
                    }
            }));
        } else {
            dbHelper.insertPurchaseRequestAsync(request, newId ->
                runOnUiThread(() -> {
                    if (newId != -1) {
                        Toast.makeText(this, "Заявка сохранена", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(this, "Ошибка сохранения", Toast.LENGTH_SHORT).show();
                    }
            }));
        }
    }
}