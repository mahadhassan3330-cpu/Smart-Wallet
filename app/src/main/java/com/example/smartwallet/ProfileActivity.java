package com.example.smartwallet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ProfileActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvName, tvEmail;
    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        toolbar = findViewById(R.id.toolbarProfile);
        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        btnLogout = findViewById(R.id.btnProfileLogout);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.dash_user_profile);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        String userEmail = getIntent().getStringExtra("user_email");
        if (userEmail != null && !userEmail.isEmpty()) {
            tvEmail.setText(userEmail);
            String name = userEmail.split("@")[0];
            tvName.setText(name.substring(0, 1).toUpperCase() + name.substring(1));
        }

        btnLogout.setOnClickListener(v -> performLogout());
    }

    private void performLogout() {
        Toast.makeText(this, getString(R.string.msg_logged_out), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
