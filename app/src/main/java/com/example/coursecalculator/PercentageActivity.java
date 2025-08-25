package com.example.coursecalculator;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PercentageActivity extends AppCompatActivity {
    Spinner subjectCountSpinner;
    LinearLayout subjectsContainer;
    Button generateButton, calculateButton;
    TextView resultTextView;

    EditText[][] subjectInputs; // [][0] = Marks, [][1] = Max Marks

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_percentage);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        subjectCountSpinner = findViewById(R.id.subjectCountSpinner);
        subjectsContainer = findViewById(R.id.subjectsContainer);
        generateButton = findViewById(R.id.generateButton);
        calculateButton = findViewById(R.id.calculateButton);
        resultTextView = findViewById(R.id.resultTextView);

        // Spinner values (1–10 subjects)
        Integer[] subjectCounts = new Integer[10];
        for (int i = 0; i < 10; i++) subjectCounts[i] = i + 1;
        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, subjectCounts);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        subjectCountSpinner.setAdapter(adapter);

        generateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int count = (int) subjectCountSpinner.getSelectedItem();
                generateSubjectInputs(count);
            }
        });

        calculateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculatePercentage();
            }
        });
    }

    private void generateSubjectInputs(int count) {
        subjectsContainer.removeAllViews();
        subjectInputs = new EditText[count][2];

        for (int i = 0; i < count; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 16, 0, 16);

            EditText marksInput = new EditText(this);
            marksInput.setHint("Marks (Subject " + (i + 1) + ")");
            marksInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
            marksInput.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            EditText maxMarksInput = new EditText(this);
            maxMarksInput.setHint("Max Marks (default 100)");
            maxMarksInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            maxMarksInput.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            row.addView(marksInput);
            row.addView(maxMarksInput);

            subjectsContainer.addView(row);

            subjectInputs[i][0] = marksInput;
            subjectInputs[i][1] = maxMarksInput;
        }
    }

    private void calculatePercentage() {
        if (subjectInputs == null || subjectInputs.length == 0) {
            Toast.makeText(this, "Please generate subject fields first!", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalObtained = 0;
        double totalMax = 0;

        for (int i = 0; i < subjectInputs.length; i++) {
            String marksStr = subjectInputs[i][0].getText().toString().trim();
            String maxStr = subjectInputs[i][1].getText().toString().trim();

            if (TextUtils.isEmpty(marksStr)) {
                Toast.makeText(this, "Enter marks for Subject " + (i + 1), Toast.LENGTH_SHORT).show();
                return;
            }

            double marks = Double.parseDouble(marksStr);
            double maxMarks = TextUtils.isEmpty(maxStr) ? 100 : Double.parseDouble(maxStr);

            totalObtained += marks;
            totalMax += maxMarks;
        }

        double percentage = (totalObtained / totalMax) * 100;
        resultTextView.setText(String.format("Total: %.2f / %.2f\nPercentage: %.2f%%", totalObtained, totalMax, percentage));
        findViewById(R.id.resultCard).setVisibility(View.VISIBLE);
    }
}