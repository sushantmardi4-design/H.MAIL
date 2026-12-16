package com.example.hmail;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private boolean isNavigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        VideoView videoView = findViewById(R.id.videoView);
        int rawResId = getResources().getIdentifier("vd", "raw", getPackageName());

        if (rawResId != 0 && videoView != null) {
            Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + rawResId);
            videoView.setVideoURI(videoUri);
            videoView.setOnCompletionListener(mp -> navigateToNext());
            videoView.setOnErrorListener((mp, what, extra) -> {
                navigateToNext();
                return true;
            });
            videoView.start();
        } else {
            new Handler(Looper.getMainLooper()).postDelayed(this::navigateToNext, 3000);
        }
    }

    private void navigateToNext() {
        if (!isNavigated) {
            isNavigated = true;
            Intent i = new Intent(MainActivity.this, MainActivity2.class);
            startActivity(i);
            finish();
        }
    }
}