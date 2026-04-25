package com.example.mealtrainingmanager;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cursoradapter.widget.SimpleCursorAdapter;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import org.w3c.dom.Text;

import java.text.SimpleDateFormat;
import java.util.Date;

public class MainActivity extends AppCompatActivity{

    private static MainActivity instance;

    static final int RESULT_PROFILEACTIVITY = 1000;
    static final int RESULT_TRAININGREGISTER = 2000;

    private TodayFoodOpenHelper helper;
    private SQLiteDatabase db;

    private ProfileOpenHelper phelper;
    private SQLiteDatabase pdb;

    private TrainingOpenHelper thelper;
    private SQLiteDatabase tdb;


    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor edit;
    Date d = new Date();
    SimpleDateFormat todayDate = new SimpleDateFormat("yyyy年MM月dd日");
    final String td = todayDate.format(d);


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        instance = this;

        setTitle(td);

        //初回起動判定
        sharedPreferences = getSharedPreferences("Prefernce Name", MODE_PRIVATE);;
        edit = sharedPreferences.edit();
        if(sharedPreferences.getBoolean("Launched", false) == false){
            Log.d("Log0","初回起動時です");

            Intent intentProfile = new Intent(getApplication(), ProfileActivity.class);
            intentProfile.putExtra("date", td);
            startActivityForResult(intentProfile, RESULT_PROFILEACTIVITY);

            edit.putBoolean("Launched", true);
            edit.apply();
        }else{
            readDataTodayPFC(td);
            readLatestProfileData();
        }


        //食材リスト画面への遷移
        Button buttonTodayFood =findViewById(R.id.button_today_meal);
        buttonTodayFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String selectDate = getTitle().toString();
                Intent intentTodayFood = new Intent(getApplication(), TodayFoodActivity.class);
                intentTodayFood.putExtra("date", selectDate);
                startActivity(intentTodayFood);
            }
        });

        //トレーニング登録画面への遷移
        Button buttonTrainingRegister = findViewById(R.id.button_training);
        buttonTrainingRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentTrainingRegister = new Intent(getApplication(), TrainingRegisterActivity.class);
                startActivityForResult(intentTrainingRegister, RESULT_TRAININGREGISTER);
            }
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        String selectDate = getTitle().toString();
        readDataTodayPFC(selectDate);
    }

    // オプションメニューを作成する
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.custum_menu, menu);
        // オプションメニュー表示する場合はtrue
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        int id = menuItem.getItemId();


        if (id == R.id.action_profile) {
            Intent intentProfile = new Intent(getApplication(), ProfileActivity.class);
            intentProfile.putExtra("date", td);
            startActivityForResult(intentProfile, RESULT_PROFILEACTIVITY);
            return true;

            //体重推移のグラフ表示
        } else if (id == R.id.action_graph_weight) {
            Intent intentWeightGraph = new Intent(getApplication(), LineWeightActivity.class);
            startActivity(intentWeightGraph);
            return true;

            //食事量推移のグラフ表示
        } else if (id == R.id.action_graph_meal_amount) {
            Intent intentMealAmount = new Intent(getApplication(), LineMealAmount.class);
            startActivity(intentMealAmount);
            return true;

        } else if (id == R.id.action_calender) {
            CalendarDialog dialog = new CalendarDialog();
            dialog.show(getFragmentManager(), "calender");
            return true;
        }

        return super.onOptionsItemSelected(menuItem);
    }

    //遷移先からの結果の取得
    protected void onActivityResult( int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);

        //ProfileActivityからの返し
        if(resultCode == RESULT_OK && requestCode == RESULT_PROFILEACTIVITY &&
                null != intent) {

            if(phelper == null){
                phelper = new ProfileOpenHelper(getApplicationContext());
            }

            if(pdb == null){
                pdb = phelper.getWritableDatabase();
            }

            String date = getTitle().toString();
            String purpose = intent.getStringExtra("purpose");
            double weight = Double.parseDouble(intent.getStringExtra("weight"));
            double height = Double.parseDouble(intent.getStringExtra("height"));
            double fatpercent = Double.parseDouble(intent.getStringExtra("fat_percent"));

            insertProfileData(pdb, date, purpose, weight, height, fatpercent);
            readLatestProfileData();

        }

        if(resultCode == RESULT_OK && requestCode == RESULT_TRAININGREGISTER &&
                null != intent){

            if(thelper == null){
                thelper = new TrainingOpenHelper(getApplicationContext());
            }

            if(tdb == null){
                tdb = thelper.getWritableDatabase();
            }

            String date = getTitle().toString();
            String trainingSite = intent.getStringExtra("site");
            int trainingVolume = intent.getIntExtra("volume", 0);

            insertTrainingData(tdb, date, trainingSite, trainingVolume);
            readTrainingData(date);

        }

    }


    public void readDataTodayPFC(String selectDate){

        if(helper == null){
            helper = new TodayFoodOpenHelper(getApplicationContext());
        }

        if(db == null){
            db = helper.getReadableDatabase();
        }
        Log.d("debug","**********Cursor");


        Cursor cursor = db.rawQuery("SELECT TOTAL(calorie), TOTAL(protein), TOTAL(carbohydrate), TOTAL(fat) FROM todayfoodlistdb WHERE date = ?", new String[]{selectDate});

        cursor.moveToFirst();
        TextView calorieText = findViewById(R.id.cal_sum);
        calorieText.setText(cursor.getString(0));

        TextView proteinText = findViewById(R.id.protein_sum);
        proteinText.setText(cursor.getString(1));

        TextView carbohydrateText = findViewById(R.id.carbo_sum);
        carbohydrateText.setText(cursor.getString(2));

        TextView fatText = findViewById(R.id.fat_sum);
        fatText.setText(cursor.getString(3));


        StringBuilder sbuilder = new StringBuilder();

        cursor.close();

        Log.d("debug","**********"+sbuilder.toString());


    }

    public static MainActivity getInstance(){
        return instance;
    }

    //身体情報の登録
    private void insertProfileData(SQLiteDatabase db, String date, String purpose, double weight, double height, double fatpercent){


        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("purpose", purpose);
        values.put("weight", weight);
        values.put("height", height);
        values.put("fatpercent", fatpercent);

        db.insertWithOnConflict("profiledb", null, values, SQLiteDatabase.CONFLICT_REPLACE);

    }


    //一番最新の身体情報を読み込んで目安量をセット
    private void readLatestProfileData(){

        if(phelper == null){
            phelper = new ProfileOpenHelper(getApplicationContext());
        }

        if(pdb == null){
            pdb = phelper.getReadableDatabase();
        }
        Log.d("debug","**********Cursor");

        Cursor cursor = pdb.query(
                "profiledb",
                new String[] {"purpose", "weight", "height", "fatpercent"},
                null,
                null,
                null,
                null,
                "date ASC"
        );
        cursor.moveToLast();


        String latestPurpose = cursor.getString(0);
        double latestWeight = cursor.getDouble(1);
        double latestHeight = cursor.getDouble(2);
        double latestFatPercent = cursor.getDouble(3);

        double guideCalorie;
        double guideProtein;
        double guideCarbohydrate;
        double guideFat;

        TextView guideCalorieText = findViewById(R.id.cal_guide);
        TextView guideProteinText = findViewById(R.id.protein_guide);
        TextView guideCarbohydrateText = findViewById(R.id.carbohydrate_guide);
        TextView guideFatText = findViewById(R.id.fat_guide);


        try {
            if(latestPurpose.equals("減量")){
                guideCalorie = (10*latestWeight + 6.25*latestHeight - 5*25 + 5)*1.5*0.8;
                guideProtein = latestWeight*2;
                guideFat = guideCalorie*0.25/9;
                guideCarbohydrate = (guideCalorie - guideProtein*4 - guideCalorie*0.25)/4;

                guideCalorieText.setText(String.valueOf(Math.round(guideCalorie)));
                guideProteinText.setText(String.valueOf(Math.round(guideProtein)));
                guideCarbohydrateText.setText(String.valueOf(Math.round(guideCarbohydrate)));
                guideFatText.setText(String.valueOf(Math.round(guideFat)));

            }
            else if(latestPurpose.equals("維持")){
                guideCalorie = (10*latestWeight + 6.25*latestHeight - 5*25 + 5)*1.5;
                guideProtein = latestWeight*2;
                guideFat = guideCalorie*0.25/9;
                guideCarbohydrate = (guideCalorie - guideProtein*4 - guideCalorie*0.25)/4;

                guideCalorieText.setText(String.valueOf(Math.round(guideCalorie)));
                guideProteinText.setText(String.valueOf(Math.round(guideProtein)));
                guideCarbohydrateText.setText(String.valueOf(Math.round(guideCarbohydrate)));
                guideFatText.setText(String.valueOf(Math.round(guideFat)));
            }
            else if(latestPurpose.equals("増量")){
                guideCalorie = (10*latestWeight + 6.25*latestHeight - 5*25 + 5)*1.5*1.2;
                guideProtein = latestWeight*2;
                guideFat = guideCalorie*0.25/9;
                guideCarbohydrate = (guideCalorie - guideProtein*4 - guideCalorie*0.25)/4;

                guideCalorieText.setText(String.valueOf(Math.round(guideCalorie)));
                guideProteinText.setText(String.valueOf(Math.round(guideProtein)));
                guideCarbohydrateText.setText(String.valueOf(Math.round(guideCarbohydrate)));
                guideFatText.setText(String.valueOf(Math.round(guideFat)));
            }
        }catch (NullPointerException e){
            System.out.println(e);
        }



        StringBuilder sbuilder = new StringBuilder();

        cursor.close();

        Log.d("debug","**********"+sbuilder.toString());


    }

    //トレーニング情報の登録
    private void insertTrainingData(SQLiteDatabase db, String date, String site, int volume){

        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("site", site);
        values.put("volume", volume);

        db.insert("trainingdb", null, values);

    }

    //表示された日付のトレーニングボリュームを表示
    public void readTrainingData(String date){

        if(thelper == null){
            thelper = new TrainingOpenHelper(getApplicationContext());
        }

        if(tdb == null){
            tdb = thelper.getReadableDatabase();
        }
        Log.d("debug","**********Cursor");

        Cursor cursor = tdb.rawQuery("SELECT site, TOTAL(volume) FROM trainingdb WHERE date = ? GROUP BY site", new String[]{date});

        StringBuilder sbuilder = new StringBuilder();

        while(cursor.moveToNext()){
            sbuilder.append(cursor.getString(0));
            sbuilder.append(": ");
            sbuilder.append(cursor.getInt(1));
            sbuilder.append("\n");
        }

        cursor.close();

        Log.d("debug","**********"+sbuilder.toString());
        TextView trainingText = findViewById(R.id.today_training_text);

        if(sbuilder.toString().length() != 0) {
            trainingText.setText(sbuilder.toString());
        }
        else{
            trainingText.setText("本日のトレーニングはまだありません。");
        }

    }

}