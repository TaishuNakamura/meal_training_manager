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

public class LineWeightActivity extends AppCompatActivity {

    private LineChart mChart;

    ProfileOpenHelper phelper;
    private SQLiteDatabase pdb;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_line_weight);
        setTitle("体重の推移");

        mChart = findViewById(R.id.weight_line_chart);

        ArrayList<ILineDataSet> dataSets = new ArrayList<>();

        ArrayList<String> xValues = new ArrayList<>();
        ArrayList<Entry> entry = new ArrayList<>();

        if(phelper == null){
            phelper = new ProfileOpenHelper(getApplicationContext());
        }

        if(pdb == null){
            pdb = phelper.getReadableDatabase();
        }

        Cursor cursor = pdb.query(
                "profiledb",
                new String[]{"date", "weight"},
                null,
                null,
                null,
                null,
                "date ASC"
        );

        //表示用のデータ取得
        int number = 0;
        while (cursor.moveToNext()){
            xValues.add(cursor.getString(0));
            entry.add(new Entry(number, cursor.getFloat(1)));
            number++;
        }

        //x軸ラベルについて
        XAxis xAxis = mChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(xValues));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextSize(8);
        xAxis.setLabelRotationAngle(30);

        //y軸ラベルについて
        mChart.getAxisRight().setEnabled(false);
        YAxis yAxis = mChart.getAxisLeft();
        yAxis.setAxisMinimum(0);
        yAxis.setTextSize(10);

        //線、点について
        LineDataSet valueDataSet = new LineDataSet(entry, "体重");
        valueDataSet.setValueTextSize(10);
        valueDataSet.setColor(Color.RED);
        valueDataSet.setCircleColor(Color.RED);
        valueDataSet.setCircleHoleColor(Color.RED);
        valueDataSet.setCircleRadius(3);
        dataSets.add(valueDataSet);

        LineData lineData = new LineData(dataSets);
        mChart.setData(lineData);
        mChart.getDescription().setEnabled(false);
        mChart.setExtraBottomOffset(mChart.getExtraBottomOffset() + 20);
        mChart.setExtraRightOffset(mChart.getExtraLeftOffset() + 20);
        mChart.animateY(1500, Easing.Linear);


        mChart.invalidate();


    }

}
