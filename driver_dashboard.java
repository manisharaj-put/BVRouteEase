package com.example.bvrouteease;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import java.util.ArrayList;

public class driver_dashboard extends AppCompatActivity {

    RecyclerView recyclerView;
    RideAdapter adapter;
    ArrayList<RideItems> rideList;

    String BASE_URL = "http://192.168.56.135:5000/booking/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_dashboard);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        rideList = new ArrayList<>();

        adapter = new RideAdapter(rideList, new RideAdapter.OnRideActionListener() {
            @Override
            public void onAcceptClick(int position) {
                acceptRide(rideList.get(position).getRequestId(), position);
            }

            @Override
            public void onRejectClick(int position) {
                rejectRide(rideList.get(position).getRequestId(), position);
            }
        });

        recyclerView.setAdapter(adapter);

        new Thread(() -> {
            while (true) {
                fetchRequests();
                try {
                    Thread.sleep(10000); // 10 sec refresh
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    // ================= FETCH REQUESTS =================
    private void fetchRequests() {
        new Thread(() -> {
            try {
                URL url = new URL(BASE_URL + "get_requests");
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

                JSONArray jsonArray = new JSONArray(result.toString());

                rideList.clear();

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);

                    int requestId = obj.getInt("request_id");
                    String pickup = obj.getString("pickup");
                    String drop = obj.getString("drop");

                    rideList.add(new RideItems(requestId, pickup, drop));
                }

                runOnUiThread(() -> {
                    adapter.notifyDataSetChanged();
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    // ================= ACCEPT RIDE =================
    private void acceptRide(int bookingId, int position) {

        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        String driverId = prefs.getString("driver_id", null);

        if (driverId == null) {
            runOnUiThread(() ->
                    Toast.makeText(this, "Driver not logged in", Toast.LENGTH_SHORT).show()
            );
            return;
        }

        new Thread(() -> {
            try {
                URL url = new URL(BASE_URL + "accept"); // ✅ YOUR API
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                // ✅ MATCH WITH FLASK
                JSONObject json = new JSONObject();
                json.put("driver_id", driverId);     // ✅ dynamic
                json.put("request_id", bookingId);   // ✅ correct key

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
                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                reader.close();

                runOnUiThread(() -> {

                    if (responseCode >= 200 && responseCode < 300) {

                        RideItems ride = rideList.get(position);

                        // REMOVE FROM LIST
                        rideList.remove(position);
                        adapter.notifyItemRemoved(position);

                        // 🔥 OPEN NEXT SCREEN
                        Intent intent = new Intent(driver_dashboard.this, driver_int_detail.class);
                        intent.putExtra("pickup", ride.getPickup());
                        intent.putExtra("drop", ride.getDrop());
                        intent.putExtra("request_id", ride.getRequestId());
                        intent.putExtra("driver_id", driverId);

                        startActivity(intent);
                    }

                    Toast.makeText(this, result.toString(), Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {
                e.printStackTrace();

                runOnUiThread(() ->
                        Toast.makeText(this, "Error accepting ride", Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }
    // ================= REJECT RIDE =================
    private void rejectRide(int requestId, int position) {
        new Thread(() -> {
            try {
                URL url = new URL(BASE_URL + "reject");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("request_id", requestId);

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.flush();

                conn.getInputStream();

                runOnUiThread(() -> {
                    rideList.remove(position);
                    adapter.notifyItemRemoved(position);
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}