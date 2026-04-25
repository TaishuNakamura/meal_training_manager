package com.example.mealtrainingmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TrainingRegisterActivity extends AppCompatActivity {

    private EditText editTrainingWeight;
    private EditText editTrainingRepetition;
    private EditText editTrainingSetCount;

    private String trainingSite;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_training_register);

        setTitle("トレーニングの登録");

        editTrainingWeight = findViewById(R.id.training_weight_register);
        editTrainingRepetition = findViewById(R.id.training_repetition_register);
        editTrainingSetCount = findViewById(R.id.training_set_count_register);

        Spinner spinner = findViewById(R.id.spinner);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Spinner spinner = (Spinner)parent;
                // 選択されているアイテムを取得
                trainingSite = spinner.getSelectedItem().toString();
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapter) {}
        });





        Button buttonTraining = findViewById(R.id.button_training_register);
        buttonTraining.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (editTrainingWeight.length() != 0 && editTrainingRepetition.length() != 0 && editTrainingSetCount.length() != 0){
                    Intent intentTrainingRegister = new Intent();

                    int trainingWeight = Integer.parseInt(editTrainingWeight.getText().toString());
                    int trainingRepetition = Integer.parseInt(editTrainingRepetition.getText().toString());
                    int trainingSetCount = Integer.parseInt(editTrainingSetCount.getText().toString());

                    int trainingVolume = trainingWeight * trainingRepetition * trainingSetCount;

                    intentTrainingRegister.putExtra("volume", trainingVolume);
                    intentTrainingRegister.putExtra("site", trainingSite);

                    setResult(RESULT_OK, intentTrainingRegister);
                    finish();

                }
                else {
                    Toast.makeText(TrainingRegisterActivity.this, "値を入力してください", Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

}
