package com.example.roombookingapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class man_06_users extends BaseActivity {

    private EditText etUsername, etPassword, etFirstName, etLastName, etContact, etEmail;
    private RadioGroup rgUserType;
    private RequestQueue requestQueue;
    private final String STUDENT_ID = "10930969";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.man_06_users);

        requestQueue = Volley.newRequestQueue(this);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        rgUserType = findViewById(R.id.rgUserType);
        etContact = findViewById(R.id.etContact);
        etEmail = findViewById(R.id.etEmail);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        Button btnAccount = findViewById(R.id.btnAccount);
        if (btnAccount != null) {
            btnAccount.setOnClickListener(v -> {
                Intent logoutIntent = new Intent(this, auth_01_select.class);
                logoutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(logoutIntent);
                finish();
            });
        }

        Button btnReadAll = findViewById(R.id.btnReadAll);
        if (btnReadAll != null) {
            btnReadAll.setOnClickListener(v -> showUserList());
        }

        Button btnRead = findViewById(R.id.btnRead);
        Button btnCreate = findViewById(R.id.btnCreate);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);
        Button btnClear = findViewById(R.id.btnClear);

        btnRead.setOnClickListener(v -> lookupUser());
        btnCreate.setOnClickListener(v -> createUser());
        btnUpdate.setOnClickListener(v -> updateUser());
        btnDelete.setOnClickListener(v -> deleteUser());
        btnClear.setOnClickListener(v -> clearFields());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPadding = Math.max(systemBars.bottom, imeInsets.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomPadding);
            return insets;
        });
    }

    private void showUserList() {
        String url = "http://10.240.72.28/comp2000/coursework/read_all_users/" + STUDENT_ID;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray usersArray = response.getJSONArray("users");
                        String[] displayList = new String[usersArray.length()];

                        for (int i = 0; i < usersArray.length(); i++) {
                            JSONObject u = usersArray.getJSONObject(i);
                            String username = u.optString("username", "");
                            String role = u.optString("usertype", "Employee");
                            displayList[i] = username + " (" + role + ")";
                        }

                        new AlertDialog.Builder(this)
                                .setTitle("Select User")
                                .setItems(displayList, (dialog, which) -> {
                                    try {
                                        JSONObject selected = usersArray.getJSONObject(which);
                                        etUsername.setText(selected.optString("username", ""));
                                        etPassword.setText(selected.optString("password", ""));
                                        etFirstName.setText(selected.optString("firstname", ""));
                                        etLastName.setText(selected.optString("lastname", ""));
                                        etEmail.setText(selected.optString("email", ""));
                                        etContact.setText(selected.optString("contact", ""));

                                        String usertype = selected.optString("usertype", "Employee");
                                        if ("Manager".equalsIgnoreCase(usertype)) {
                                            ((RadioButton) findViewById(R.id.rbManager)).setChecked(true);
                                        } else {
                                            ((RadioButton) findViewById(R.id.rbEmployee)).setChecked(true);
                                        }
                                        Toast.makeText(this, "User loaded successfully", Toast.LENGTH_SHORT).show();
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                })
                                .setNegativeButton("Cancel", null)
                                .show();

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error loading users", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error fetching user list", Toast.LENGTH_SHORT).show()
        );
        requestQueue.add(request);
    }

    private void lookupUser() {
        String username = etUsername.getText().toString().trim();
        if (username.isEmpty()) {
            showUserList();
            return;
        }
        String url = "http://10.240.72.28/comp2000/coursework/read_user/" + STUDENT_ID + "/" + username;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try { //retrieve values from json object, display on ui inputs
                        JSONObject user = response.getJSONObject("user");
                        etPassword.setText(user.optString("password", ""));
                        etFirstName.setText(user.optString("firstname", ""));
                        etLastName.setText(user.optString("lastname", ""));
                        etEmail.setText(user.optString("email", ""));
                        etContact.setText(user.optString("contact", ""));
                        String usertype = user.optString("usertype", "Employee");

                        if ("Manager".equalsIgnoreCase(usertype)) {
                            ((RadioButton) findViewById(R.id.rbManager)).setChecked(true);
                        } else {
                            ((RadioButton) findViewById(R.id.rbEmployee)).setChecked(true);
                        }
                        Toast.makeText(this, "User loaded successfully", Toast.LENGTH_SHORT).show();
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error retrieving user data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "User not found or network error", Toast.LENGTH_SHORT).show()
        );
        requestQueue.add(request);
    }

    private void createUser() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String fname = etFirstName.getText().toString().trim();
        String lname = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String contact = etContact.getText().toString().trim();
        int selectedId = rgUserType.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(this, "Please select a user type", Toast.LENGTH_SHORT).show();
            return;
        }

        String usertype = (selectedId == R.id.rbManager) ? "Manager" : "Employee";

        if (username.isEmpty() || password.isEmpty() || fname.isEmpty() || lname.isEmpty() || email.isEmpty() || contact.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields to create a user", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "http://10.240.72.28/comp2000/coursework/create_user/" + STUDENT_ID;

        JSONObject jsonBody = new JSONObject();
        try { //create json to send to api
            jsonBody.put("username", username);
            jsonBody.put("password", password);
            jsonBody.put("firstname", fname);
            jsonBody.put("lastname", lname);
            jsonBody.put("email", email);
            jsonBody.put("contact", contact);
            jsonBody.put("usertype", usertype);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                response -> Toast.makeText(this, "User created successfully", Toast.LENGTH_SHORT).show(),
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Error creating user", Toast.LENGTH_SHORT).show();
                }
        );
        requestQueue.add(request);
    }

    private void updateUser() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String fname = etFirstName.getText().toString().trim();
        String lname = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String contact = etContact.getText().toString().trim();
        int selectedId = rgUserType.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(this, "Please select a user type", Toast.LENGTH_SHORT).show();
            return;
        }

        String usertype = (selectedId == R.id.rbManager) ? "Manager" : "Employee";

        if (username.isEmpty() || password.isEmpty() || fname.isEmpty() || lname.isEmpty() || email.isEmpty() || contact.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields to update a user", Toast.LENGTH_SHORT).show();
            return;
        }

        String loggedInUsername = getSharedPreferences("UserSession", MODE_PRIVATE).getString("username", "");
        if (username.equalsIgnoreCase(loggedInUsername) && "Employee".equalsIgnoreCase(usertype)) {
            Toast.makeText(this, "Managers cannot change their own role to Employee", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "http://10.240.72.28/comp2000/coursework/update_user/" + STUDENT_ID + "/" + username;

        JSONObject jsonBody = new JSONObject();
        try { //create json to send to api
            jsonBody.put("username", username);
            jsonBody.put("password", password);
            jsonBody.put("firstname", fname);
            jsonBody.put("lastname", lname);
            jsonBody.put("email", email);
            jsonBody.put("contact", contact);
            jsonBody.put("usertype", usertype);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, jsonBody,
                response -> Toast.makeText(this, "User updated successfully", Toast.LENGTH_SHORT).show(),
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Error updating user", Toast.LENGTH_SHORT).show();
                }
        );
        requestQueue.add(request);
    }

    private void deleteUser() {
        String username = etUsername.getText().toString().trim();


        if (username.isEmpty()) {
            Toast.makeText(this, "Enter a username to delete", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "http://10.240.72.28/comp2000/coursework/read_user/" + STUDENT_ID + "/" + username;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject user = response.getJSONObject("user");
                        String usertype = user.getString("usertype");

                        if ("Manager".equalsIgnoreCase(usertype)) {
                            Toast.makeText(this, "Managers cannot delete other managers", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String deleteUrl = "http://10.240.72.28/comp2000/coursework/delete_user/" + STUDENT_ID + "/" + username;
                        JsonObjectRequest deleteRequest = new JsonObjectRequest(Request.Method.DELETE, deleteUrl, null,
                                delResponse -> {
                                    Toast.makeText(this, "User deleted successfully", Toast.LENGTH_SHORT).show();
                                    clearFields();
                                },
                                delError -> Toast.makeText(this, "Error deleting user", Toast.LENGTH_SHORT).show()
                        );
                        requestQueue.add(deleteRequest);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing user data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error deleting user", Toast.LENGTH_SHORT).show()
        );
        requestQueue.add(request);
    }

    private void clearFields() {
        etUsername.setText("");
        etPassword.setText("");
        etFirstName.setText("");
        etLastName.setText("");
        etEmail.setText("");
        etContact.setText("");
        rgUserType.clearCheck();
        Toast.makeText(this, "Fields cleared", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.stop();
        }
    }
}
