package io.credib.mobileapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextPassword, editTextRules;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPassword = findViewById(R.id.editTextPassword);
        editTextRules = findViewById(R.id.editTextRules);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Strength score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculatePasswordScore();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    /**
     * Primitive scoring based on some default/common rules:
     * - Length: min 8 characters for full score
     * - Uppercase, lowercase, numbers, symbols (punctuation)
     * - Rules input can contain: "length", "upper", "lower", "number", "symbol"
     */
    private void calculatePasswordScore() {
        String password = editTextPassword.getText().toString();
        String rulesStr = editTextRules.getText().toString().toLowerCase();

        if (password.isEmpty() || rulesStr.isEmpty()) {
            Toast.makeText(this, "Enter password and rules.", Toast.LENGTH_SHORT).show();
            return;
        }

        int score = 0;
        int maxScore = 100;
        int ruleCount = 0;

        // Check rules, add points per rule met
        if (rulesStr.contains("length")) {
            ruleCount++;
            score += Math.min(25, password.length() * 3); // 8+ chars = 24+
        }
        if (rulesStr.contains("upper")) {
            ruleCount++;
            if (password.matches(".*[A-Z].*")) score += 20;
        }
        if (rulesStr.contains("lower")) {
            ruleCount++;
            if (password.matches(".*[a-z].*")) score += 20;
        }
        if (rulesStr.contains("number")) {
            ruleCount++;
            if (password.matches(".*[0-9].*")) score += 20;
        }
        if (rulesStr.contains("symbol")) {
            ruleCount++;
            if (password.matches(".*[^a-zA-Z0-9].*")) score += 15;
        }

        // If all rules present and met, boost
        if (ruleCount >= 5 && score >= 90) score = 100;

        resultText = String.format("Password strength: %d/100\n", score);
        if (score == 100)
            resultText += "Excellent! Meets all rules.";
        else if (score >= 80)
            resultText += "Very good.";
        else if (score >= 60)
            resultText += "Good.";
        else if (score >= 40)
            resultText += "Weak.";
        else
            resultText += "Very weak.";

        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PasswordScoreX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextPassword.setText("");
        editTextRules.setText("");
        resultText = "";
        textResult.setText("Strength score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}