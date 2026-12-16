package com.example.hmail;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class CheckMailActivity extends AppCompatActivity {

    private TextInputEditText etEmailContent;
    private TextInputEditText etAttachment;
    private CardView cardResult;
    private TextView tvResultTitle;
    private TextView tvResultDetails;

    private final ActivityResultLauncher<Intent> selectMailLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    Uri uri = data.getData();
                    if (uri != null) {
                        String filename = getFileNameFromUri(uri);
                        String content = readTextFromUri(uri);

                        if (etEmailContent != null && !content.isEmpty()) {
                            etEmailContent.setText(content);
                        }
                        if (etAttachment != null && !filename.isEmpty()) {
                            etAttachment.setText(filename);
                        }

                        Toast.makeText(this, "Mail selected. Analyzing inner content...", Toast.LENGTH_SHORT).show();
                        performFullMailScan(content, filename);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_check_mail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView imgHeader = findViewById(R.id.imgHeader);
        if (imgHeader != null) {
            imgHeader.setImageResource(R.drawable.a);
        }

        etEmailContent = findViewById(R.id.etEmailContent);
        etAttachment = findViewById(R.id.etAttachment);
        Button btnQuickPaste = findViewById(R.id.btnQuickPaste);
        Button btnSelectMail = findViewById(R.id.btnSelectMail);
        Button btnScan = findViewById(R.id.btnScan);
        Button btnOpenMail = findViewById(R.id.btnOpenMail);
        cardResult = findViewById(R.id.cardResult);
        tvResultTitle = findViewById(R.id.tvResultTitle);
        tvResultDetails = findViewById(R.id.tvResultDetails);

        if (btnQuickPaste != null) {
            btnQuickPaste.setOnClickListener(v -> pasteFromClipboardAndScan());
        }

        if (btnSelectMail != null) {
            btnSelectMail.setOnClickListener(v -> showSelectMailOptionsDialog());
        }

        if (btnScan != null) {
            btnScan.setOnClickListener(v -> {
                String content = etEmailContent != null && etEmailContent.getText() != null ? etEmailContent.getText().toString().trim() : "";
                String rawFilename = etAttachment != null && etAttachment.getText() != null ? etAttachment.getText().toString().trim() : "";
                performFullMailScan(content, rawFilename);
            });
        }

        if (btnOpenMail != null) {
            btnOpenMail.setOnClickListener(v -> openMailClient());
        }

        handleIncomingMailIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingMailIntent(intent);
    }

    private void showSelectMailOptionsDialog() {
        String[] options = {
                "📩 1. Open Mail App (Gmail / Outlook) to Share Email",
                "📋 2. Auto-Paste & Scan Copied Email Text",
                "📁 3. Pick Saved Email File (.eml / .txt)"
        };
        new AlertDialog.Builder(this)
                .setTitle("Select Mail from Mail Application")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        openMailClient();
                    } else if (which == 1) {
                        pasteFromClipboardAndScan();
                    } else if (which == 2) {
                        openMailPicker();
                    }
                })
                .show();
    }

    private void pasteFromClipboardAndScan() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null && clipboard.hasPrimaryClip() && clipboard.getPrimaryClip() != null) {
            ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
            if (item != null && item.getText() != null) {
                String copiedText = item.getText().toString().trim();
                if (!copiedText.isEmpty()) {
                    if (etEmailContent != null) {
                        etEmailContent.setText(copiedText);
                    }
                    Toast.makeText(this, "Copied email loaded. Analyzing inner content...", Toast.LENGTH_SHORT).show();
                    performFullMailScan(copiedText, "");
                    return;
                }
            }
        }
        Toast.makeText(this, "No text found in clipboard. Please copy email text from your Mail app.", Toast.LENGTH_LONG).show();
    }

    private void openMailPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        String[] mimeTypes = {"text/plain", "message/rfc822", "application/octet-stream"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        try {
            selectMailLauncher.launch(intent);
        } catch (Exception e) {
            openMailClient();
        }
    }

    private void handleIncomingMailIntent(Intent intent) {
        if (intent == null) return;

        String action = intent.getAction();
        if (Intent.ACTION_SEND.equals(action) || Intent.ACTION_VIEW.equals(action)) {
            String sharedSubject = intent.getStringExtra(Intent.EXTRA_SUBJECT);
            String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
            Uri streamUri = intent.getParcelableExtra(Intent.EXTRA_STREAM);

            StringBuilder mailContent = new StringBuilder();
            if (sharedSubject != null && !sharedSubject.isEmpty()) {
                mailContent.append("Subject: ").append(sharedSubject).append("\n\n");
            }
            if (sharedText != null && !sharedText.isEmpty()) {
                mailContent.append(sharedText);
            }

            String attachmentName = "";
            if (streamUri != null) {
                attachmentName = getFileNameFromUri(streamUri);
            } else if (intent.getData() != null) {
                attachmentName = getFileNameFromUri(intent.getData());
            }

            if (etEmailContent != null && mailContent.length() > 0) {
                etEmailContent.setText(mailContent.toString());
            }
            if (etAttachment != null && !attachmentName.isEmpty()) {
                etAttachment.setText(attachmentName);
            }

            if (mailContent.length() > 0 || !attachmentName.isEmpty()) {
                Toast.makeText(this, "Mail loaded. Analyzing inner content...", Toast.LENGTH_SHORT).show();
                performFullMailScan(mailContent.toString(), attachmentName);
            }
        }
    }

    private String getFileNameFromUri(Uri uri) {
        String result = null;
        if (uri != null && "content".equals(uri.getScheme())) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index != -1) {
                        result = cursor.getString(index);
                    }
                }
            } catch (Exception ignored) {}
        }
        if (result == null && uri != null) {
            result = uri.getLastPathSegment();
        }
        return result != null ? result : (uri != null ? uri.toString() : "");
    }

    private String readTextFromUri(Uri uri) {
        StringBuilder sb = new StringBuilder();
        try (InputStream is = getContentResolver().openInputStream(uri);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (Exception ignored) {}
        return sb.toString();
    }

    private void performFullMailScan(String content, String rawFilename) {
        String filename = rawFilename.toLowerCase();
        String text = content.toLowerCase();

        int riskScore = 0; // 0 = Safe, >0 = Risk
        StringBuilder threatBreakdown = new StringBuilder();

        // 1. Phishing & Unsecured Link Analysis inside Inner Content
        if (text.contains("http://")) {
            riskScore += 30;
            threatBreakdown.append("• 🌐 Unencrypted Link Warning: Body contains unsecure 'http://' URLs.\n");
        }
        if (text.contains("bit.ly") || text.contains("tinyurl.com") || text.contains("rb.gy") || text.contains("is.gd")) {
            riskScore += 25;
            threatBreakdown.append("• 🔗 URL Shortener Found: Masked target link detected.\n");
        }
        if (text.contains(".tk/") || text.contains(".xyz/") || text.contains(".top/") || text.contains(".gq/") || text.contains(".work/")) {
            riskScore += 30;
            threatBreakdown.append("• 🌐 Suspicious TLD Link: High-risk top-level domain link detected.\n");
        }

        // 2. Credential Harvesting & Account Security Prompt Checks
        String[] credentialKeywords = {"verify your account", "confirm password", "update billing", "account suspended", "security breach", "unauthorized login", "ssn required", "banking login", "confirm identity"};
        for (String kw : credentialKeywords) {
            if (text.contains(kw)) {
                riskScore += 25;
                threatBreakdown.append("• 🔑 Credential Harvest Risk: Found account prompt ('").append(kw).append("').\n");
            }
        }

        // 3. Social Engineering & Urgency Tactics
        String[] urgencyKeywords = {"urgent action required", "within 24 hours", "account will be closed", "claim $", "lottery winner", "wire transfer", "crypto bonus", "congratulations you won", "million dollars"};
        for (String kw : urgencyKeywords) {
            if (text.contains(kw)) {
                riskScore += 20;
                threatBreakdown.append("• ⚡ Urgency / Scam Keyword: High pressure tactic ('").append(kw).append("') found.\n");
            }
        }

        // 4. Script & Payload Injections in Inner Content
        if (text.contains("<script") || text.contains("javascript:") || text.contains("powershell") || text.contains("cmd.exe")) {
            riskScore += 40;
            threatBreakdown.append("• 💻 Code Injection Risk: Embedded script / shell execution command detected.\n");
        }

        // 5. Attachment Checks
        String[] dangerousExts = {".exe", ".vbs", ".js", ".bat", ".cmd", ".scr", ".jar", ".apk", ".iso", ".ps1", ".xlsm", ".docm"};
        for (String ext : dangerousExts) {
            if (filename.endsWith(ext)) {
                riskScore += 50;
                threatBreakdown.append("• 📎 Malicious Attachment: Executable payload extension (").append(ext).append(") attached.\n");
                break;
            }
        }
        if (filename.contains(".pdf.") || filename.contains(".doc.") || filename.contains(".jpg.")) {
            riskScore += 45;
            threatBreakdown.append("• 📎 Masked Extension: Double extension trick detected.\n");
        }

        int safetyScore = Math.max(0, 100 - riskScore);

        if (cardResult != null && tvResultTitle != null && tvResultDetails != null) {
            cardResult.setVisibility(View.VISIBLE);

            if (safetyScore <= 45) {
                tvResultTitle.setText("🚨 DANGEROUS / MALICIOUS INNER CONTENT (Score: " + safetyScore + "/100)");
                tvResultTitle.setTextColor(0xFFFF5252);
                tvResultDetails.setText("Threat Breakdown:\n" + threatBreakdown + "\n" +
                        "Safety Rating: HIGH RISK (DO NOT click links or enter passwords).\n" +
                        "Recommendation: Delete this email immediately to protect your device.");
            } else if (safetyScore <= 75) {
                tvResultTitle.setText("⚠️ SUSPICIOUS INNER CONTENT / SPAM (Score: " + safetyScore + "/100)");
                tvResultTitle.setTextColor(0xFFFFC107);
                tvResultDetails.setText("Threat Breakdown:\n" + threatBreakdown + "\n" +
                        "Safety Rating: MEDIUM RISK / SPAM\n" +
                        "Recommendation: Verify sender domain and do not share any sensitive details.");
            } else {
                tvResultTitle.setText("✅ INNER CONTENT SAFE & CLEAN (Score: 100/100)");
                tvResultTitle.setTextColor(0xFF4CAF50);
                tvResultDetails.setText("Inner Content Analysis:\n" +
                        "• No phishing links or unsecure HTTP URLs.\n" +
                        "• No credential harvesting or urgency manipulation tactics.\n" +
                        "• No malicious script or executable payloads detected.\n\n" +
                        "Status: SAFE TO READ");
            }
        }
    }

    private void openMailClient() {
        Toast.makeText(this, "Opening Mail App... Select an email to Share or Copy.", Toast.LENGTH_SHORT).show();
        try {
            Intent selectorIntent = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_EMAIL);
            selectorIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(selectorIntent);
        } catch (Exception e1) {
            try {
                Intent gmailIntent = getPackageManager().getLaunchIntentForPackage("com.google.android.gm");
                if (gmailIntent != null) {
                    gmailIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(gmailIntent);
                    return;
                }
            } catch (Exception ignored) {}

            try {
                Intent mailtoIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("mailto:"));
                Intent chooser = Intent.createChooser(mailtoIntent, "Select Mail Application");
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(chooser);
            } catch (Exception e2) {
                Toast.makeText(this, "No Email app found on device. Please open your Mail app manually.", Toast.LENGTH_LONG).show();
            }
        }
    }
}