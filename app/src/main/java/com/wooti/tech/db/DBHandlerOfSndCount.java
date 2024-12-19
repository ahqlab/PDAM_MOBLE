package com.wooti.tech.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.wooti.tech.domain.SndCount;
import com.wooti.tech.domain.report.Penetration;
import com.wooti.tech.util.util.DateUtil;

import java.util.ArrayList;
import java.util.List;


public class DBHandlerOfSndCount {

    public static final String TABLE_NAME = "TB_SENDING_COUNT";

    private DBHelper dbHelper;
    private SQLiteDatabase db;

    public DBHandlerOfSndCount(Context context) {
        this.dbHelper = new DBHelper(context);
        this.db = dbHelper.getWritableDatabase();
    }

    public boolean insert(SndCount sndCount) {
        ContentValues values = new ContentValues();
        values.put("sndCount", sndCount.getSndCount());
        values.put("currentDateTime", DateUtil.getCurrentDateTime());
        return (int) db.insert(TABLE_NAME, null, values) > 0;
    }

    public int getCount(){
        Cursor c = db.rawQuery("select * from " + TABLE_NAME + " where currentDateTime = ? ", new String[]{ DateUtil.getCurrentDateTime() });
        return c.getCount();
    }

    public int deleteNotToday() {
        return db.delete(TABLE_NAME, "currentDateTime <> ?", new String[]{DateUtil.getCurrentDateTime()});
    }

    public  List<SndCount> findByAll() {
        List<SndCount> list = new ArrayList<SndCount>();
        this.db = dbHelper.getReadableDatabase();
        //Cursor c = db.query(TABLE_NAME, null,null,null,null,null,"id desc");
        Cursor c = db.rawQuery("select * from " + TABLE_NAME + " where currentDateTime = ?  order by id desc", new String[]{ DateUtil.getCurrentDateTime()  } );
        while (c.moveToNext()){
            SndCount sndCountVO = new SndCount();
            String sndCount = c.getString(c.getColumnIndex("sndCount"));
            sndCountVO.setSndCount(sndCount);
            String currentDateTime = c.getString(c.getColumnIndex("currentDateTime"));
            sndCountVO.setCurrentDateTime(currentDateTime);
            list.add(sndCountVO);
        }
        c.close();
        return list;
    }
}
