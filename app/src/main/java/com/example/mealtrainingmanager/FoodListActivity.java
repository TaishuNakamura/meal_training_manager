package com.example.mealtrainingmanager;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CursorAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cursoradapter.widget.SimpleCursorAdapter;

public class FoodListActivity extends AppCompatActivity implements AdapterView.OnItemClickListener{

    static  final int RESULT_FOOD_REGISTER = 1000;
    private FoodListOpenHelper helper;
    private SQLiteDatabase db;

    private ListView foodlist;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_list);

        setTitle("食材リスト");


        //食材登録画面への遷移
        Button buttonFoodSetting =findViewById(R.id.button_food_setting);
        buttonFoodSetting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentFoodRegister = new Intent(getApplication(), FoodRegisterActivity.class);
                startActivityForResult(intentFoodRegister, RESULT_FOOD_REGISTER);
            }
        });

        readData();



    }

    // FoodRegisterActivityからの結果を受け取る
    protected void onActivityResult( int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);

        if(resultCode == RESULT_OK && requestCode == RESULT_FOOD_REGISTER &&
                null != intent) {


            if(helper == null){
                helper = new FoodListOpenHelper(getApplicationContext());
            }

            if(db == null){
                db = helper.getWritableDatabase();
            }

            String foodName = intent.getStringExtra("foodName");

            double foodCal = Double.parseDouble(intent.getStringExtra("foodCal"));
            double foodProtein = Double.parseDouble(intent.getStringExtra("foodProtein"));
            double foodCarbohydrate = Double.parseDouble(intent.getStringExtra("foodCarbohydrate"));
            double foodFat = Double.parseDouble(intent.getStringExtra("foodFat"));

            insertData(db, foodName, foodCal, foodProtein, foodCarbohydrate, foodFat);

        }
        readData();
    }

    //データの読み込み
    private void readData(){
        if(helper == null){
            helper = new FoodListOpenHelper(getApplicationContext());
        }

        if(db == null){
            db = helper.getReadableDatabase();
        }
        Log.d("debug","**********Cursor");

        Cursor cursor = db.query(
                "foodlistdb",
                null,
                null,
                null,
                null,
                null,
                "foodname ASC"
        );

        StringBuilder sbuilder = new StringBuilder();
        foodlist = findViewById(R.id.food_list);
        foodlist.setAdapter(new SimpleCursorAdapter(this,
                R.layout.list_item, cursor,
                new String[] { "foodname", "calorie", "protein", "carbohydrate", "fat"},
                new int[]{ R.id.list_foodname, R.id.list_cal, R.id.list_protein, R.id.list_carbo, R.id.list_fat},
                CursorAdapter.FLAG_REGISTER_CONTENT_OBSERVER));

        Log.d("debug","**********"+sbuilder.toString());


        foodlist.setOnItemClickListener(this);

    }


    //データの登録
    private void insertData(SQLiteDatabase db, String foodName, double calorie, double protein, double carbohydrate, double fat){

        ContentValues values = new ContentValues();
        values.put("foodname", foodName);
        values.put("calorie", calorie);
        values.put("protein", protein);
        values.put("carbohydrate", carbohydrate);
        values.put("fat", fat);

        db.insert("foodlistdb", null, values);
    }

    private void deleteData(SQLiteDatabase db, long id){
        db.delete("foodlistdb","_id = "+ id,null);
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View v, int position, long id){
        alertCheck(id);
    }

    private void alertCheck(final long id) {
        String[] alert_menu = {"今日の食事に登録","削除", "cancel"};

        AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setItems(alert_menu, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int idx) {
                // リストアイテムを選択したときの処理

                if (idx == 0) {
                    setAmount(id);
                }
                // アイテムの削除
                else if (idx == 1){
                    FoodListActivity.this.deleteData(db, id);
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

    private void setAmount(long id){

        Cursor cursor = db.query(
                "foodlistdb",
                new String[] { "foodname", "calorie", "protein", "carbohydrate", "fat" },
                "_id = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null,
                null
        );

        cursor.moveToFirst();

        final String selectFoodName = cursor.getString(0);
        final String selectCalorie = cursor.getString(1);
        final String selectProtein = cursor.getString(2);
        final String selectCarbohydrate = cursor.getString(3);
        final String selectFat = cursor.getString(4);

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);

        //ダイアログ内のEditText作成
        final EditText editGram = new EditText(this);
        editGram.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL); //入力制限
        editGram.setHint("数値を入力してください");

        //アラートのダイアログ設定
        alertDialogBuilder.setTitle(selectFoodName);
        alertDialogBuilder.setMessage("何グラム食べましたか？");
        alertDialogBuilder.setView(editGram);

        //Yesボタンのコールバックリスナーを登録
        alertDialogBuilder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //
                String foodAmount = editGram.getText().toString();

                if(foodAmount.length() != 0){

                    Intent intentTodayFood = new Intent();
                    intentTodayFood.putExtra("foodAmount", foodAmount);
                    intentTodayFood.putExtra("selectFoodName", selectFoodName);
                    intentTodayFood.putExtra("selectCalorie", selectCalorie);
                    intentTodayFood.putExtra("selectProtein", selectProtein);
                    intentTodayFood.putExtra("selectCarbohydrate", selectCarbohydrate);
                    intentTodayFood.putExtra("selectFat", selectFat);

                    setResult(RESULT_OK, intentTodayFood);
                    finish();

                }else {
                    Toast.makeText(FoodListActivity.this, "値を入力してください", Toast.LENGTH_SHORT).show();
                }
            }
        });

        //Noボタンのコールバックリスナーを登録
        alertDialogBuilder.setNeutralButton("NO", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {}});
        //キャンセルができるように設定
        alertDialogBuilder.setCancelable(true);

        AlertDialog alertDialog = alertDialogBuilder.create();

        alertDialog.show();



    }



}
