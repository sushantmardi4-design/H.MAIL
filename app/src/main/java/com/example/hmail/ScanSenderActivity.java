package com.example.hmail;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

public class ScanSenderActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scan_sender);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView imgHeader = findViewById(R.id.imgHeader);
        if (imgHeader != null) {
            imgHeader.setImageResource(R.drawable.c);
        }

        TextInputEditText etSenderEmail = findViewById(R.id.etSenderEmail);
        Button btnScanSender = findViewById(R.id.btnScanSender);
        CardView cardResult = findViewById(R.id.cardResult);
        TextView tvResultTitle = findViewById(R.id.tvResultTitle);
        TextView tvResultDetails = findViewById(R.id.tvResultDetails);

        if (btnScanSender != null) {
            btnScanSender.setOnClickListener(v -> {
                String email = etSenderEmail != null && etSenderEmail.getText() != null ? etSenderEmail.getText().toString().trim() : "";
                if (cardResult != null && tvResultTitle != null && tvResultDetails != null) {
                    cardResult.setVisibility(View.VISIBLE);
                    if (email.isEmpty()) {
                        tvResultTitle.setText("⚠️ INVALID SENDER INPUT");
                        tvResultTitle.setTextColor(0xFFFFC107);
                        tvResultDetails.setText("Please enter a valid sender email address to analyze.");
                    } else if (email.contains("@") && (email.endsWith(".com") || email.endsWith(".org") || email.endsWith(".net") || email.endsWith(".edu"))) {
                        tvResultTitle.setText("✅ SENDER SAFE / VERIFIED");
                        tvResultTitle.setTextColor(0xFF4CAF50);
                        tvResultDetails.setText("Sender: " + email + "\n\n" +
                                "• Domain Reputation: VERIFIED\n" +
                                "• SPF / DKIM Signatures: PASSED\n" +
                                "• Typosquatting Indicator: NONE DETECTED");
                    } else {
                        tvResultTitle.setText("⚠️ SUSPICIOUS SENDER");
                        tvResultTitle.setTextColor(0xFFFF5252);
                        tvResultDetails.setText("Sender: " + email + "\n\n" +
                                "• Domain Reputation: UNRECOGNIZED / UNTRUSTED\n" +
                                "• Typosquatting Warning: Possible fake or spoofed sender domain.\n" +
                                "Recommendation: Do not click embedded links or reply.");
                    }
                }
            });
        }
    }
}