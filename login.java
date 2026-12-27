package com.example.bvrouteease;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONObject;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class login extends AppCompatActivity {

    EditText phone;
    TextInputEditText password;
    Button login;
    TextView show,forgetpass,signup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login); // ✔ your XML file name

        phone = findViewById(R.id.phone);
        password = findViewById(R.id.textInputEditText);
        login = findViewById(R.id.login);
        show = findViewById(R.id.show);
        signup=findViewById(R.id.Signup);
        forgetpass=findViewById(R.id.forgetpass);
        signup.setOnClickListener(v -> {
            startActivity(new Intent(login.this, MainActivity.class));
        });
        forgetpass.setOnClickListener(v -> {
            startActivity(new Intent(login.this, otp.class));
        });
        login.setOnClickListener(v -> {
            if (validateInputs()) {
                fetch_login();
            }
        });
    }
    private void fetch_login() {

        new Thread(() -> {
            try {
                URL url = new URL("http://192.168.56.135:5000/login");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoOutput(true);
                JSONObject json = new JSONObject();
                json.put("phone", phone.getText().toString().trim());
                json.put("password", password.getText().toString().trim());


                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();

                Scanner sc = (responseCode >= 200 && responseCode < 300)
                        ? new Scanner(conn.getInputStream())
                        : new Scanner(conn.getErrorStream());


                StringBuilder response = new StringBuilder();
                while (sc.hasNext()) {
                    response.append(sc.nextLine());
                }

                String jsonString = response.toString().trim();
                System.out.println("RAW RESPONSE: " + jsonString);

// ✅ IMPORTANT FIX
                if (jsonString.isEmpty()) {
                    throw new Exception("Empty response from server");
                }

                JSONObject res = new JSONObject(jsonString);



                String status = res.getString("status");
                String role = res.optString("role");
                String msg = res.optString("message");

                runOnUiThread(() -> {
                    if (status.equals("success")) {

                        try {
                            // ✅ GET user_id from response
                            SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();

                            if (role.equals("resident")) {
                                String userId = res.getString("user_id");
                                editor.putInt("user_id", Integer.parseInt(userId));
                            }
                            else if (role.equals("driver")) {
                                String driverId = res.getString("driver_id");   // ✅ correct key
                                editor.putString("driver_id", driverId);        // ✅ store as string
                            }

                            editor.putString("role", role);
                            editor.apply();


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (role.equals("resident")) {
                            startActivity(new Intent(login.this, studentdashboard.class));
                        } else if (role.equals("driver")) {
                            startActivity(new Intent(login.this, driver_dashboard.class));
                        } else {
                            show.setText("Unknown role");
                            show.setVisibility(View.VISIBLE);
                        }
                    } else {
                        show.setText(msg);
                        show.setVisibility(View.VISIBLE);
                    }
                });
                sc.close();
            } catch (Exception e) {
                android.util.Log.e("API_ERROR", e.toString());
                runOnUiThread(() -> {
                    show.setText(e.toString());
                    show.setVisibility(View.VISIBLE);
                });
            }
        }).start();
    }
    private boolean validateInputs() {
        boolean isValid=true;

        String phone_no = phone.getText().toString().trim();
        String pass = password.getText().toString().trim();

        phone.setError(null);
        password.setError(null);

        if (phone_no.isEmpty() && pass.isEmpty()) {
            isValid=false;
            show.setText("Enter phone number and password");
        }

        else if (phone_no.isEmpty()) {
            isValid=false;
            show.setText("Enter phone number");
        }
        else if(phone_no.length()!=10) {
            isValid=false;
            show.setText("Enter Valid Phone Number");
        }

        else if (pass.isEmpty()) {
            isValid=false;
            show.setText("Enter password");
        }


        if (!isValid) {
            show.setVisibility(View.VISIBLE);
        } else {
            show.setVisibility(View.GONE);
        }
        return isValid;
    }
}