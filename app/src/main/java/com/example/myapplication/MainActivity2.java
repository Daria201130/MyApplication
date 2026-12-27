package com.example.myapplication;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class MainActivity2 extends AppCompatActivity {

    private static final String STATE_IS_ACTIVE = "state_is_active";

    private boolean isActive = false;
    private Button btnStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main2);

        View rootLayout = findViewById(R.id.main);
        int basePadding = (int) (24 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    systemBars.left + basePadding,
                    systemBars.top + basePadding,
                    systemBars.right + basePadding,
                    systemBars.bottom + basePadding
            );
            return insets;
        });

        TextView tvPreviewTitle = findViewById(R.id.tvPreviewTitle);
        LinearLayout cardPreview = findViewById(R.id.cardPreview);
        ImageView imgPreviewProfile = findViewById(R.id.imgPreviewProfile);
        TextView tvPreviewName = findViewById(R.id.tvPreviewName);
        View dividerPreview = findViewById(R.id.dividerPreview);
        TextView tvPreviewDobLabel = findViewById(R.id.tvPreviewDobLabel);
        TextView tvPreviewDob = findViewById(R.id.tvPreviewDob);
        btnStatus = findViewById(R.id.btnStatus);
        Button btnBack = findViewById(R.id.btnBack);

        // Clip ImageView into a circle using its oval background (works on API 21+)
        imgPreviewProfile.setClipToOutline(true);

        if (savedInstanceState != null) {
            isActive = savedInstanceState.getBoolean(STATE_IS_ACTIVE, false);
        }
        updateStatusButton();

        // Toggle between Active (green) and Inactive (red) on each click
        btnStatus.setOnClickListener(v -> {
            isActive = !isActive;
            updateStatusButton();
        });

        // Read data passed from MainActivity
        Intent intent = getIntent();
        int imageResId = intent.getIntExtra(MainActivity.EXTRA_IMAGE_RES_ID, R.drawable.image1);
        String fullName = intent.getStringExtra(MainActivity.EXTRA_FULL_NAME);
        String dob = intent.getStringExtra(MainActivity.EXTRA_DOB);
        String rawBgColor = intent.getStringExtra(MainActivity.EXTRA_BG_COLOR);
        String bgColorKey = rawBgColor != null ? rawBgColor : MainActivity.COLOR_PINK;
        boolean isDarkMode = intent.getBooleanExtra(MainActivity.EXTRA_DARK_MODE, false);

        // Display image, name, and date of birth
        imgPreviewProfile.setImageResource(imageResId);
        tvPreviewName.setText(TextUtils.isEmpty(fullName)
                ? getString(R.string.preview_no_name)
                : fullName);
        tvPreviewDob.setText(TextUtils.isEmpty(dob)
                ? getString(R.string.preview_no_dob)
                : dob);

        // Apply selected color or Dark Mode design
        int screenBgColor;
        int cardBgRes;
        int accentColor;
        int primaryTextColor;
        int secondaryTextColor;

        if (MainActivity.COLOR_BLUE.equals(bgColorKey)) {
            accentColor = ContextCompat.getColor(this, R.color.accent_blue);
        } else if (MainActivity.COLOR_PURPLE.equals(bgColorKey)) {
            accentColor = ContextCompat.getColor(this, R.color.accent_purple);
        } else {
            accentColor = ContextCompat.getColor(this, R.color.accent_pink);
        }

        if (isDarkMode) {
            screenBgColor = ContextCompat.getColor(this, R.color.bg_dark);
            cardBgRes = R.drawable.bg_card_dark;
            primaryTextColor = ContextCompat.getColor(this, R.color.text_primary_dark);
            secondaryTextColor = ContextCompat.getColor(this, R.color.text_secondary_dark);
        } else {
            if (MainActivity.COLOR_BLUE.equals(bgColorKey)) {
                screenBgColor = ContextCompat.getColor(this, R.color.bg_blue);
                cardBgRes = R.drawable.bg_card_blue;
            } else if (MainActivity.COLOR_PURPLE.equals(bgColorKey)) {
                screenBgColor = ContextCompat.getColor(this, R.color.bg_purple);
                cardBgRes = R.drawable.bg_card_purple;
            } else {
                screenBgColor = ContextCompat.getColor(this, R.color.bg_pink);
                cardBgRes = R.drawable.bg_card_pink;
            }
            primaryTextColor = ContextCompat.getColor(this, R.color.text_primary_light);
            secondaryTextColor = ContextCompat.getColor(this, R.color.text_secondary_light);
        }

        rootLayout.setBackgroundColor(screenBgColor);
        cardPreview.setBackgroundResource(cardBgRes);
        dividerPreview.setBackgroundColor(accentColor);
        tvPreviewTitle.setTextColor(primaryTextColor);
        tvPreviewName.setTextColor(primaryTextColor);
        tvPreviewDobLabel.setTextColor(secondaryTextColor);
        tvPreviewDob.setTextColor(primaryTextColor);

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(!isDarkMode);
        controller.setAppearanceLightNavigationBars(!isDarkMode);

        btnBack.setOnClickListener(v -> finish());
    }

    private void updateStatusButton() {
        if (isActive) {
            btnStatus.setText(R.string.status_active);
            btnStatus.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_active_green))
            );
        } else {
            btnStatus.setText(R.string.status_inactive);
            btnStatus.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_inactive_red))
            );
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_IS_ACTIVE, isActive);
    }
}
