package com.example.enterprise02;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Purchases.db";
    private static final int DATABASE_VERSION = 7;

    // Таблица контрагентов
    public static final String TABLE_COUNTERPARTIES = "counterparties";
    public static final String COL_COUNTERPARTY_ID = "id";
    public static final String COL_COUNTERPARTY_NAME = "name";
    public static final String COL_COUNTERPARTY_PHONE = "phone";
    public static final String COL_COUNTERPARTY_EMAIL = "email";
    public static final String COL_COUNTERPARTY_ADDRESS = "address";

    // Таблица заявок
    public static final String TABLE_PURCHASE_REQUESTS = "purchase_requests";
    public static final String COL_REQUEST_ID = "id";
    public static final String COL_REQUEST_SUPPLIER_ID = "supplier_id";
    public static final String COL_REQUEST_COMMENT = "comment";
    public static final String COL_REQUEST_STATUS = "status";
    public static final String COL_REQUEST_CREATED_AT = "created_at";

    // Таблица позиций заявок
    public static final String TABLE_REQUEST_ITEMS = "request_items";
    public static final String COL_ITEM_ID = "id";
    public static final String COL_ITEM_REQUEST_ID = "request_id";
    public static final String COL_ITEM_PRODUCT = "product";
    public static final String COL_ITEM_QUANTITY = "quantity";
    public static final String COL_ITEM_PRICE = "price";

    private static DatabaseHelper instance;

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createCounterpartiesTable(db);
        createPurchaseRequestsTable(db);
        createRequestItemsTable(db);
        createIndexes(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 7) {
            db.execSQL("DROP INDEX IF EXISTS idx_requests_supplier");
            db.execSQL("DROP INDEX IF EXISTS idx_requests_status");
            db.execSQL("DROP INDEX IF EXISTS idx_requests_created_at");
            db.execSQL("DROP INDEX IF EXISTS idx_items_request_id");

            db.execSQL("DROP TABLE IF EXISTS " + TABLE_REQUEST_ITEMS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_PURCHASE_REQUESTS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_COUNTERPARTIES);

            onCreate(db);
        } else {
            recreateTablesAndIndexesIfNecessary(db);
        }
    }

    private void recreateTablesAndIndexesIfNecessary(SQLiteDatabase db) {
        if (tableExists(db, TABLE_COUNTERPARTIES)) {
            db.execSQL("ALTER TABLE " + TABLE_COUNTERPARTIES + " RENAME TO counterparties_old");
            createCounterpartiesTable(db);
            db.execSQL("INSERT INTO " + TABLE_COUNTERPARTIES +
                    " SELECT * FROM counterparties_old");
            db.execSQL("DROP TABLE counterparties_old");
        }

        if (tableExists(db, TABLE_PURCHASE_REQUESTS)) {
            db.execSQL("ALTER TABLE " + TABLE_PURCHASE_REQUESTS + " RENAME TO purchase_requests_old");
            createPurchaseRequestsTable(db);
            db.execSQL("INSERT INTO " + TABLE_PURCHASE_REQUESTS +
                    " SELECT * FROM purchase_requests_old");
            db.execSQL("DROP TABLE purchase_requests_old");
        }

        if (tableExists(db, TABLE_REQUEST_ITEMS)) {
            db.execSQL("ALTER TABLE " + TABLE_REQUEST_ITEMS + " RENAME TO request_items_old");
            createRequestItemsTable(db);
            db.execSQL("INSERT INTO " + TABLE_REQUEST_ITEMS +
                    " SELECT * FROM request_items_old");
            db.execSQL("DROP TABLE request_items_old");
        }

        createIndexes(db);
    }

    private boolean tableExists(SQLiteDatabase db, String tableName) {
        Cursor cursor = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                new String[]{tableName});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // === Создание таблиц ===

    private void createCounterpartiesTable(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_COUNTERPARTIES + " (" +
                COL_COUNTERPARTY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_COUNTERPARTY_NAME + " TEXT NOT NULL, " +
                COL_COUNTERPARTY_PHONE + " TEXT, " +
                COL_COUNTERPARTY_EMAIL + " TEXT, " +
                COL_COUNTERPARTY_ADDRESS + " TEXT);";
        db.execSQL(CREATE_TABLE);
    }

    private void createPurchaseRequestsTable(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_PURCHASE_REQUESTS + " (" +
                COL_REQUEST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_REQUEST_SUPPLIER_ID + " INTEGER NOT NULL, " +
                COL_REQUEST_COMMENT + " TEXT, " +
                COL_REQUEST_STATUS + " TEXT DEFAULT 'Создана', " +
                COL_REQUEST_CREATED_AT + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_REQUEST_SUPPLIER_ID + ") REFERENCES " +
                TABLE_COUNTERPARTIES + "(" + COL_COUNTERPARTY_ID + ") ON DELETE RESTRICT);";
        db.execSQL(CREATE_TABLE);
    }

    private void createRequestItemsTable(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_REQUEST_ITEMS + " (" +
                COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ITEM_REQUEST_ID + " INTEGER, " +
                COL_ITEM_PRODUCT + " TEXT NOT NULL, " +
                COL_ITEM_QUANTITY + " INTEGER NOT NULL, " +
                COL_ITEM_PRICE + " REAL NOT NULL, " +
                "FOREIGN KEY(" + COL_ITEM_REQUEST_ID + ") REFERENCES " +
                TABLE_PURCHASE_REQUESTS + "(" + COL_REQUEST_ID + ") ON DELETE CASCADE);";
        db.execSQL(CREATE_TABLE);
    }

    // === Создание индексов для ускорения запросов ===

    private void createIndexes(SQLiteDatabase db) {

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_requests_supplier " +
                "ON " + TABLE_PURCHASE_REQUESTS + "(" + COL_REQUEST_SUPPLIER_ID + ")");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_requests_status " +
                "ON " + TABLE_PURCHASE_REQUESTS + "(" + COL_REQUEST_STATUS + ")");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_requests_created_at " +
                "ON " + TABLE_PURCHASE_REQUESTS + "(" + COL_REQUEST_CREATED_AT + " DESC)");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_requests_status_date " +
                "ON " + TABLE_PURCHASE_REQUESTS + "(" + COL_REQUEST_STATUS + ", " + COL_REQUEST_CREATED_AT + ")");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_items_request_id " +
                "ON " + TABLE_REQUEST_ITEMS + "(" + COL_ITEM_REQUEST_ID + ")");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_items_product " +
                "ON " + TABLE_REQUEST_ITEMS + "(" + COL_ITEM_PRODUCT + " COLLATE NOCASE)");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_items_request_price_qty " +
                "ON " + TABLE_REQUEST_ITEMS + "(" + COL_ITEM_REQUEST_ID + ", " + COL_ITEM_QUANTITY + ", " + COL_ITEM_PRICE + ")");
    }

    // === Интерфейсы для асинхронных операций ===

    public interface DbCallback<T> {
        void onResult(T result);
    }

    public interface DeleteCounterpartyCallback {
        void onDeleteComplete(boolean success);
    }

    // === Асинхронные методы с обработкой в главном потоке ===

    public void getAllCounterpartiesAsync(DbCallback<List<Counterparty>> callback) {
        App.getExecutor().execute(() -> {
            List<Counterparty> result = getAllCounterparties();
            runOnUIThread(() -> callback.onResult(result));
        });
    }

    public void getAmountsByCounterpartyAsync(DbCallback<Map<String, Double>> callback) {
        App.getExecutor().execute(() -> {
            Map<String, Double> map = getAmountsByCounterparty();
            runOnUIThread(() -> callback.onResult(map));
        });
    }

    public void getTotalAmountOfAllRequestsAsync(DbCallback<Double> callback) {
        App.getExecutor().execute(() -> {
            double total = getTotalAmountOfAllRequests();
            runOnUIThread(() -> callback.onResult(total));
        });
    }

    public void getPurchaseRequestByIdAsync(int id, DbCallback<PurchaseRequest> callback) {
        App.getExecutor().execute(() -> {
            PurchaseRequest request = getPurchaseRequestById(id);
            runOnUIThread(() -> callback.onResult(request));
        });
    }

    public void getAllPurchaseRequestsAsync(DbCallback<List<PurchaseRequest>> callback) {
        App.getExecutor().execute(() -> {
            List<PurchaseRequest> list = getAllPurchaseRequests();
            runOnUIThread(() -> callback.onResult(list));
        });
    }

    public void getAmountsByStatusAsync(DbCallback<Map<String, Double>> callback) {
        App.getExecutor().execute(() -> {
            Map<String, Double> map = getAmountsByStatus();
            runOnUIThread(() -> callback.onResult(map));
        });
    }

    public void getTotalRequestsCountAsync(DbCallback<Integer> callback) {
        App.getExecutor().execute(() -> {
            int count = getTotalRequestsCount();
            runOnUIThread(() -> callback.onResult(count));
        });
    }

    public void deleteCounterpartyAsync(int id, DeleteCounterpartyCallback callback) {
        App.getExecutor().execute(() -> {
            boolean success = deleteCounterparty(id);
            runOnUIThread(() -> {
                if (callback != null) {
                    callback.onDeleteComplete(success);
                }
            });
        });
    }

    public void insertPurchaseRequestAsync(PurchaseRequest request, DbCallback<Long> callback) {
        App.getExecutor().execute(() -> {
            long id = insertPurchaseRequest(request);
            runOnUIThread(() -> callback.onResult(id));
        });
    }

    public void updatePurchaseRequestAsync(PurchaseRequest request, DbCallback<Boolean> callback) {
        App.getExecutor().execute(() -> {
            boolean success = updatePurchaseRequest(request);
            runOnUIThread(() -> callback.onResult(success));
        });
    }

    public void updatePurchaseRequestStatus(int requestId, String status, DbCallback<Boolean> callback) {
        App.getExecutor().execute(() -> {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(COL_REQUEST_STATUS, status);
            int rows = db.update(TABLE_PURCHASE_REQUESTS, cv,
                    COL_REQUEST_ID + " = ?", new String[]{String.valueOf(requestId)});
            boolean success = rows > 0;

            runOnUIThread(() -> {
                if (callback != null) {
                    callback.onResult(success);
                }
            });
        });
    }

    // === Метод для выполнения кода в главном потоке ===

    private void runOnUIThread(Runnable runnable) {
        new Handler(Looper.getMainLooper()).post(runnable);
    }

    // === Работа с заявками и позициями ===

    public long insertPurchaseRequest(PurchaseRequest request) {
        SQLiteDatabase db = this.getWritableDatabase();
        long requestId;
        try {
            db.beginTransaction();

            ContentValues cv = new ContentValues();
            cv.put(COL_REQUEST_SUPPLIER_ID, request.getSupplierId());
            cv.put(COL_REQUEST_COMMENT, request.getComment());
            cv.put(COL_REQUEST_STATUS, request.getStatus());
            cv.put(COL_REQUEST_CREATED_AT, request.getCreatedAt());

            requestId = db.insert(TABLE_PURCHASE_REQUESTS, null, cv);
            if (requestId == -1) throw new SQLiteException("Не удалось вставить заявку");

            for (PurchaseRequestItem item : request.getItems()) {
                ContentValues itemCv = new ContentValues();
                itemCv.put(COL_ITEM_REQUEST_ID, requestId);
                itemCv.put(COL_ITEM_PRODUCT, item.getProductName());
                itemCv.put(COL_ITEM_QUANTITY, item.getQuantity());
                itemCv.put(COL_ITEM_PRICE, item.getPrice());

                long itemId = db.insert(TABLE_REQUEST_ITEMS, null, itemCv);
                if (itemId == -1) throw new SQLiteException("Не удалось вставить позицию");
            }

            db.setTransactionSuccessful();
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Ошибка при вставке заявки", e);
            requestId = -1;
        } finally {
            db.endTransaction();
        }
        return requestId;
    }

    public PurchaseRequest getPurchaseRequestById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT pr." + COL_REQUEST_ID +
                ", pr." + COL_REQUEST_SUPPLIER_ID +
                ", pr." + COL_REQUEST_COMMENT +
                ", pr." + COL_REQUEST_STATUS +
                ", pr." + COL_REQUEST_CREATED_AT +
                ", c." + COL_COUNTERPARTY_NAME + " AS supplier_name " +
                " FROM " + TABLE_PURCHASE_REQUESTS + " pr " +
                " LEFT JOIN " + TABLE_COUNTERPARTIES + " c ON pr." + COL_REQUEST_SUPPLIER_ID + " = c." + COL_COUNTERPARTY_ID +
                " WHERE pr." + COL_REQUEST_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)});

        PurchaseRequest request = null;
        if (cursor.moveToFirst()) {
            try {
                int supplierId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_REQUEST_SUPPLIER_ID));
                String supplierName = cursor.getString(cursor.getColumnIndexOrThrow("supplier_name"));
                String comment = cursor.getString(cursor.getColumnIndexOrThrow(COL_REQUEST_COMMENT));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(COL_REQUEST_STATUS));
                long createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COL_REQUEST_CREATED_AT));

                List<PurchaseRequestItem> items = getItemsForRequest(id);

                request = new PurchaseRequest(supplierId, supplierName, items, comment);
                request.setId(id);
                request.setStatus(status);
                request.setCreatedAt(createdAt);
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Ошибка при создании объекта заявки", e);
            }
        }
        cursor.close();
        return request;
    }

    public List<PurchaseRequest> getAllPurchaseRequests() {
        List<PurchaseRequest> requests = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT pr." + COL_REQUEST_ID +
                ", pr." + COL_REQUEST_SUPPLIER_ID +
                ", pr." + COL_REQUEST_COMMENT +
                ", pr." + COL_REQUEST_STATUS +
                ", pr." + COL_REQUEST_CREATED_AT +
                ", c." + COL_COUNTERPARTY_NAME + " AS supplier_name " +
                " FROM " + TABLE_PURCHASE_REQUESTS + " pr " +
                " LEFT JOIN " + TABLE_COUNTERPARTIES + " c ON pr." + COL_REQUEST_SUPPLIER_ID + " = c." + COL_COUNTERPARTY_ID +
                " ORDER BY pr." + COL_REQUEST_CREATED_AT + " DESC";
        Cursor cursor = db.rawQuery(query, null);

        while (cursor.moveToNext()) {
            try {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_REQUEST_ID));
                int supplierId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_REQUEST_SUPPLIER_ID));
                String supplierName = cursor.getString(cursor.getColumnIndexOrThrow("supplier_name"));
                String comment = cursor.getString(cursor.getColumnIndexOrThrow(COL_REQUEST_COMMENT));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(COL_REQUEST_STATUS));
                long createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COL_REQUEST_CREATED_AT));

                List<PurchaseRequestItem> items = getItemsForRequest(id);

                PurchaseRequest request = new PurchaseRequest(supplierId, supplierName, items, comment);
                request.setId(id);
                request.setStatus(status);
                request.setCreatedAt(createdAt);
                requests.add(request);
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Ошибка при обработке строки заявки", e);
            }
        }
        cursor.close();
        return requests;
    }

    public List<PurchaseRequestItem> getItemsForRequest(int requestId) {
        List<PurchaseRequestItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_REQUEST_ITEMS, null,
                COL_ITEM_REQUEST_ID + " = ?", new String[]{String.valueOf(requestId)}, null, null, null);

        while (cursor.moveToNext()) {
            try {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ITEM_ID));
                String product = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_PRODUCT));
                int qty = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ITEM_QUANTITY));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_ITEM_PRICE));
                PurchaseRequestItem item = new PurchaseRequestItem(id, product, qty, price, requestId);
                items.add(item);
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Ошибка при обработке позиции заявки", e);
            }
        }
        cursor.close();
        return items;
    }

    public boolean updatePurchaseRequest(PurchaseRequest request) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.beginTransaction();

            ContentValues cv = new ContentValues();
            cv.put(COL_REQUEST_SUPPLIER_ID, request.getSupplierId());
            cv.put(COL_REQUEST_COMMENT, request.getComment());
            cv.put(COL_REQUEST_STATUS, request.getStatus());

            int result = db.update(TABLE_PURCHASE_REQUESTS, cv,
                    COL_REQUEST_ID + " = ?", new String[]{String.valueOf(request.getId())});

            if (result == 0) throw new SQLiteException("Заявка не найдена");

            db.delete(TABLE_REQUEST_ITEMS, COL_ITEM_REQUEST_ID + " = ?",
                    new String[]{String.valueOf(request.getId())});

            for (PurchaseRequestItem item : request.getItems()) {
                ContentValues itemCv = new ContentValues();
                itemCv.put(COL_ITEM_REQUEST_ID, request.getId());
                itemCv.put(COL_ITEM_PRODUCT, item.getProductName());
                itemCv.put(COL_ITEM_QUANTITY, item.getQuantity());
                itemCv.put(COL_ITEM_PRICE, item.getPrice());

                long itemId = db.insert(TABLE_REQUEST_ITEMS, null, itemCv);
                if (itemId == -1) throw new SQLiteException("Не удалось вставить позицию");
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Ошибка при обновлении заявки", e);
            return false;
        } finally {
            db.endTransaction();
        }
    }

    // === Контрагенты ===

    public boolean insertCounterparty(Counterparty counterparty) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_COUNTERPARTY_NAME, counterparty.getName());
        values.put(COL_COUNTERPARTY_PHONE, counterparty.getPhone());
        values.put(COL_COUNTERPARTY_EMAIL, counterparty.getEmail());
        values.put(COL_COUNTERPARTY_ADDRESS, counterparty.getAddress());

        long result = db.insert(TABLE_COUNTERPARTIES, null, values);
        return result != -1;
    }

    public boolean updateCounterparty(Counterparty counterparty) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_COUNTERPARTY_NAME, counterparty.getName());
        values.put(COL_COUNTERPARTY_PHONE, counterparty.getPhone());
        values.put(COL_COUNTERPARTY_EMAIL, counterparty.getEmail());
        values.put(COL_COUNTERPARTY_ADDRESS, counterparty.getAddress());

        int result = db.update(TABLE_COUNTERPARTIES, values, COL_COUNTERPARTY_ID + " = ?",
                new String[]{String.valueOf(counterparty.getId())});
        return result > 0;
    }

    public boolean deleteCounterparty(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_COUNTERPARTIES, COL_COUNTERPARTY_ID + " = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    public Counterparty getCounterpartyById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_COUNTERPARTIES, null,
                COL_COUNTERPARTY_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);

        Counterparty counterparty = null;
        if (cursor.moveToFirst()) {
            counterparty = new Counterparty(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_COUNTERPARTY_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_COUNTERPARTY_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_COUNTERPARTY_PHONE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_COUNTERPARTY_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_COUNTERPARTY_ADDRESS))
            );
        }
        cursor.close();
        return counterparty;
    }

    public List<Counterparty> getAllCounterparties() {
        List<Counterparty> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_COUNTERPARTIES, null, null, null, null, null, COL_COUNTERPARTY_NAME + " ASC");

        while (cursor.moveToNext()) {
            Counterparty c = new Counterparty(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_COUNTERPARTY_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_COUNTERPARTY_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_COUNTERPARTY_PHONE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_COUNTERPARTY_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_COUNTERPARTY_ADDRESS))
            );
            list.add(c);
        }
        cursor.close();
        return list;
    }

    // === Методы статистики ===

    public double getTotalAmountOfAllRequests() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SUM(ri." + COL_ITEM_QUANTITY + " * ri." + COL_ITEM_PRICE + ") " +
                "FROM " + TABLE_REQUEST_ITEMS + " ri " +
                "INNER JOIN " + TABLE_PURCHASE_REQUESTS + " pr ON ri." + COL_ITEM_REQUEST_ID + " = pr." + COL_REQUEST_ID +
                " WHERE pr." + COL_REQUEST_STATUS + " IN (?, ?)";
        Cursor cursor = db.rawQuery(query, new String[]{PurchaseRequest.STATUS_CREATED, PurchaseRequest.STATUS_IN_PROGRESS});
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public int getTotalRequestsCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PURCHASE_REQUESTS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public Map<String, Double> getAmountsByStatus() {
        Map<String, Double> result = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT pr." + COL_REQUEST_STATUS + ", SUM(ri." + COL_ITEM_QUANTITY + " * ri." + COL_ITEM_PRICE + ") " +
                "FROM " + TABLE_PURCHASE_REQUESTS + " pr " +
                "LEFT JOIN " + TABLE_REQUEST_ITEMS + " ri ON pr." + COL_REQUEST_ID + " = ri." + COL_ITEM_REQUEST_ID + " " +
                "GROUP BY pr." + COL_REQUEST_STATUS;
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            String status = cursor.getString(0);
            double amount = cursor.getDouble(1);
            result.put(status, amount);
        }
        cursor.close();
        return result;
    }

    public Map<String, Double> getAmountsByCounterparty() {
        Map<String, Double> result = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT c." + COL_COUNTERPARTY_NAME + ", SUM(ri." + COL_ITEM_QUANTITY + " * ri." + COL_ITEM_PRICE + ") " +
                "FROM " + TABLE_PURCHASE_REQUESTS + " pr " +
                "INNER JOIN " + TABLE_COUNTERPARTIES + " c ON pr." + COL_REQUEST_SUPPLIER_ID + " = c." + COL_COUNTERPARTY_ID + " " +
                "LEFT JOIN " + TABLE_REQUEST_ITEMS + " ri ON pr." + COL_REQUEST_ID + " = ri." + COL_ITEM_REQUEST_ID + " " +
                "WHERE pr." + COL_REQUEST_STATUS + " IN (?, ?) " +
                "GROUP BY c." + COL_COUNTERPARTY_ID;
        Cursor cursor = db.rawQuery(query, new String[]{PurchaseRequest.STATUS_CREATED, PurchaseRequest.STATUS_IN_PROGRESS});
        while (cursor.moveToNext()) {
            String name = cursor.getString(0);
            double amount = cursor.getDouble(1);
            result.put(name, amount);
        }
        cursor.close();
        return result;
    }
}