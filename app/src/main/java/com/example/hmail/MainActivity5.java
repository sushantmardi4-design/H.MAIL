package com.example.hmail;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity5 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main5);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        CardView btnCheckMail = findViewById(R.id.btnCheckMail);
        CardView btnScanSender = findViewById(R.id.btnScanSender);
        CardView btnDetectPhishing = findViewById(R.id.btnDetectPhishing);
        CardView btnSecurityTips = findViewById(R.id.btnSecurityTips);
        CardView btnScanHistory = findViewById(R.id.btnScanHistory);
        CardView btnAboutProject = findViewById(R.id.btnAboutProject);

        if (btnCheckMail != null) {
            btnCheckMail.setOnClickListener(v -> startActivity(new Intent(MainActivity5.this, CheckMailActivity.class)));
        }

        if (btnScanSender != null) {
            btnScanSender.setOnClickListener(v -> startActivity(new Intent(MainActivity5.this, ScanSenderActivity.class)));
        }

        if (btnDetectPhishing != null) {
            btnDetectPhishing.setOnClickListener(v -> startActivity(new Intent(MainActivity5.this, DetectPhishingActivity.class)));
        }

        if (btnSecurityTips != null) {
            btnSecurityTips.setOnClickListener(v -> startActivity(new Intent(MainActivity5.this, SecurityTipsActivity.class)));
        }

        if (btnScanHistory != null) {
            btnScanHistory.setOnClickListener(v -> startActivity(new Intent(MainActivity5.this, ScanHistoryActivity.class)));
        }

        if (btnAboutProject != null) {
            btnAboutProject.setOnClickListener(v -> startActivity(new Intent(MainActivity5.this, AboutProjectActivity.class)));
        }
    }
}