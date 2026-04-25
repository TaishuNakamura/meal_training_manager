package com.example.mealtrainingmanager;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class ProfileOpenHelper extends SQLiteOpenHelper {

    // データーベースのバージョン
    private static final int DATABASE_VERSION = 1;

    // データーベース名
    private static final String DATABASE_NAME = "Profile.db";
    private static final String TABLE_NAME = "profiledb";
    private static final String _ID = "_id";
    private static final String COLUMN_NAME_DATE = "date";
    private static final String COLUMN_NAME_PURPOSE = "purpose";
    private static final String COLUMN_NAME_WEIGHT = "weight";
    private static final String COLUMN_NAME_HEIGHT = "height";
    private static final String COLUMN_NAME_FAT_PERCENT = "fatpercent";

    private static final String SQL_CREATE_ENTRIES =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    _ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_NAME_DATE + " TEXT UNIQUE," +
                    COLUMN_NAME_PURPOSE + " TEXT," +
                    COLUMN_NAME_WEIGHT + " DOUBLE," +
                    COLUMN_NAME_HEIGHT + " DOUBLE," +
                    COLUMN_NAME_FAT_PERCENT + " DOUBLE)";

    private static final String SQL_DELETE_ENTRIES =
            "DROP TABLE IF EXISTS " + TABLE_NAME;


    ProfileOpenHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);

    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // テーブル作成
        // SQLiteファイルがなければSQLiteファイルが作成される
        db.execSQL(
                SQL_CREATE_ENTRIES
        );

        Log.d("debug", "onCreate(SQLiteDatabase db)");

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // アップデートの判別
        db.execSQL(
                SQL_DELETE_ENTRIES
        );
        onCreate(db);
    }

    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }

}
