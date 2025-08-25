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

public class CgpaActivity extends AppCompatActivity {
    Spinner semesterCountSpinner;
    LinearLayout semestersContainer;
    Button generateButton, calculateButton;
    TextView resultTextView;

    EditText[][] semesterInputs; // [][0] = SGPA, [][1] = Credits

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cgpa);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        semesterCountSpinner = findViewById(R.id.semesterCountSpinner);
        semestersContainer = findViewById(R.id.semestersContainer);
        generateButton = findViewById(R.id.generateButton);
        calculateButton = findViewById(R.id.calculateButton);
        resultTextView = findViewById(R.id.resultTextView);

        // Spinner values (1–12 semesters)
        Integer[] semesterCounts = new Integer[12];
        for (int i = 0; i < 12; i++) semesterCounts[i] = i + 1;
        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, semesterCounts);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        semesterCountSpinner.setAdapter(adapter);

        generateButton.setOnClickListener(v -> {
            int count = (int) semesterCountSpinner.getSelectedItem();
            generateSemesterInputs(count);
        });

        calculateButton.setOnClickListener(v -> calculateCGPA());
    }

    private void generateSemesterInputs(int count) {
        semestersContainer.removeAllViews();
        semesterInputs = new EditText[count][2];

        for (int i = 0; i < count; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 16, 0, 16);

            EditText sgpaInput = new EditText(this);
            sgpaInput.setHint("SGPA (Sem " + (i + 1) + ")");
            sgpaInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
            sgpaInput.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            EditText creditsInput = new EditText(this);
            creditsInput.setHint("Credits");
            creditsInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
            creditsInput.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            row.addView(sgpaInput);
            row.addView(creditsInput);

            semestersContainer.addView(row);

            semesterInputs[i][0] = sgpaInput;
            semesterInputs[i][1] = creditsInput;
        }
    }

    private void calculateCGPA() {
        if (semesterInputs == null || semesterInputs.length == 0) {
            Toast.makeText(this, "Please generate semester fields first!", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalWeighted = 0;
        double totalCredits = 0;

        for (int i = 0; i < semesterInputs.length; i++) {
            String sgpaStr = semesterInputs[i][0].getText().toString().trim();
            String creditStr = semesterInputs[i][1].getText().toString().trim();

            if (TextUtils.isEmpty(sgpaStr) || TextUtils.isEmpty(creditStr)) {
                Toast.makeText(this, "Enter SGPA & Credits for Semester " + (i + 1), Toast.LENGTH_SHORT).show();
                return;
            }

            double sgpa = Double.parseDouble(sgpaStr);
            double credits = Double.parseDouble(creditStr);

            totalWeighted += sgpa * credits;
            totalCredits += credits;
        }

        if (totalCredits == 0) {
            Toast.makeText(this, "Credits cannot be zero!", Toast.LENGTH_SHORT).show();
            return;
        }

        double cgpa = totalWeighted / totalCredits;
        resultTextView.setText(String.format("Final CGPA: %.2f", cgpa));

        findViewById(R.id.resultCard).setVisibility(View.VISIBLE);
    }
}
