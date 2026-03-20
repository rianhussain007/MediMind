package com.medimind.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.medimind.app.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Wait 2 seconds, then check login state and navigate
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

            if (currentUser != null) {
                // User already logged in — go straight to dashboard
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                // No logged-in user — show login screen
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish(); // Remove splash from back stack
        }, 2000);
    }
}
