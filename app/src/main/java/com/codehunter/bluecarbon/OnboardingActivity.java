package com.codehunter.bluecarbon;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.tbuonomo.viewpagerdotsindicator.DotsIndicator;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private Button nextButton, startButton;
    private TextView skipButton;

    private OnboardingPagerAdapter pagerAdapter;

    private static final String PREFS_NAME = "MyPrefs";
    private static final String PREF_ONBOARDING_COMPLETED = "onboarding_completed";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.viewPager);
        nextButton = findViewById(R.id.nextButton);
        startButton = findViewById(R.id.startButton);
        skipButton = findViewById(R.id.skipButton);
        DotsIndicator dotsIndicator = findViewById(R.id.dotsIndicator);

        pagerAdapter = new OnboardingPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        // Link the DotsIndicator to the ViewPager2
        dotsIndicator.attachTo(viewPager);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateButtonVisibility(position);
            }
        });

        nextButton.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            viewPager.setCurrentItem(currentItem + 1);
        });

        startButton.setOnClickListener(v -> finishOnboarding());

        // --- CORRECTED LOGIC ---
        skipButton.setOnClickListener(v -> {
            // Move to the last fragment when skip is clicked
            viewPager.setCurrentItem(pagerAdapter.getItemCount() - 1);
        });
        // --- END OF CORRECTED LOGIC ---
    }

    private void updateButtonVisibility(int position) {
        if (position == pagerAdapter.getItemCount() - 1) {
            nextButton.setVisibility(View.GONE);
            startButton.setVisibility(View.VISIBLE);
        } else {
            nextButton.setVisibility(View.VISIBLE);
            startButton.setVisibility(View.GONE);
        }
    }

    private void finishOnboarding() {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(PREF_ONBOARDING_COMPLETED, true);
        editor.apply();

        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}