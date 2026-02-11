package com.example.dailyspending;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.format.DateFormat;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DBHelper extends SQLiteOpenHelper {

    public DBHelper(Context context) {
        super(context, "DailySpending.db", null, 3); // Updated to version 3
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "email TEXT UNIQUE, " +
                "password TEXT)");

        db.execSQL("CREATE TABLE expenses (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "title TEXT NOT NULL, " +
                "amount REAL NOT NULL, " +
                "date TEXT NOT NULL, " +
                "category TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES users(id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS expenses");
        onCreate(db);
    }

    public boolean insertUser(String name, String email, String password) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getWritableDatabase();
            cursor = db.rawQuery("SELECT * FROM users WHERE email = ?", new String[]{email});
            if (cursor.getCount() > 0) {
                return false;
            }
            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("email", email);
            values.put("password", password); // TODO: Hash password in production
            long result = db.insert("users", null, values);
            return result != -1;
        } catch (SQLiteException e) {
            Log.e("DBHelper", "Error in insertUser: " + e.getMessage());
            return false;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public boolean loginUser(String email, String password) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM users WHERE email = ? AND password = ?", new String[]{email, password});
            boolean exists = cursor.getCount() > 0;
            return exists;
        } catch (SQLiteException e) {
            Log.e("DBHelper", "Error in loginUser: " + e.getMessage());
            return false;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public boolean insertExpense(String userId, String title, String amount, String date, String category) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("user_id", userId);
            values.put("title", title);
            values.put("amount", Double.parseDouble(amount));
            values.put("date", date);
            values.put("category", category);
            long result = db.insert("expenses", null, values);
            return result != -1;
        } catch (SQLiteException | NumberFormatException e) {
            Log.e("DBHelper", "Error in insertExpense: " + e.getMessage());
            return false;
        }
    }

    public List<Expense> getAllExpenses(String userId) {
        List<Expense> expenseList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM expenses WHERE user_id = ? ORDER BY date DESC", new String[]{userId});
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                    double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                    String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                    expenseList.add(new Expense(id, title, amount, date, category));
                } while (cursor.moveToNext());
            }
        } catch (SQLiteException e) {
            Log.e("DBHelper", "Error in getAllExpenses: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }
        return expenseList;
    }

    public Expense getExpenseById(int id, String userId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM expenses WHERE id = ? AND user_id = ?", new String[]{String.valueOf(id), userId});
            if (cursor.moveToFirst()) {
                Expense expense = new Expense(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("amount")),
                        cursor.getString(cursor.getColumnIndexOrThrow("date")),
                        cursor.getString(cursor.getColumnIndexOrThrow("category"))
                );
                return expense;
            }
        } catch (SQLiteException e) {
            Log.e("DBHelper", "Error in getExpenseById: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    public boolean updateExpense(Expense expense, String userId) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("title", expense.getTitle());
            values.put("amount", expense.getAmount());
            values.put("date", expense.getDate());
            values.put("category", expense.getCategory());
            int rows = db.update("expenses", values, "id = ? AND user_id = ?", new String[]{String.valueOf(expense.getId()), userId});
            return rows > 0;
        } catch (SQLiteException e) {
            Log.e("DBHelper", "Error in updateExpense: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteExpenseById(int id, String userId) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            int deletedRows = db.delete("expenses", "id = ? AND user_id = ?", new String[]{String.valueOf(id), userId});
            return deletedRows > 0;
        } catch (SQLiteException e) {
            Log.e("DBHelper", "Error in deleteExpenseById: " + e.getMessage());
            return false;
        }
    }

    public double getSpentThisMonth(String userId) {
        double total = 0;
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            String monthPrefix = DateFormat.format("yyyy-MM", System.currentTimeMillis()).toString();
            cursor = db.rawQuery(
                    "SELECT SUM(amount) FROM expenses WHERE user_id = ? AND date LIKE ?",
                    new String[]{userId, monthPrefix + "%"}
            );
            if (cursor.moveToFirst()) {
                total = cursor.isNull(0) ? 0 : cursor.getDouble(0);
            }
        } catch (SQLiteException e) {
            Log.e("DBHelper", "Error in getSpentThisMonth: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }
        return total;
    }

    public double getMonthlyTotalExpense(String userId) {
        return getSpentThisMonth(userId); // Alias for ReportsFragment
    }

    public List<ReportsFragment.CategoryAmount> getSpendingPerCategory(String userId) {
        List<ReportsFragment.CategoryAmount> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            String monthPrefix = DateFormat.format("yyyy-MM", System.currentTimeMillis()).toString();
            cursor = db.rawQuery(
                    "SELECT category, SUM(amount) as total FROM expenses WHERE user_id = ? AND date LIKE ? GROUP BY category",
                    new String[]{userId, monthPrefix + "%"}
            );
            if (cursor.moveToFirst()) {
                do {
                    String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                    if (category == null) category = "Uncategorized";
                    double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
                    list.add(new ReportsFragment.CategoryAmount(category, total));
                } while (cursor.moveToNext());
            }
        } catch (SQLiteException e) {
            Log.e("DBHelper", "Error in getSpendingPerCategory: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    public Map<String, Double> getTotalExpensesByCategory(String userId) {
        Map<String, Double> map = new HashMap<>();
        List<ReportsFragment.CategoryAmount> list = getSpendingPerCategory(userId);
        for (ReportsFragment.CategoryAmount item : list) {
            map.put(item.category, item.amount);
        }
        return map;
    }

    public List<MonthAmount> getLast6MonthsSpending(String userId) {
        List<MonthAmount> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery(
                    "SELECT substr(date, 1, 7) as month, SUM(amount) as total " +
                            "FROM expenses WHERE user_id = ? " +
                            "GROUP BY month ORDER BY month ASC LIMIT 6",
                    new String[]{userId});
            if (cursor.moveToFirst()) {
                do {
                    String month = cursor.getString(cursor.getColumnIndexOrThrow("month"));
                    double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
                    list.add(new MonthAmount(month, total));
                } while (cursor.moveToNext());
            }
        } catch (SQLiteException e) {
            Log.e("DBHelper", "Error in getLast6MonthsSpending: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    public static class MonthAmount {
        public String month;
        public double amount;

        public MonthAmount(String month, double amount) {
            this.month = month;
            this.amount = amount;
        }
    }
    public String getUserNameByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name FROM users WHERE email = ?", new String[]{email});
        String name = "User";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        return name;
    }
}