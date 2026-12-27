package com.example.bvrouteease;
import android.content.Intent;
import android.os.Bundle;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;
import android.widget.TextView;
import android.widget.AdapterView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import org.json.JSONObject;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import android.widget.ArrayAdapter;
import android.view.View;
public class driver_register extends AppCompatActivity {

    TextInputEditText firstName, middleName, lastName, smartId, phone, password, cpass;
    AutoCompleteTextView village, city;
    TextView errorText;
    TextInputLayout confirmpass, errorpass,errorphone;
    Button btnSignUp;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.driver_register);
        ImageButton back = findViewById(R.id.imageButton);

        back.setOnClickListener(v -> {
            Intent intent = new Intent(driver_register.this, login.class);
            startActivity(intent);
            finish(); // optional (removes current page from stack)
        });
        firstName = findViewById(R.id.firstNameEditText);
        middleName = findViewById(R.id.middleNameEditText);
        lastName = findViewById(R.id.lastNameEditText);
        smartId = findViewById(R.id.smartidEditText);
        phone = findViewById(R.id.phoneEditText);
        password = findViewById(R.id.passwordEditText);
        confirmpass=findViewById(R.id.cpasswordLayout);
        errorphone=findViewById(R.id.phoneLayout);
        errorpass=findViewById(R.id.passwordLayout);
        cpass=findViewById(R.id.cpasswordEditText);
        errorText = findViewById(R.id.show);
        village = findViewById(R.id.villageDropdown);
        city = findViewById(R.id.cityDropdown);

        btnSignUp = findViewById(R.id.btnSignUp);


        btnSignUp.setOnClickListener(v -> {
            if (validateInputs()) {
                sendData();
            }
        });

        ArrayAdapter<CharSequence> cityAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.cities,
                android.R.layout.simple_dropdown_item_1line


        );

        city.setAdapter(cityAdapter);
        city.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, android.view.View view, int position, long id) {

                String selectedCity = city.getText().toString();

                int arrayId = 0;

                if (selectedCity.equals("Jaipur")) {
                    arrayId = R.array.jaipur_villages;

                } else if (selectedCity.equals("Jodhpur")) {
                    arrayId = R.array.jodhpur_villages;

                } else if (selectedCity.equals("Udaipur")) {
                    arrayId = R.array.udaipur_villages;

                } else if (selectedCity.equals("Kota")) {
                    arrayId = R.array.kota_villages;

                } else if (selectedCity.equals("Ajmer")) {
                    arrayId = R.array.ajmer_villages;

                } else if (selectedCity.equals("Bikaner")) {
                    arrayId = R.array.bikaner_villages;

                } else if (selectedCity.equals("Alwar")) {
                    arrayId = R.array.alwar_villages;

                } else if (selectedCity.equals("Bharatpur")) {
                    arrayId = R.array.bharatpur_villages;

                } else if (selectedCity.equals("Sikar")) {
                    arrayId = R.array.sikar_villages;

                } else if (selectedCity.equals("Pali")) {
                    arrayId = R.array.pali_villages;

                } else if (selectedCity.equals("Ganganagar")) {
                    arrayId = R.array.ganganagar_villages;

                } else if (selectedCity.equals("Hanumangarh")) {
                    arrayId = R.array.hanumangarh_villages;

                } else if (selectedCity.equals("Churu")) {
                    arrayId = R.array.churu_villages;

                } else if (selectedCity.equals("Jhunjhunu")) {
                    arrayId = R.array.jhunjhunu_villages;

                } else if (selectedCity.equals("Barmer")) {
                    arrayId = R.array.barmer_villages;

                } else if (selectedCity.equals("Jaisalmer")) {
                    arrayId = R.array.jaisalmer_villages;

                } else if (selectedCity.equals("Nagaur")) {
                    arrayId = R.array.nagaur_villages;

                } else if (selectedCity.equals("Tonk")) {
                    arrayId = R.array.tonk_villages;

                } else if (selectedCity.equals("Bhilwara")) {
                    arrayId = R.array.bhilwara_villages;

                } else if (selectedCity.equals("Rajsamand")) {
                    arrayId = R.array.rajsamand_villages;

                } else if (selectedCity.equals("Dausa")) {
                    arrayId = R.array.dausa_villages;

                } else if (selectedCity.equals("Karauli")) {
                    arrayId = R.array.karauli_villages;
                }

                if (arrayId != 0) {

                    ArrayAdapter<CharSequence> villageAdapter = ArrayAdapter.createFromResource(
                            driver_register.this,
                            arrayId,
                            android.R.layout.simple_dropdown_item_1line
                    );

                    village.setAdapter(villageAdapter);
                    village.setText("");
                    village.setEnabled(true);
                }
            }
        });
    }

    private void sendData() {

        new Thread(() -> {
            try {
                URL url = new URL("http://192.168.56.135:5000/add_driver");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");

                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("Smart_Id", getText(smartId));
                json.put("First_name", getText(firstName));
                json.put("Middle_name", getText(middleName));
                json.put("Last_name", getText(lastName));
                json.put("Village_Town", village.getText().toString());
                json.put("City", city.getText().toString());
                json.put("Contact", getText(phone));
                json.put("Pass", getText(password));

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();

                runOnUiThread(() -> {
                    if (responseCode == 201) {
                        Toast.makeText(this, "Signup Successful", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(driver_register.this, driver_dashboard.class));

                    }
                    else if (responseCode == 409) {
                        Toast.makeText(this, "Phone number already registered!", Toast.LENGTH_LONG).show();
                    }
                    else {
                        Toast.makeText(this, "Signup failed", Toast.LENGTH_LONG).show();
                    }
                });

                conn.disconnect();


            } catch (Exception e) {
                android.util.Log.e("API_ERROR", e.getMessage());
                runOnUiThread(() ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }
    private boolean isSequential(String num) {
        boolean increasing = true, decreasing = true;

        for (int i = 0; i < num.length() - 1; i++) {
            if (num.charAt(i) + 1 != num.charAt(i + 1)) {
                increasing = false;
            }
            if (num.charAt(i) - 1 != num.charAt(i + 1)) {
                decreasing = false;
            }
        }
        return increasing || decreasing;
    }
    private boolean validateInputs() {

        boolean isValid = true;

        String fName = getText(firstName).trim();
        String lName = getText(lastName).trim();
        String id = getText(smartId).trim();
        String ph = getText(phone).trim().replaceAll("\\s+", "");
        String pass = getText(password).trim();
        String confirmpassword = getText(cpass).trim();
        String selectedCity = city.getText().toString().trim();
        String selectedVillage = village.getText().toString().trim();

        // Clear previous errors
        firstName.setError(null);
        lastName.setError(null);
        smartId.setError(null);

        phone.setError(null);
        confirmpass.setError(null);
        errorpass.setError(null);
        city.setError(null);
        village.setError(null);
        cpass.setError(null);

        // First Name
        if (fName.isEmpty() || lName.isEmpty() || id.isEmpty() || selectedCity.isEmpty() || selectedVillage.isEmpty() ||
                ph.isEmpty() || pass.isEmpty()) {
            errorText.setText("Please fill all required fields.");
            isValid = false;
        }
        // PHONE VALIDATION (combined - single error message)
        if (!ph.isEmpty()) {

            boolean isPhoneValid =
                    ph.matches("\\d+")                  // only digits
                            && ph.length() == 10                // exactly 10 digits
                            && ph.matches("^[6-9].*")           // starts with 6-9
                            && !ph.matches("(\\d)\\1{9}")       // all digits same
                            && !ph.equals("1234567890")         // common fake
                            && !ph.equals("9876543210")         // common fake
                            && !ph.matches(".*(\\d)\\1{6,}.*")  // too many repeats
                            && !isSequential(ph);               // sequential check

            if (!isPhoneValid) {
                errorphone.setError("Number is not valid");
                isValid = false;
            }
        }

        if (!pass.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")) {
            errorpass.setError("Password must be at-least 8 chars, include 1 uppercase, 1 lowercase, 1 digit & special symbol");
            isValid = false;
        }
        if(!pass.equals(confirmpassword))
        {
            confirmpass.setError("Password does not match");
            isValid = false;
        }

        // FINAL MESSAGE
        if (!isValid) {
            errorText.setVisibility(View.VISIBLE);
        }
        else {
            errorText.setVisibility(View.GONE);
        }

        return isValid;
    }
    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString() : "";
    }
}