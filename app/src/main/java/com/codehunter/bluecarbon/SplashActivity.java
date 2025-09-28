package com.codehunter.bluecarbon;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private ImageView logo;
    private TextView title;

    // Preference key to check if onboarding has been shown
    private static final String PREFS_NAME = "MyPrefs";
    private static final String PREF_ONBOARDING_COMPLETED = "onboarding_completed";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_motion);

        logo = findViewById(R.id.logo);
        title = findViewById(R.id.title);

        // Animate logo from top
        TranslateAnimation logoAnim = new TranslateAnimation(
                0, 0, -500, 0); // fromYDelta = -500 (above screen)
        logoAnim.setDuration(1000);
        logoAnim.setFillAfter(true);
        logo.startAnimation(logoAnim);

        // Animate title from bottom
        TranslateAnimation titleAnim = new TranslateAnimation(
                0, 0, 500, 0); // fromYDelta = 500 (below screen)
        titleAnim.setDuration(1000);
        titleAnim.setFillAfter(true);
        title.startAnimation(titleAnim);

        // Delay for 2.5 seconds before navigating
        new Handler().postDelayed(() -> {
            // Check if onboarding has been completed
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            boolean onboardingCompleted = prefs.getBoolean(PREF_ONBOARDING_COMPLETED, false);

            if (onboardingCompleted) {
                // Onboarding is complete, go directly to LoginActivity
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            } else {
                // First time user, go to OnboardingActivity
                startActivity(new Intent(SplashActivity.this, OnboardingActivity.class));
            }

            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2500);
    }
}