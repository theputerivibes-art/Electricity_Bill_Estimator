package com.example.billestimator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** Local / offline database menggunakan SQLite. */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "electricity_bill.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "bills";
    private static final String COL_ID = "id";
    private static final String COL_MONTH = "month";
    private static final String COL_MONTH_NO = "month_no";
    private static final String COL_UNIT = "unit";
    private static final String COL_REBATE = "rebate";
    private static final String COL_TOTAL = "total_charges";
    private static final String COL_FINAL = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " TEXT NOT NULL, "
                + COL_MONTH_NO + " INTEGER NOT NULL, "
                + COL_UNIT + " INTEGER NOT NULL, "
                + COL_REBATE + " REAL NOT NULL, "
                + COL_TOTAL + " REAL NOT NULL, "
                + COL_FINAL + " REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private ContentValues toValues(Bill bill) {
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, bill.getMonth());
        values.put(COL_MONTH_NO, bill.getMonthNo());
        values.put(COL_UNIT, bill.getUnit());
        values.put(COL_REBATE, bill.getRebate());
        values.put(COL_TOTAL, bill.getTotalCharges());
        values.put(COL_FINAL, bill.getFinalCost());
        return values;
    }

    private Bill fromCursor(Cursor c) {
        return new Bill(
                c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_MONTH)),
                c.getInt(c.getColumnIndexOrThrow(COL_MONTH_NO)),
                c.getInt(c.getColumnIndexOrThrow(COL_UNIT)),
                c.getDouble(c.getColumnIndexOrThrow(COL_REBATE)),
                c.getDouble(c.getColumnIndexOrThrow(COL_TOTAL)),
                c.getDouble(c.getColumnIndexOrThrow(COL_FINAL)));
    }

    /** CREATE */
    public long insertBill(Bill bill) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE, null, toValues(bill));
    }

    /** READ semua - disusun ikut bulan (Jan -> Dec) */
    public List<Bill> getAllBills() {
        List<Bill> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE, null, null, null, null, null,
                COL_MONTH_NO + " ASC, " + COL_ID + " ASC")) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }

    /** READ satu rekod */
    public Bill getBill(long id) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    /** UPDATE */
    public int updateBill(Bill bill) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE, toValues(bill), COL_ID + "=?",
                new String[]{String.valueOf(bill.getId())});
    }

    /** DELETE */
    public int deleteBill(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
    }
}
