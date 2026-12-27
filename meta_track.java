package com.example.bvrouteease;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

public class meta_track extends AppCompatActivity {

    private ImageView searchBtn;
    private Spinner spCurrent, spDestination;
    private TextView pick, picktime, desti, desti_time;

    private String currentLocation;
    private String routeGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.meta_track);

        currentLocation = getIntent().getStringExtra("current_location");
        routeGroup = getIntent().getStringExtra("route_group");

        initViews();
        loadStops();

        searchBtn.setOnClickListener(v -> fetchData());

        ImageButton back = findViewById(R.id.imageButton);
        back.setOnClickListener(v -> finish());
    }

    private void initViews() {
        searchBtn = findViewById(R.id.btnSearch);
        spCurrent = findViewById(R.id.spCurrent);
        spDestination = findViewById(R.id.spDestination);
        pick = findViewById(R.id.pick);
        picktime = findViewById(R.id.picktime);
        desti = findViewById(R.id.desti);
        desti_time = findViewById(R.id.desti_time);
    }

    // Load dropdown based on route
    private void loadStops() {
        ArrayList<String> stops = new ArrayList<>();

        if ("group1".equals(routeGroup)) {
            stops.add("sthanam");
            stops.add("alaya");
            stops.add("vidhi mandir");
            stops.add("surya mandir");
        } else {
            stops.add("main gate");
            stops.add("new market");
            stops.add("surya mandir");
            stops.add("sharda mandir");
            stops.add("old market");
        }

        // empty default option
        stops.add(0, "Select Location");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                stops
        );

        spCurrent.setAdapter(adapter);
        spDestination.setAdapter(adapter);
    }

    private void fetchData() {
        Log.d("CLICK", "Search button clicked");

        String pickup = spCurrent.getSelectedItem().toString();
        String destination = spDestination.getSelectedItem().toString();

        if (pickup.equals("Select Location") || destination.equals("Select Location")) {
            Toast.makeText(this, "Select both locations", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pickup.equals(destination)) {
            Toast.makeText(this, "Pickup and destination cannot be same", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {

                String urlString = "http://192.168.56.135:5000/route?pickup="
                        + URLEncoder.encode(pickup, "UTF-8")
                        + "&destination=" + URLEncoder.encode(destination, "UTF-8")
                        + "&current=" + URLEncoder.encode(currentLocation, "UTF-8");
                Log.d("URL", urlString);
                String response = getResponse(urlString);


                runOnUiThread(() -> updateUI(response));

            } catch (Exception e) {
                Log.e("API_ERROR", "Error", e);
            }
        }).start();
    }

    //CHANGED: now returns String (NOT JSONArray)
    private String getResponse(String urlString) {
        StringBuilder response = new StringBuilder();

        try {
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int responseCode = conn.getResponseCode();
            Log.d("HTTP_CODE", String.valueOf(responseCode));

            BufferedReader reader;

            if (responseCode == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream())
                );
            } else {
                reader = new BufferedReader(
                        new InputStreamReader(conn.getErrorStream())
                );
            }

            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();

        } catch (Exception e) {
            e.printStackTrace();
            Log.e("NETWORK_ERROR", "Error", e);
        }

        return response.toString();
    }
    // CHANGED: now handles JSON OBJECT
    private void updateUI(String response) {
        try {
            if (response == null || response.isEmpty()) {
                pick.setText("No response from server");
                return;
            }

            JSONObject obj = new JSONObject(response);

            if (obj.has("error")) {
                Toast.makeText(this, obj.getString("error"), Toast.LENGTH_SHORT).show();
                return;
            }

            String pickupName = obj.getString("pickup");
            String destName = obj.getString("destination");
            int pickupTime = obj.getInt("pickup_eta");
            int destTime = obj.getInt("destination_eta");

            pick.setText("Pickup: " + pickupName);
            picktime.setText("ETA: " + pickupTime + " mins");

            desti.setText("Destination: " + destName);
            desti_time.setText("ETA: " + destTime + " mins");
        } catch (Exception e) {
            Log.e("JSON_ERROR", "Error", e);
        }
    }
}