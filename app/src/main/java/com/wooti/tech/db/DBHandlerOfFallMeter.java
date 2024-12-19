package com.wooti.tech.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.wooti.tech.domain.Ton;
import com.wooti.tech.domain.report.FallMeter;
import com.wooti.tech.domain.report.Piece;
import com.wooti.tech.domain.report.SqlFallMeter;
import com.wooti.tech.domain.report.SqlPiece;

import java.util.ArrayList;
import java.util.List;


public class DBHandlerOfFallMeter {

    public static final String TABLE_NAME = "TB_FALL_METER";

    private DBHelper dbHelper;
    private SQLiteDatabase db;

    public DBHandlerOfFallMeter(Context context) {
        this.dbHelper = new DBHelper(context);
        this.db = dbHelper.getWritableDatabase();
    }

    public boolean insertPiece(SqlFallMeter sqlFallMeter) {
        Log.e("HJLEE", "piece : " + sqlFallMeter.toString());
        ContentValues values = new ContentValues();
        values.put("reportIdx", sqlFallMeter.getReportIdx());
        values.put("name", sqlFallMeter.getName());
        values.put("value", sqlFallMeter.getValue());
        return (int) db.insert(TABLE_NAME, null, values) > 0;

    }

    public Integer allDelete() {
        return db.delete(TABLE_NAME, null, null);
    }

    public List<Ton> selectOne(String reportIdx){

        List<Ton> tons = new ArrayList<>();
        this.db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("select * from " + TABLE_NAME + " where reportIdx = ? ", new String[]{ reportIdx });
        while (c.moveToNext()){
            Ton ton = new Ton();
            String name = c.getString(c.getColumnIndex("name"));
            ton.setName(name);
            String value = c.getString(c.getColumnIndex("value"));
            ton.setValue(value);
            tons.add(ton);
        }
        return tons;
    }
    public int delete(String reportIdx) {
        return db.delete(TABLE_NAME, "reportIdx = ?", new String[]{reportIdx});
    }
}
