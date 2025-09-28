package com.codehunter.bluecarbon;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class OnboardingFragment {

    private static abstract class BasePage extends Fragment {
        protected int layoutResId;

        public BasePage(int layoutResId) {
            this.layoutResId = layoutResId;
        }

        @Nullable
        @Override
        public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            return inflater.inflate(layoutResId, container, false);
        }
    }

    // Page 1: Welcome & Grow
    public static class Page1 extends BasePage {
        public Page1() {
            super(R.layout.fragment_onboarding);
        }

        @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            ((ImageView) view.findViewById(R.id.ivIllustration)).setImageResource(R.drawable.ic_person);
            ((TextView) view.findViewById(R.id.tvTitle)).setText("Welcome to Carbon Harvest!");
            ((TextView) view.findViewById(R.id.tvDescription)).setText("Your journey to a greener planet starts here. Let's grow together!");
        }
    }

    // Page 2: Plant & Upload
    public static class Page2 extends BasePage {
        public Page2() {
            super(R.layout.fragment_onboarding);
        }

        @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            ((ImageView) view.findViewById(R.id.ivIllustration)).setImageResource(R.drawable.ic_person);
            ((TextView) view.findViewById(R.id.tvTitle)).setText("Plant & Upload");
            ((TextView) view.findViewById(R.id.tvDescription)).setText("Document your plantations, contribute to global data, and share your progress with the community.");
        }
    }

    // Page 3: Earn Carbon Credits
    public static class Page3 extends BasePage {
        public Page3() {
            super(R.layout.fragment_onboarding);
        }

        @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            ((ImageView) view.findViewById(R.id.ivIllustration)).setImageResource(R.drawable.ic_person);
            ((TextView) view.findViewById(R.id.tvTitle)).setText("Earn Carbon Credits");
            ((TextView) view.findViewById(R.id.tvDescription)).setText("Each verified plantation earns you digital carbon tokens. Grow trees, fight climate change, and earn rewards.");
        }
    }
}