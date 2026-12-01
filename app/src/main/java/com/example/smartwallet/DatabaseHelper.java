package com.example.smartwallet;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "smart_wallet.db";
    private static final int DATABASE_VERSION = 1;

    // Table & Columns
    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_AMOUNT = "amount";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_DATE = "date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_AMOUNT + " REAL, " +
                COLUMN_CATEGORY + " TEXT, " +
                COLUMN_TYPE + " TEXT, " +
                COLUMN_DATE + " TEXT)";
        db.execSQL(CREATE_TABLE);

        // Pre-populate initial dummy sample transactions
        seedData(db);
    }

    private void seedData(SQLiteDatabase db) {
        insertSample(db, "Monthly Salary", 3500.00, "Salary", "Income", "2025-02-01");
        insertSample(db, "Supermarket Grocery", 145.50, "Food & Dining", "Expense", "2025-02-05");
        insertSample(db, "Freelance Design", 450.00, "Freelance", "Income", "2025-02-10");
        insertSample(db, "Electricity & Internet Bill", 120.00, "Bills & Utilities", "Expense", "2025-02-14");
        insertSample(db, "Restaurant Dinner", 65.00, "Food & Dining", "Expense", "2025-02-18");
        insertSample(db, "Uber Rides", 35.20, "Transportation", "Expense", "2025-02-22");
    }

    private void insertSample(SQLiteDatabase db, String title, double amount, String category, String type, String date) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TITLE, title);
        cv.put(COLUMN_AMOUNT, amount);
        cv.put(COLUMN_CATEGORY, category);
        cv.put(COLUMN_TYPE, type);
        cv.put(COLUMN_DATE, date);
        db.insert(TABLE_TRANSACTIONS, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        onCreate(db);
    }

    // CRUD OPERATIONS

    public boolean addTransaction(TransactionModel trans) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TITLE, trans.getTitle());
        cv.put(COLUMN_AMOUNT, trans.getAmount());
        cv.put(COLUMN_CATEGORY, trans.getCategory());
        cv.put(COLUMN_TYPE, trans.getType());
        cv.put(COLUMN_DATE, trans.getDate());

        long result = db.insert(TABLE_TRANSACTIONS, null, cv);
        return result != -1;
    }

    public List<TransactionModel> getAllTransactions() {
        List<TransactionModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS + " ORDER BY " + COLUMN_ID + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));

                list.add(new TransactionModel(id, title, amount, category, type, date));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<TransactionModel> getTransactionsByType(String filterType) {
        List<TransactionModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_TYPE + "=? ORDER BY " + COLUMN_ID + " DESC", new String[]{filterType});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));

                list.add(new TransactionModel(id, title, amount, category, type, date));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean updateTransaction(TransactionModel trans) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TITLE, trans.getTitle());
        cv.put(COLUMN_AMOUNT, trans.getAmount());
        cv.put(COLUMN_CATEGORY, trans.getCategory());
        cv.put(COLUMN_TYPE, trans.getType());
        cv.put(COLUMN_DATE, trans.getDate());

        int count = db.update(TABLE_TRANSACTIONS, cv, COLUMN_ID + "=?", new String[]{String.valueOf(trans.getId())});
        return count > 0;
    }

    public boolean deleteTransaction(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int count = db.delete(TABLE_TRANSACTIONS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        return count > 0;
    }

    public double getTotalIncome() {
        double total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_TYPE + "='Income'", null);
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public double getTotalExpense() {
        double total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_TYPE + "='Expense'", null);
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public double getTotalBalance() {
        return getTotalIncome() - getTotalExpense();
    }

    public String getTopExpenseCategory() {
        String category = "N/A";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_CATEGORY + ", SUM(" + COLUMN_AMOUNT + ") as total FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_TYPE + "='Expense' GROUP BY " + COLUMN_CATEGORY + " ORDER BY total DESC LIMIT 1", null);
        if (cursor.moveToFirst()) {
            category = cursor.getString(0);
        }
        cursor.close();
        return category;
    }
}
