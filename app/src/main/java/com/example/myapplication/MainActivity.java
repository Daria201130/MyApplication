package com.example.myapplication;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_IMAGE_RES_ID = "extra_image_res_id";
    public static final String EXTRA_FULL_NAME = "extra_full_name";
    public static final String EXTRA_DOB = "extra_dob";
    public static final String EXTRA_BG_COLOR = "extra_bg_color";
    public static final String EXTRA_DARK_MODE = "extra_dark_mode";

    public static final String COLOR_PINK = "pink";
    public static final String COLOR_BLUE = "blue";
    public static final String COLOR_PURPLE = "purple";

    private static final String STATE_IMAGE_INDEX = "state_image_index";
    private static final String STATE_BG_COLOR = "state_bg_color";
    private static final String STATE_DARK_MODE = "state_dark_mode";

    private final int[] profileImages = {
            R.drawable.image1,
            R.drawable.image2,
            R.drawable.image3,
            R.drawable.image4
    };

    private int currentImageIndex = 0;
    private String selectedColor = COLOR_PINK;
    private boolean isDarkMode = false;

    private View rootLayout;
    private TextView tvFullNameLabel;
    private TextView tvDobLabel;
    private TextView tvBgColorLabel;
    private TextView tvDarkModeLabel;
    private ImageView imgProfile;
    private ImageButton btnPrevImage;
    private ImageButton btnNextImage;
    private EditText etFullName;
    private EditText etDateOfBirth;
    private RadioButton rbPink;
    private RadioButton rbBlue;
    private RadioButton rbPurple;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        rootLayout = findViewById(R.id.main);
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

        if (savedInstanceState != null) {
            currentImageIndex = savedInstanceState.getInt(STATE_IMAGE_INDEX, 0);
            selectedColor = savedInstanceState.getString(STATE_BG_COLOR, COLOR_PINK);
            isDarkMode = savedInstanceState.getBoolean(STATE_DARK_MODE, false);
        }

        // Find all views
        tvFullNameLabel = findViewById(R.id.tvFullNameLabel);
        tvDobLabel = findViewById(R.id.tvDobLabel);
        tvBgColorLabel = findViewById(R.id.tvBgColorLabel);
        tvDarkModeLabel = findViewById(R.id.tvDarkModeLabel);
        imgProfile = findViewById(R.id.imgProfile);
        btnPrevImage = findViewById(R.id.btnPrevImage);
        btnNextImage = findViewById(R.id.btnNextImage);
        etFullName = findViewById(R.id.etFullName);
        etDateOfBirth = findViewById(R.id.etDateOfBirth);
        RadioGroup rgBackgroundColor = findViewById(R.id.rgBackgroundColor);
        rbPink = findViewById(R.id.rbPink);
        rbBlue = findViewById(R.id.rbBlue);
        rbPurple = findViewById(R.id.rbPurple);
        @SuppressWarnings("UseSwitchCompatOrMaterialCode")
        Switch switchDarkMode = findViewById(R.id.switchDarkMode);
        Button btnCreateCard = findViewById(R.id.btnCreateCard);

        // Configure Full Name input field
        etFullName.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        etFullName.setSingleLine(true);

        // Configure Date of Birth field for manual text entry (no automatic date picker)
        int horizontalPadding = (int) (16 * getResources().getDisplayMetrics().density);
        etDateOfBirth.setHint(R.string.hint_date_of_birth);
        etDateOfBirth.setInputType(InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_DATE);
        etDateOfBirth.setSingleLine(true);
        etDateOfBirth.setPadding(horizontalPadding, 0, horizontalPadding, 0);
        etDateOfBirth.setTextSize(16);

        // Clip ImageView into a circle using its oval background (works on API 21+)
        imgProfile.setClipToOutline(true);

        // Restore saved values
        imgProfile.setImageResource(profileImages[currentImageIndex]);
        if (COLOR_BLUE.equals(selectedColor)) {
            rgBackgroundColor.check(R.id.rbBlue);
        } else if (COLOR_PURPLE.equals(selectedColor)) {
            rgBackgroundColor.check(R.id.rbPurple);
        } else {
            selectedColor = COLOR_PINK;
            rgBackgroundColor.check(R.id.rbPink);
        }
        switchDarkMode.setChecked(isDarkMode);

        // Left arrow: go to previous image (wraps around to the last image)
        btnPrevImage.setOnClickListener(v -> {
            currentImageIndex--;
            if (currentImageIndex < 0) {
                currentImageIndex = profileImages.length - 1;
            }
            imgProfile.setImageResource(profileImages[currentImageIndex]);
        });

        // Right arrow: go to next image (wraps around to the first image)
        btnNextImage.setOnClickListener(v -> {
            currentImageIndex++;
            if (currentImageIndex >= profileImages.length) {
                currentImageIndex = 0;
            }
            imgProfile.setImageResource(profileImages[currentImageIndex]);
        });

        // RadioGroup: choose Pink, Blue, or Purple
        rgBackgroundColor.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbBlue) {
                selectedColor = COLOR_BLUE;
            } else if (checkedId == R.id.rbPurple) {
                selectedColor = COLOR_PURPLE;
            } else {
                selectedColor = COLOR_PINK;
            }
            applyTheme();
        });

        // Switch: toggle Dark Mode without changing the saved color choice
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isDarkMode = isChecked;
            applyTheme();
        });

        // Create Card button: navigate to second screen
        btnCreateCard.setOnClickListener(v -> openPreviewScreen());

        applyTheme();
    }

    private void applyTheme() {
        int bgColor;
        int textColor;
        int hintColor;
        int inputBgRes;
        int arrowBgRes;
        int arrowIconColor;

        if (isDarkMode) {
            bgColor = ContextCompat.getColor(this, R.color.bg_dark);
            textColor = ContextCompat.getColor(this, R.color.text_primary_dark);
            hintColor = ContextCompat.getColor(this, R.color.hint_dark);
            inputBgRes = R.drawable.bg_input_dark;
            arrowBgRes = R.drawable.bg_arrow_dark;
            arrowIconColor = Color.WHITE;
        } else {
            if (COLOR_BLUE.equals(selectedColor)) {
                bgColor = ContextCompat.getColor(this, R.color.bg_blue);
            } else if (COLOR_PURPLE.equals(selectedColor)) {
                bgColor = ContextCompat.getColor(this, R.color.bg_purple);
            } else {
                bgColor = ContextCompat.getColor(this, R.color.bg_pink);
            }
            textColor = ContextCompat.getColor(this, R.color.text_primary_light);
            hintColor = ContextCompat.getColor(this, R.color.hint_light);
            inputBgRes = R.drawable.bg_input_light;
            arrowBgRes = R.drawable.bg_arrow_light;
            arrowIconColor = textColor;
        }

        rootLayout.setBackgroundColor(bgColor);

        // Update labels and RadioButton text colors
        tvFullNameLabel.setTextColor(textColor);
        tvDobLabel.setTextColor(textColor);
        tvBgColorLabel.setTextColor(textColor);
        tvDarkModeLabel.setTextColor(textColor);
        rbPink.setTextColor(textColor);
        rbBlue.setTextColor(textColor);
        rbPurple.setTextColor(textColor);

        // Update input fields
        etFullName.setBackgroundResource(inputBgRes);
        etFullName.setTextColor(textColor);
        etFullName.setHintTextColor(hintColor);

        etDateOfBirth.setBackgroundResource(inputBgRes);
        etDateOfBirth.setTextColor(textColor);
        etDateOfBirth.setHintTextColor(hintColor);

        // Update arrow buttons
        btnPrevImage.setBackgroundResource(arrowBgRes);
        btnNextImage.setBackgroundResource(arrowBgRes);
        btnPrevImage.setColorFilter(arrowIconColor);
        btnNextImage.setColorFilter(arrowIconColor);

        // Update status/navigation bar icon colors
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(!isDarkMode);
        controller.setAppearanceLightNavigationBars(!isDarkMode);
    }

    private void openPreviewScreen() {
        String fullName = etFullName.getText().toString().trim();
        String dob = etDateOfBirth.getText().toString().trim();

        Intent intent = new Intent(this, MainActivity2.class);
        intent.putExtra(EXTRA_IMAGE_RES_ID, profileImages[currentImageIndex]);
        intent.putExtra(EXTRA_FULL_NAME, fullName);
        intent.putExtra(EXTRA_DOB, dob);
        intent.putExtra(EXTRA_BG_COLOR, selectedColor);
        intent.putExtra(EXTRA_DARK_MODE, isDarkMode);
        startActivity(intent);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_IMAGE_INDEX, currentImageIndex);
        outState.putString(STATE_BG_COLOR, selectedColor);
        outState.putBoolean(STATE_DARK_MODE, isDarkMode);
    }
}
