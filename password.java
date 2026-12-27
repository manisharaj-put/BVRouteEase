package com.example.bvrouteease;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Objects;
import java.util.Scanner;

public class password extends AppCompatActivity {

    TextView txt1;
    Button btn1;
    TextInputLayout til1, til2;
    TextInputEditText text1, text2;

    String phone;
    String UPDATE_URL = "http://192.168.56.135:5000/update_password";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.password);
        ImageButton back = findViewById(R.id.imageButton);

        back.setOnClickListener(v -> {
            Intent intent = new Intent(password.this, otp.class);
            startActivity(intent);
            finish(); // optional (removes current page from stack)
        });
        txt1 = findViewById(R.id.account1);
        btn1 = findViewById(R.id.ok);
        til1 = findViewById(R.id.ac_password);
        til2 = findViewById(R.id.password);
        text1 = findViewById(R.id.newpassword);
        text2 = findViewById(R.id.confirmpwd);

        // ✅ Get phone from previous screen
        phone = getIntent().getStringExtra("phone");

        btn1.setOnClickListener(v -> {

            String password = Objects.requireNonNull(text1.getText()).toString().trim();
            String confirmPassword = Objects.requireNonNull(text2.getText()).toString().trim();

            // Reset errors
            til1.setError(null);
            til2.setError(null);

            // ✅ Validation
            if (password.isEmpty()) {
                til1.setError("Enter Password");
            }
            else if (!password.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,20}$")) {
                til1.setError("Must contain uppercase, lowercase, number & special char (8-20)");
            }
            else if (!password.equals(confirmPassword)) {
                til2.setError("Password does not match");
            }
            else {
                // ✅ Call API
                updatePasswordAPI(password);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.docdash), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // ✅ API FUNCTION
    private void updatePasswordAPI(String password) {

        new Thread(() -> {
            try {
                URL url = new URL(UPDATE_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("phone", phone);
                json.put("password", password);

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.close();

                int code = conn.getResponseCode();

                Scanner sc = (code >= 200 && code < 300)
                        ? new Scanner(conn.getInputStream())
                        : new Scanner(conn.getErrorStream());

                String res = sc.useDelimiter("\\A").next();
                sc.close();

                // ✅ DEBUG RESPONSE (VERY IMPORTANT)
                System.out.println("SERVER RESPONSE: " + res);

                runOnUiThread(() -> {
                    try {
                        JSONObject obj = new JSONObject(res);

                        if (code == 200) {
                            Toast.makeText(password.this,
                                    obj.optString("message"),
                                    Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(password.this,
                                    obj.optString("message"),
                                    Toast.LENGTH_LONG).show();
                        }

                    } catch (Exception e) {
                        // ❌ If response is NOT JSON
                        Toast.makeText(password.this,
                                "Invalid response from server",
                                Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();

                runOnUiThread(() ->
                        Toast.makeText(password.this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }
}