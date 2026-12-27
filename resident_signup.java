package com.example.bvrouteease;
import android.content.Intent;
import android.os.Bundle;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;
import android.widget.TextView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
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

public class resident_signup extends AppCompatActivity {

    TextInputEditText firstName, middleName, lastName, phone, password, cpass;
    AutoCompleteTextView resident;
    TextView errorText;
    TextInputLayout confirmpass, errorpass,errorphone;
    Button btnSignUp;
    RadioGroup genderGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.resident_signup);
        ImageButton back = findViewById(R.id.imageButton);

        back.setOnClickListener(v -> {
            Intent intent = new Intent(resident_signup.this, login.class);
            startActivity(intent);
            finish(); // optional (removes current page from stack)
        });
        firstName = findViewById(R.id.firstNameEditText);
        middleName = findViewById(R.id.middleNameEditText);
        lastName = findViewById(R.id.lastNameEditText);
        phone = findViewById(R.id.phoneEditText);
        password = findViewById(R.id.passwordEditText);
        confirmpass=findViewById(R.id.cpasswordLayout);
        errorphone=findViewById(R.id.phoneLayout);
        errorpass=findViewById(R.id.passwordLayout);
        cpass=findViewById(R.id.cpasswordEditText);
        errorText = findViewById(R.id.errorText);
        resident = findViewById(R.id.residentDropdown);
        genderGroup = findViewById(R.id.radioGroupGender);


        btnSignUp = findViewById(R.id.btnSignUp);

        btnSignUp.setOnClickListener(v -> {
            if (validateInputs()) {
                sendData();
            }
        });



        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.resident_types,
                android.R.layout.simple_dropdown_item_1line
        );

        resident.setAdapter(adapter);
    }
    private String getSelectedGender() {
        int selectedId = genderGroup.getCheckedRadioButtonId();

        if (selectedId == -1) {
            return ""; // nothing selected
        }

        RadioButton selected = findViewById(selectedId);
        return selected.getText().toString();
    }
    private void sendData() {

        new Thread(() -> {
            try {
                URL url = new URL("http://192.168.56.135:5000/add_resident");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");

                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("First_name", getText(firstName));
                json.put("Middle_name", getText(middleName));
                json.put("Last_name", getText(lastName));
                json.put("Resident_Type", resident.getText().toString());
                json.put("Contact", getText(phone));
                json.put("Pass", getText(password));
                json.put("Gender", getSelectedGender());

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();

                runOnUiThread(() -> {
                    if (responseCode == 201) {
                        Toast.makeText(this, "Signup Successful", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(resident_signup.this, studentdashboard.class));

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

    private boolean validateInputs() {

        boolean isValid = true;

        String fName = getText(firstName).trim();
        String lName = getText(lastName).trim();String ph = getText(phone).trim();
        String pass = getText(password).trim();
        String confirmpassword = getText(cpass).trim();
        String residentType = resident.getText().toString();
        String gender = getSelectedGender();

        // Clear previous errors
        firstName.setError(null);
        lastName.setError(null);
        phone.setError(null);
        confirmpass.setError(null);
        errorpass.setError(null);
        cpass.setError(null);

        // First Name
        if (fName.isEmpty() || lName.isEmpty() || residentType.isEmpty() ||
                ph.isEmpty() || pass.isEmpty() || confirmpassword.isEmpty())  {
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
                            && !ph.matches(".*(\\d)\\1{6,}.*");  // too many repeats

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
        } else {
            errorText.setVisibility(View.GONE);
        }

        return isValid;
    }
    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString() : "";
    }
}