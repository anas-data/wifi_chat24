package com.example.chatwifi;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    EditText usernameInput;
    Button loginBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        usernameInput = findViewById(R.id.usernameInput);
        loginBtn = findViewById(R.id.loginBtn);

        SharedPreferences prefs = getSharedPreferences("ChatApp", MODE_PRIVATE);
        if (prefs.getString("username", null) != null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }

        loginBtn.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            if (username.isEmpty()) {
                Toast.makeText(this, "الرجاء إدخال اسم المستخدم", Toast.LENGTH_SHORT).show();
            } else {
                prefs.edit().putString("username", username).apply();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        });
    }
}
