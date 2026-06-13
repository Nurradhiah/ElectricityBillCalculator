package com.example.individualproject;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database info
    private static final String DB_NAME    = "electricity.db";
    private static final int    DB_VERSION = 1;

    // Table and column names
    public static final String TABLE      = "bills";
    public static final String COL_ID     = "_id";
    public static final String COL_MONTH  = "month";
    public static final String COL_UNITS  = "units";
    public static final String COL_TOTAL  = "total_charges";
    public static final String COL_REBATE = "rebate";
    public static final String COL_FINAL  = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }


    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE + " (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH  + " TEXT, " +
                COL_UNITS  + " INTEGER, " +
                COL_TOTAL  + " REAL, " +
                COL_REBATE + " REAL, " +
                COL_FINAL  + " REAL)";
        db.execSQL(createTable);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // INSERT a new bill record
    public long insertBill(String month, int units, double total, double rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_MONTH,  month);
        cv.put(COL_UNITS,  units);
        cv.put(COL_TOTAL,  total);
        cv.put(COL_REBATE, rebate);
        cv.put(COL_FINAL,  finalCost);
        long result = db.insert(TABLE, null, cv);
        db.close();
        return result;
    }


    public Cursor getAllBills() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY _id DESC", null);
    }


    public Cursor getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE + " WHERE _id = ?",
                new String[]{String.valueOf(id)});
    }


    public boolean updateBill(int id, String month, int units, double total, double rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_MONTH,  month);
        cv.put(COL_UNITS,  units);
        cv.put(COL_TOTAL,  total);
        cv.put(COL_REBATE, rebate);
        cv.put(COL_FINAL,  finalCost);
        int rows = db.update(TABLE, cv, "_id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }


    public boolean deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE, "_id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }
}
