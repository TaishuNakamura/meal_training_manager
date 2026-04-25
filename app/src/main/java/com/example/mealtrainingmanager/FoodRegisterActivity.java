package com.example.mealtrainingmanager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class FoodRegisterActivity extends AppCompatActivity {

    private EditText editName;
    private EditText editCal;
    private EditText editProtein;
    private EditText editCarbohydrate;
    private EditText editFat;


    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_register);


        editName = findViewById(R.id.edit_food_name);
        editCal = findViewById(R.id.edit_food_cal);
        editProtein = findViewById(R.id.edit_food_protein);
        editCarbohydrate = findViewById(R.id.edit_food_carbohydrate);
        editFat = findViewById(R.id.edit_food_fat);

        //食材登録画面への遷移
        Button buttonFoodRegister =findViewById(R.id.button_food_register);
        buttonFoodRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (editName.length() != 0 && editCal.length() != 0 && editProtein.length() != 0 &&
                        editCarbohydrate.length() != 0 && editFat.length() != 0) {

                    Intent intentFoodRegister = new Intent();

                    String foodName = editName.getText().toString();
                    String foodCal = editCal.getText().toString();
                    String foodProtein = editProtein.getText().toString();
                    String foodCarbohydrate = editCarbohydrate.getText().toString();
                    String foodFat = editFat.getText().toString();

                    intentFoodRegister.putExtra("foodName", foodName);
                    intentFoodRegister.putExtra("foodCal", foodCal);
                    intentFoodRegister.putExtra("foodProtein", foodProtein);
                    intentFoodRegister.putExtra("foodCarbohydrate", foodCarbohydrate);
                    intentFoodRegister.putExtra("foodFat", foodFat);

                    setResult(RESULT_OK, intentFoodRegister);
                    finish();

                } else {

                    Toast.makeText(FoodRegisterActivity.this, "値を入力してください", Toast.LENGTH_SHORT).show();

                }
            }
        });
    }
}
