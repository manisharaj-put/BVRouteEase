package com.example.bvrouteease;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class studentdashboard extends AppCompatActivity {
    Button btn1;
    Button btn2;
    TextView txt1;
    TextView txt2;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.studentdashboard);
        txt1=findViewById(R.id.welcome);
        txt2=findViewById(R.id.bv);
        btn1=findViewById(R.id.book);
        btn2=findViewById(R.id.track);
        btn1.setOnClickListener(v -> {
            startActivity(new Intent(studentdashboard.this, E_rickshaw.class));//metainterface.class(change class name)
        });
        btn2.setOnClickListener(v -> {
            startActivity(new Intent(studentdashboard.this, Route.class));//erickshaw_interface.class(change class name)
        });
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.docdash), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}