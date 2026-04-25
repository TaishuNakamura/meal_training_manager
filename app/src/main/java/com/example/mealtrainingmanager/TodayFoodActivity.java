package com.example.mealtrainingmanager;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CursorAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cursoradapter.widget.SimpleCursorAdapter;

public class TodayFoodActivity extends AppCompatActivity implements AdapterView.OnItemClickListener{

    static final int RESULT_TODAY_FOOD = 1000;
    private String date;
    private TodayFoodOpenHelper helper;
    private SQLiteDatabase db;
    private ListView todayFoodList;


    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_today_food);

        Intent intentMain = getIntent();
        date = intentMain.getStringExtra("date");
        setTitle(date + "の食事");


        //食材リストへの遷移
        Button buttonFoodlist = findViewById(R.id.button_food_list);
        buttonFoodlist.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v){
                Intent intentFoodList = new Intent(getApplication(), FoodListActivity.class);
                startActivityForResult(intentFoodList, RESULT_TODAY_FOOD);
            }

        });

        readData();

    }

    protected void onActivityResult( int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);

        //ProfileActivityからの返し
        if(resultCode == RESULT_OK && requestCode == RESULT_TODAY_FOOD &&
                null != intent) {

            if(helper == null){
                helper = new TodayFoodOpenHelper(getApplicationContext());
            }

            if(db == null){
                db = helper.getWritableDatabase();
            }

            String selectFoodName = intent.getStringExtra("selectFoodName");

            double foodAmount = Double.parseDouble(intent.getStringExtra("foodAmount"));
            double selectCalorie = Double.parseDouble(intent.getStringExtra("selectCalorie"));
            double selectProtein = Double.parseDouble(intent.getStringExtra("selectProtein"));
            double selectCarbohydrate = Double.parseDouble(intent.getStringExtra("selectCarbohydrate"));
            double selectFat = Double.parseDouble(intent.getStringExtra("selectFat"));

            insertData(db, selectFoodName, date, foodAmount, selectCalorie, selectProtein, selectCarbohydrate, selectFat);

        }
        readData();
    }


    //データの読み込み
    private void readData(){
        if(helper == null){
            helper = new TodayFoodOpenHelper(getApplicationContext());
        }

        if(db == null){
            db = helper.getReadableDatabase();
        }
        Log.d("debug","**********Cursor");

        Cursor cursor = db.query(
                "todayfoodlistdb",
                null,
                "date = ?",
                new String[]{date},
                null,
                null,
                null
        );


        StringBuilder sbuilder = new StringBuilder();
        todayFoodList = findViewById(R.id.today_food_list);
        //adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        todayFoodList.setAdapter(new SimpleCursorAdapter(this,
                R.layout.list_item_2, cursor,
                new String[] { "foodname", "amount"},
                new int[]{R.id.list_todayfoodname, R.id.list_amount},
                CursorAdapter.FLAG_REGISTER_CONTENT_OBSERVER));


        Log.d("debug","**********"+sbuilder.toString());

        todayFoodList.setOnItemClickListener(this);

    }

    //データの登録
    private void insertData(SQLiteDatabase db, String foodName, String date,double amount, double calorie, double protein, double carbohydrate, double fat){

        ContentValues values = new ContentValues();
        values.put("foodname", foodName);
        values.put("date", date);
        values.put("amount", amount);
        values.put("calorie", calorie*amount/100);
        values.put("protein", protein*amount/100);
        values.put("carbohydrate", carbohydrate*amount/100);
        values.put("fat", fat*amount/100);

        db.insert("todayfoodlistdb", null, values);
    }

    //データの削除
    private void deleteData(SQLiteDatabase db, long id){
        db.delete("todayfoodlistdb","_id = "+ id,null);
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View v, int position, long id){
        alertCheck(id);
    }

    private void alertCheck(final long id) {
        String[] alert_menu = {"削除", "cancel"};

        AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setItems(alert_menu, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int idx) {
                // リストアイテムを選択したときの処理
                // アイテムの削除
                if (idx == 0) {
                    TodayFoodActivity.this.deleteData(db, id);
                    readData();
                }
                // cancel
                else {
                    Log.d("debug", "cancel");
                }
            }
        });
        alert.show();
    }

}
