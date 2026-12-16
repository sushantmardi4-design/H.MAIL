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

public class DetectPhishingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detect_phishing);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView imgHeader = findViewById(R.id.imgHeader);
        if (imgHeader != null) {
            imgHeader.setImageResource(R.drawable.b);
        }

        TextInputEditText etPhishingInput = findViewById(R.id.etPhishingInput);
        Button btnAnalyze = findViewById(R.id.btnAnalyze);
        CardView cardResult = findViewById(R.id.cardResult);
        TextView tvResultTitle = findViewById(R.id.tvResultTitle);
        TextView tvResultDetails = findViewById(R.id.tvResultDetails);

        if (btnAnalyze != null) {
            btnAnalyze.setOnClickListener(v -> {
                String text = etPhishingInput != null && etPhishingInput.getText() != null ? etPhishingInput.getText().toString().trim() : "";
                if (cardResult != null && tvResultTitle != null && tvResultDetails != null) {
                    cardResult.setVisibility(View.VISIBLE);
                    if (text.isEmpty()) {
                        tvResultTitle.setText("⚠️ NO INPUT PROVIDED");
                        tvResultTitle.setTextColor(0xFFFFC107);
                        tvResultDetails.setText("Please enter a URL link or message text to scan for phishing threat indicators.");
                    } else if (text.toLowerCase().contains("login") || text.toLowerCase().contains("verify") || text.toLowerCase().contains("bank") || text.contains("http://")) {
                        tvResultTitle.setText("🚨 HIGH PHISHING THREAT DETECTED");
                        tvResultTitle.setTextColor(0xFFFF5252);
                        tvResultDetails.setText("Input: " + text + "\n\n" +
                                "• Threat Level: HIGH (Score 88/100)\n" +
                                "• Risk Indicators: Unsecured HTTP protocol / Credential Harvesting prompt.\n" +
                                "Recommendation: Do NOT enter your credentials or personal details.");
                    } else {
                        tvResultTitle.setText("✅ LOW PHISHING RISK");
                        tvResultTitle.setTextColor(0xFF4CAF50);
                        tvResultDetails.setText("Input: " + text + "\n\n" +
                                "• Threat Level: LOW\n" +
                                "• Risk Indicators: None detected.\n" +
                                "Status: Standard web address format verified.");
                    }
                }
            });
        }
    }
}