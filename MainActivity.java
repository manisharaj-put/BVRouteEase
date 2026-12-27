package com.example.bvrouteease;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    RadioGroup signupGroup;
    Button nextBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ImageButton back = findViewById(R.id.imageButton);
        back.setOnClickListener(v -> finish());

        signupGroup = findViewById(R.id.radio1);
        nextBtn = findViewById(R.id.btn1);

        nextBtn.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                int selectedId =
                        signupGroup.getCheckedRadioButtonId();

                // Nothing selected
                if(selectedId == -1){
                    return;
                }


                // Driver Signup Selected
                if(selectedId == R.id.rd1){

                    Intent intent =
                            new Intent(MainActivity.this,driver_register.class);

                    startActivity(intent);
                }


                // Resident Signup Selected
                else if(selectedId == R.id.rd2){

                    Intent intent =
                            new Intent(MainActivity.this,resident_signup.class);

                    startActivity(intent);
                }

            }
        });

    }
}