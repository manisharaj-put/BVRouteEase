package com.example.bvrouteease;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class driver_int_detail extends AppCompatActivity {

    Button button;
    EditText showDetail;

    @SuppressLint("MissingInflatedId")

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_int_detail);

        showDetail = findViewById(R.id.show_detail);
        button = findViewById(R.id.button);

        button.setOnClickListener(v -> {
            startActivity(new Intent(driver_int_detail.this, driver_dashboard.class));
        });

        // ✅ GET booking ID
        int requestId = getIntent().getIntExtra("request_id", -1);

        if (requestId != -1) {
            fetchDetails(requestId);
        } else {
            showDetail.setText("Invalid booking ID");
        }
    }

    // ================= FETCH DETAILS =================
    private void fetchDetails(int bookingId) {

        new Thread(() -> {
            try {
                URL url = new URL("http://192.168.56.135:5000/booking/details/" + bookingId);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream())
                );

                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                reader.close();

                JSONObject obj = new JSONObject(result.toString());

                String pickup = obj.getString("pickup");
                String drop = obj.getString("drop");
                int amount = obj.getInt("amount");
                String payment = obj.getString("payment_mode");
                String phone = obj.getString("phone");

                runOnUiThread(() -> {

                    String details =
                            "🚖 Ride Confirmed\n\n" +
                                    "Pickup: " + pickup + "\n" +
                                    "Drop: " + drop + "\n" +
                                    "Fare: ₹" + amount + "\n" +
                                    "Payment Mode: " + payment + "\n" +
                                    "Customer Phone: " + phone;

                    showDetail.setText(details);
                });

            } catch (Exception e) {
                e.printStackTrace();

                runOnUiThread(() ->
                        showDetail.setText("Error loading details")
                );
            }
        }).start();
    }
}