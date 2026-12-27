package com.example.bvrouteease;

import android.content.Intent;
import android.os.Bundle;
import android.text.*;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class otp extends AppCompatActivity {

    EditText phone, otp;
    TextView resend, errorText;
    Button send, confirm;

    String SEND_URL = "http://192.168.56.135:5000/send-otp";
    String VERIFY_URL = "http://192.168.56.135:5000/verify-otp";
    String send_phone = "http://192.168.56.135:5000/update_password";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.otp);
        ImageButton back = findViewById(R.id.imageButton);

        back.setOnClickListener(v -> {
            Intent intent = new Intent(otp.this, login.class);
            startActivity(intent);
            finish(); // optional (removes current page from stack)
        });

        phone = findViewById(R.id.phone);
        otp = findViewById(R.id.otp);
        send = findViewById(R.id.send);
        confirm = findViewById(R.id.confirm1);
        resend = findViewById(R.id.resendotp);
        errorText = findViewById(R.id.show);

        send.setEnabled(true);
        resend.setEnabled(false);

        send.setOnClickListener(v -> sendOtp());

        resend.setOnClickListener(v -> {
            otp.setText("");
            sendOtp();
        });

        confirm.setOnClickListener(v -> verifyOtp());

        //phone change reset
        phone.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void afterTextChanged(Editable s) {}

            public void onTextChanged(CharSequence s, int start, int before, int count) {
                send.setEnabled(true);
                resend.setEnabled(false);
                otp.setText("");
            }
        });
    }

    private void sendOtp() {
        String phoneNumber = phone.getText().toString().trim();

        if (!phoneNumber.matches("\\d{10}")) {
            showError("Enter valid 10-digit phone");
            return;
        }

        new Thread(() -> {
            try {
                URL url = new URL(SEND_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("phone", phoneNumber);

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.close();

                int code = conn.getResponseCode();

                Scanner sc = (code >= 200 && code < 300)
                        ? new Scanner(conn.getInputStream())
                        : new Scanner(conn.getErrorStream());

                String res = sc.useDelimiter("\\A").next();
                sc.close();

                JSONObject obj = new JSONObject(res);

                runOnUiThread(() -> {
                    if (code == 200) {

                        String otpValue = obj.optString("otp");
                        otp.setText(otpValue);

                        send.setEnabled(false);
                        resend.setEnabled(true);

                        hideError();

                    } else {
                        showError(obj.optString("error"));
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> showError("Server error"));
            }
        }).start();
    }

    private void verifyOtp() {
        String phoneNumber = phone.getText().toString().trim();
        String enteredOtp = otp.getText().toString().trim();

        if (!phoneNumber.matches("\\d{10}")) {
            showError("Invalid phone");
            return;
        }

        if (!enteredOtp.matches("\\d{6}")) {
            showError("Enter 6-digit OTP");
            return;
        }

        new Thread(() -> {
            try {
                URL url = new URL(VERIFY_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("phone", phoneNumber);
                json.put("otp", enteredOtp);

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.close();

                int code = conn.getResponseCode();

                Scanner sc = (code >= 200 && code < 300)
                        ? new Scanner(conn.getInputStream())
                        : new Scanner(conn.getErrorStream());

                String res = sc.useDelimiter("\\A").next();
                sc.close();

                JSONObject obj = new JSONObject(res);

                runOnUiThread(() -> {
                    if (code == 200) {

                        Intent intent = new Intent(otp.this, password.class);
                        intent.putExtra("phone", phoneNumber);
                        startActivity(intent);

                    } else {
                        showError(obj.optString("error"));
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> showError("Server error"));
            }
        }).start();
    }

    private void showError(String msg) {
        errorText.setText(msg);
        errorText.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        errorText.setVisibility(View.GONE);
    }
}