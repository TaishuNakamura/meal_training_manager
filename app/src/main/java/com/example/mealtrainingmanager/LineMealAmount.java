package com.example.mealtrainingmanager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;

import java.util.ArrayList;

public class LineMealAmount extends AppCompatActivity {

    private LineChart foodChart;

    TodayFoodOpenHelper helper;
    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_line_meal_amount);
        setTitle("食事量推移");

        foodChart = findViewById(R.id.meal_amount_line_chart);

        ArrayList<ILineDataSet> dataSets = new ArrayList<>();

        ArrayList<String> xValues = new ArrayList<>();
        ArrayList<Entry> calorie = new ArrayList<>();
        ArrayList<Entry> protein = new ArrayList<>();
        ArrayList<Entry> carbohydrate = new ArrayList<>();
        ArrayList<Entry> fat = new ArrayList<>();

        if(helper == null){
            helper = new TodayFoodOpenHelper(getApplicationContext());
        }

        if(db == null){
            db = helper.getReadableDatabase();
        }

        Cursor cursor = db.rawQuery("SELECT date, TOTAL(calorie), TOTAL(protein), TOTAL(carbohydrate), TOTAL(fat) FROM todayfoodlistdb GROUP BY date ORDER BY date ASC ", null);

        //表示用のデータ取得
        int number = 0;
        while (cursor.moveToNext()){
            xValues.add(cursor.getString(0));
            calorie.add(new Entry(number, cursor.getFloat(1)));
            protein.add(new Entry(number, cursor.getFloat(2)));
            carbohydrate.add(new Entry(number, cursor.getFloat(3)));
            fat.add(new Entry(number, cursor.getFloat(4)));
            number++;
        }

        //x軸ラベルについて
        XAxis xAxis = foodChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(xValues));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextSize(8);
        xAxis.setLabelRotationAngle(30);

        //y軸ラベルについて
        foodChart.getAxisRight().setEnabled(false);
        YAxis yAxis = foodChart.getAxisLeft();
        //yAxis.setAxisMinimum(0);
        yAxis.setTextSize(10);

        //カロリーのグラフについて
        LineDataSet calorieDataSet = new LineDataSet(calorie, "カロリー");
        calorieDataSet.setValueTextSize(10);
        calorieDataSet.setColor(Color.RED);
        calorieDataSet.setCircleColor(Color.RED);
        calorieDataSet.setCircleHoleColor(Color.RED);
        calorieDataSet.setCircleRadius(3);
        dataSets.add(calorieDataSet);

        //proteinのグラフについて
        LineDataSet proteinDataSet = new LineDataSet(protein, "タンパク質");
        proteinDataSet.setValueTextSize(10);
        proteinDataSet.setColor(Color.BLUE);
        proteinDataSet.setCircleColor(Color.BLUE);
        proteinDataSet.setCircleHoleColor(Color.BLUE);
        proteinDataSet.setCircleRadius(3);
        dataSets.add(proteinDataSet);

        //炭水化物のグラフについて
        LineDataSet carbohydrateDataSet = new LineDataSet(carbohydrate, "炭水化物");
        carbohydrateDataSet.setValueTextSize(10);
        carbohydrateDataSet.setColor(Color.GREEN);
        carbohydrateDataSet.setCircleColor(Color.GREEN);
        carbohydrateDataSet.setCircleHoleColor(Color.GREEN);
        carbohydrateDataSet.setCircleRadius(3);
        dataSets.add(carbohydrateDataSet);

        //脂質のグラフについて
        LineDataSet fatDataSet = new LineDataSet(fat, "脂質");
        fatDataSet.setValueTextSize(10);
        fatDataSet.setColor(Color.MAGENTA);
        fatDataSet.setCircleColor(Color.MAGENTA);
        fatDataSet.setCircleHoleColor(Color.MAGENTA);
        fatDataSet.setCircleRadius(3);
        dataSets.add(fatDataSet);


        LineData lineData = new LineData(dataSets);
        foodChart.setData(lineData);
        foodChart.getDescription().setEnabled(false);
        foodChart.setExtraBottomOffset(foodChart.getExtraBottomOffset() + 20);
        foodChart.setExtraRightOffset(foodChart.getExtraLeftOffset() + 20);
        foodChart.animateY(1500, Easing.Linear);


        foodChart.invalidate();


    }

}
