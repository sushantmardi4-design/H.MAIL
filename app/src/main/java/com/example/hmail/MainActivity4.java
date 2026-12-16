package com.example.hmail;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

public class MainActivity4 extends AppCompatActivity {

    private TextInputEditText etUsername;
    private TextInputEditText etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main4);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);

        Button btnlogin = findViewById(R.id.btnlogin);
        Button btnCreateUser = findViewById(R.id.btnCreateUser);

        if (btnlogin != null) {
            btnlogin.setOnClickListener(v -> performLogin());
        }

        if (btnCreateUser != null) {
            btnCreateUser.setOnClickListener(v -> showCreateUserDialog());
        }
    }

    private void performLogin() {
        String username = etUsername != null && etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword != null && etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter both Username and Password.", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Welcome " + username + "!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(MainActivity4.this, MainActivity5.class);
        startActivity(intent);
        finish();
    }

    private void showCreateUserDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Create New User ID");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        final EditText inputUser = new EditText(this);
        inputUser.setHint("Desired Username");
        layout.addView(inputUser);

        final EditText inputEmail = new EditText(this);
        inputEmail.setHint("Email Address");
        inputEmail.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        layout.addView(inputEmail);

        final EditText inputPass = new EditText(this);
        inputPass.setHint("Create Password");
        inputPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(inputPass);

        builder.setView(layout);

        builder.setPositiveButton("Create & Login", (dialog, which) -> {
            String newUsername = inputUser.getText().toString().trim();
            String email = inputEmail.getText().toString().trim();
            String newPassword = inputPass.getText().toString().trim();

            if (newUsername.isEmpty() || email.isEmpty() || newPassword.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields to create a User ID.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "User ID created! Welcome " + newUsername + "!", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(MainActivity4.this, MainActivity5.class);
                startActivity(intent);
                finish();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }
}