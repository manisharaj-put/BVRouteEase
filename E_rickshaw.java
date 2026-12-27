package com.example.bvrouteease;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class E_rickshaw extends AppCompatActivity {

    Spinner cb1, cb2;
    Button confirmBtn, okBtn, cancelBtn;
    ImageButton searchBtn;
    RadioButton cashRadio, qrRadio;
    TextView fareText, paymentText;
    EditText nameEdit;

    String selectedPayment = "";
    int calculatedFare = 0;

    String BASE_URL = "http://192.168.56.135:5000/"; // Emulator IP

    String[] locations = {
            "old market", "new market", "upvan", "sthanam",
            "vidhi mandir","surya mandir","alaya","sharda mandir"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_erickshaw);
        ImageButton back = findViewById(R.id.back);

        back.setOnClickListener(v -> {
            Intent intent = new Intent(E_rickshaw.this, studentdashboard.class);
            startActivity(intent);
            finish(); // optional (removes current page from stack)
        });
        cb1 = findViewById(R.id.cb1);
        cb2 = findViewById(R.id.cb2);
        searchBtn = findViewById(R.id.imgb2);

        confirmBtn = findViewById(R.id.button4);
        okBtn = findViewById(R.id.button3);
        cancelBtn = findViewById(R.id.button2);

        cashRadio = findViewById(R.id.rd3);
        qrRadio = findViewById(R.id.rd4);

        fareText = findViewById(R.id.textView1);
        paymentText = findViewById(R.id.textView2);
        nameEdit = findViewById(R.id.edittxt1);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                locations
        );

        cb1.setAdapter(adapter);
        cb2.setAdapter(adapter);

        resetUI();

        // 🔍 SEARCH BUTTON → CALL API ONLY
        searchBtn.setOnClickListener(v -> {
            Log.d("Search", "Search button clicked");

            String pickup = cb1.getSelectedItem().toString();
            String drop = cb2.getSelectedItem().toString();

            if (pickup.equals(drop)) {
                Toast.makeText(this, "Pickup and Drop cannot be same", Toast.LENGTH_SHORT).show();
                return;
            }

            checkRouteAPI(pickup, drop);
        });

        // ✅ OK BUTTON → SHOW PAYMENT OPTIONS
        okBtn.setOnClickListener(v -> {
            paymentText.setVisibility(View.VISIBLE);
            cashRadio.setVisibility(View.VISIBLE);
            qrRadio.setVisibility(View.VISIBLE);
            confirmBtn.setVisibility(View.VISIBLE);
        });

        // ❌ CANCEL BUTTON → RESET UI
        cancelBtn.setOnClickListener(v -> resetUI());

        // 💳 PAYMENT SELECTION
        cashRadio.setOnClickListener(v -> {
            selectedPayment = "Cash";
            qrRadio.setChecked(false);
        });

        qrRadio.setOnClickListener(v -> {
            selectedPayment = "QR";
            cashRadio.setChecked(false);
        });

        // 🚀 CONFIRM RIDE
        confirmBtn.setOnClickListener(v -> {

            String pickup = cb1.getSelectedItem().toString();
            String drop = cb2.getSelectedItem().toString();
            String name = nameEdit.getText().toString();

            if (selectedPayment.isEmpty()) {
                Toast.makeText(this, "Select Payment Mode", Toast.LENGTH_SHORT).show();
                return;
            }

            if (name.isEmpty()) {
                Toast.makeText(this, "Enter Name", Toast.LENGTH_SHORT).show();
                return;
            }

            requestRideAPI(pickup, drop, calculatedFare, selectedPayment);
        });
    }

    // =====================================================
    // 🔹 CHECK ROUTE API
    // =====================================================
    private void checkRouteAPI(String pickup, String drop) {

        new Thread(() -> {
            try {
                URL url = new URL(BASE_URL + "check_route");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("pickup", pickup);
                json.put("drop", drop);

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.flush();

                InputStream is;

                if (conn.getResponseCode() >= 200 && conn.getResponseCode() < 300) {
                    is = conn.getInputStream();
                } else {
                    is = conn.getErrorStream();
                }


                BufferedReader reader = new BufferedReader(new InputStreamReader(is));

                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                JSONObject response = new JSONObject(result.toString());

                runOnUiThread(() -> {
                    try {

                        if (response.getString("status").equals("success")) {

                            double distance = response.getDouble("distance");
                            calculatedFare = response.getInt("amount");

                            nameEdit.setText("Distance: " + distance + " km \n\nFare: ₹" + calculatedFare);
                            nameEdit.setVisibility(View.VISIBLE);
                            fareText.setVisibility(View.VISIBLE);
                            okBtn.setVisibility(View.VISIBLE);
                            cancelBtn.setVisibility(View.VISIBLE);
                            nameEdit.setVisibility(View.VISIBLE);

                        } else {
                            Toast.makeText(this, "Route not available", Toast.LENGTH_SHORT).show();
                            resetUI();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    // =====================================================
    // 🔹 REQUEST RIDE API
    // =====================================================
    private void requestRideAPI(String pickup, String drop, int fare, String payment) {

        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        int rId = prefs.getInt("user_id", -1);  // ✅ changed
        Log.d("RID_DEBUG", "user_id = " + rId);

        if (rId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                URL url = new URL(BASE_URL + "booking/request");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("user_id", rId);
                json.put("pickup", pickup);
                json.put("drop", drop);
                json.put("amount", fare);
                json.put("payment_mode", payment);

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();

                InputStream is;
                if (responseCode >= 200 && responseCode < 300) {
                    is = conn.getInputStream();
                } else {
                    is = conn.getErrorStream();
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                // ✅ PARSE RESPONSE
                JSONObject obj = new JSONObject(response.toString());

                // ✅ DECLARE requestId HERE
                int requestId = obj.getInt("request_id");

                runOnUiThread(() -> {
                    Toast.makeText(E_rickshaw.this,
                            "Ride Requested Successfully!",
                            Toast.LENGTH_SHORT).show();

                    checkBookingStatus(requestId);

                    resetUI();
                });

            } catch (Exception e) {
                e.printStackTrace();

                runOnUiThread(() ->
                        Toast.makeText(E_rickshaw.this,
                                "Error sending request",
                                Toast.LENGTH_SHORT).show());

            }
        }).start();
    }
    private void checkBookingStatus(int requestId) {

        new Thread(() -> {
            while (true) {
                try {
                    URL url = new URL(BASE_URL + "booking/details/" + requestId);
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

                    JSONObject obj = new JSONObject(result.toString());

                    String status = obj.getString("status");

                    if (status.equals("accepted")) {

                        String pickup = obj.getString("pickup");
                        String drop = obj.getString("drop");
                        int amount = obj.getInt("amount");
                        String payment = obj.getString("payment_mode");
                        String driverId = obj.getString("driver_id");

                        runOnUiThread(() -> {

                            Intent intent = new Intent(E_rickshaw.this, Resident_int_detail.class);
                            intent.putExtra("request_id", requestId);
                            intent.putExtra("pickup", pickup);
                            intent.putExtra("drop", drop);
                            intent.putExtra("amount", amount);
                            intent.putExtra("payment", payment);
                            intent.putExtra("driver_id", driverId);

                            startActivity(intent);
                        });

                        break; // stop loop
                    }

                    Thread.sleep(2000); // check every 2 sec

                } catch (Exception e) {
                    e.printStackTrace();
                    break;
                }
            }
        }).start();
    }
    // =====================================================
    // 🔹 RESET UI
    // =====================================================
    private void resetUI() {

        fareText.setVisibility(View.INVISIBLE);
        paymentText.setVisibility(View.INVISIBLE);
        okBtn.setVisibility(View.INVISIBLE);
        cancelBtn.setVisibility(View.INVISIBLE);
        cashRadio.setVisibility(View.INVISIBLE);
        qrRadio.setVisibility(View.INVISIBLE);
        confirmBtn.setVisibility(View.INVISIBLE);
        nameEdit.setVisibility(View.INVISIBLE);

        cashRadio.setChecked(false);
        qrRadio.setChecked(false);
        selectedPayment = "";
    }
}