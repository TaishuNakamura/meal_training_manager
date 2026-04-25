package com.example.mealtrainingmanager;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private EditText editheight;
    private EditText editweight;
    private EditText editfat_percent;
    private String purposeText;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        setTitle("現在の身体情報の登録");

        final Intent intentProfileRegister = new Intent();

        editheight = findViewById(R.id.height_register);
        editweight = findViewById(R.id.weight_register);
        editfat_percent = findViewById(R.id.fat_percent_register);

        RadioGroup weightPurpose = findViewById(R.id.weight_purpose);
        weightPurpose.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId != -1){
                    //選択されているラジオボタンの取得
                    RadioButton radioButton = findViewById(checkedId);

                    //ラジオボタンのテキストを取得
                    purposeText = radioButton.getText().toString();
                    Log.v("checked", purposeText);
                }
            }
        });

        //初期画面への遷移
        Button buttonProfileRegister = findViewById(R.id.button_register_profile);
        buttonProfileRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String height_now = editheight.getText().toString();
                String weight_now = editweight.getText().toString();
                String fat_percent_now = editfat_percent.getText().toString();


                intentProfileRegister.putExtra("height", height_now);
                intentProfileRegister.putExtra("weight", weight_now);
                intentProfileRegister.putExtra("fat_percent", fat_percent_now);
                intentProfileRegister.putExtra("purpose", purposeText);

                if (height_now.length() != 0 && weight_now.length() != 0 && fat_percent_now.length() != 0 && purposeText != null){

                    setResult(RESULT_OK, intentProfileRegister);
                    finish();

                }
                else if(purposeText == null){
                    Toast.makeText(ProfileActivity.this, "チェックされてません",Toast.LENGTH_SHORT).show();
                }
                else{
                    Toast.makeText(ProfileActivity.this, "値を入力してください",Toast.LENGTH_SHORT).show();
                }

            }
        });
    }
}
