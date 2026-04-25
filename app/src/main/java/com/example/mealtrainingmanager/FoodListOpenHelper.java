package com.example.mealtrainingmanager;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class FoodListOpenHelper extends SQLiteOpenHelper {

    // データーベースのバージョン
    private static final int DATABASE_VERSION = 1;

    // データーベース名
    private static final String DATABASE_NAME = "FoodListDB.db";
    private static final String TABLE_NAME = "foodlistdb";
    private static final String _ID = "_id";
    private static final String COLUMN_NAME_FOOD = "foodname";
    private static final String COLUMN_NAME_CALORIE = "calorie";
    private static final String COLUMN_NAME_PROTEIN = "protein";
    private static final String COLUMN_NAME_CARBOHYDRATE = "carbohydrate";
    private static final String COLUMN_NAME_FAT = "fat";

    private static final String SQL_CREATE_ENTRIES =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    _ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_NAME_FOOD + " TEXT," +
                    COLUMN_NAME_CALORIE + " DOUBLE," +
                    COLUMN_NAME_PROTEIN + " DOUBLE," +
                    COLUMN_NAME_CARBOHYDRATE + " DOUBLE," +
                    COLUMN_NAME_FAT + " DOUBLE)";

    private static final String SQL_DELETE_ENTRIES =
            "DROP TABLE IF EXISTS " + TABLE_NAME;


    FoodListOpenHelper(Context context) {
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
