package com.example.mealtrainingmanager;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.DialogFragment;
import android.icu.util.Calendar;
import android.os.Bundle;
import android.widget.DatePicker;

import java.text.SimpleDateFormat;



public class CalendarDialog extends DialogFragment {

    // ダイアログが生成された時に呼ばれるメソッド
    public Dialog onCreateDialog(Bundle savedInstanceState){

        // 今日の日付のカレンダーインスタンスを取得
        final Calendar calendar = Calendar.getInstance();

        // ダイアログ生成  DatePickerDialogのBuilderクラスを指定してインスタンス化
        DatePickerDialog dateBuilder = new DatePickerDialog(
                getActivity(),
                new DatePickerDialog.OnDateSetListener(){
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        // 選択された年・月・日を整形
                        String dateStr = String.format("%d年%02d月%02d日", year, month+1, dayOfMonth);

                        // MainActivityのインスタンスを取得
                        MainActivity mainActivity = (MainActivity) getActivity();
                        mainActivity.setTitle(dateStr);

                        MainActivity.getInstance().readDataTodayPFC(dateStr);
                        MainActivity.getInstance().readTrainingData(dateStr);
                    }
                },
                calendar.get(Calendar.YEAR), // 初期選択年
                calendar.get(Calendar.MONTH), // 初期選択月
                calendar.get(Calendar.DAY_OF_MONTH) // 初期選択日
        );

        // dateBulderを返す
        return dateBuilder;
    }


}
