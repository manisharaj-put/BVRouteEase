package com.example.bvrouteease;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Route extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_route);

        ImageButton BACK = findViewById(R.id.back);
        Button NEXT = findViewById(R.id.Route);
        RadioGroup radioGroup = findViewById(R.id.radioGroup);

        BACK.setOnClickListener(v -> finish());

        NEXT.setOnClickListener(v -> {

            int selectedId = radioGroup.getCheckedRadioButtonId();

            if (selectedId == -1) {
                Toast.makeText(this, "Please select a route", Toast.LENGTH_SHORT).show();
                return;
            }

            String currentLocation = "";
            String route = "";

            if (selectedId == R.id.radio1) {
                currentLocation = "sthanam";
                route = "group1";
            } else if (selectedId == R.id.radio2) {
                currentLocation = "alaya";
                route = "group1";
            } else if (selectedId == R.id.radio3) {
                currentLocation = "main gate";
                route = "group2";
            } else if (selectedId == R.id.radio4) {
                currentLocation = "old market";
                route = "group2";
            }

            Intent intent = new Intent(Route.this, meta_track.class);
            intent.putExtra("current_location", currentLocation);
            intent.putExtra("route_group", route);
            startActivity(intent);
        });
    }
}