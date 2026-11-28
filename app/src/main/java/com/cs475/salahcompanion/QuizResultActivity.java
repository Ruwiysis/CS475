package com.cs475.salahcompanion;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class QuizResultActivity extends AppCompatActivity {

    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz_result);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // DATA PASSING #2: read what QuizActivity sent
        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 0);
        int xp = getIntent().getIntExtra("xp", 0);

        if (total <= 0) {
            Toast.makeText(this, R.string.result_none, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = new DatabaseHelper(this);

        // Headline card: message depends on the score
        int percentage = Math.round(score * 100f / total);
        int messageRes;
        if (score >= 8) {
            messageRes = R.string.result_excellent;
        } else if (score >= 5) {
            messageRes = R.string.result_good;
        } else {
            messageRes = R.string.result_keep_practicing;
        }
        ((TextView) findViewById(R.id.tvResultHeadline))
                .setText(getString(R.string.result_headline, score, total, getString(messageRes)));

        // Summary table
        ((TextView) findViewById(R.id.tvRowScore)).setText(score + " / " + total);
        ((TextView) findViewById(R.id.tvRowPercentage)).setText(percentage + "%");
        ((TextView) findViewById(R.id.tvRowXpEarned)).setText("+" + xp);
        ((TextView) findViewById(R.id.tvRowTotalXp)).setText(String.valueOf(StatsManager.getXp(this)));
        ((TextView) findViewById(R.id.tvRowLevel)).setText(String.valueOf(StatsManager.getLevel(this)));

        // INSERT the attempt only the first time (not again after a rotation)
        if (savedInstanceState == null) {
            String today = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ENGLISH).format(new Date());
            boolean ok = db.insertQuizResult(today, score, total, xp);
            Toast.makeText(this, ok ? R.string.result_saved : R.string.result_save_failed,
                    Toast.LENGTH_SHORT).show();
        }

        // SELECT ALL: past attempts, newest first
        fillPastAttempts();

        findViewById(R.id.btnTryAgain).setOnClickListener(v -> {
            startActivity(new Intent(QuizResultActivity.this, QuizActivity.class));
            finish();
        });

        findViewById(R.id.btnHome).setOnClickListener(v -> {
            Intent home = new Intent(QuizResultActivity.this, MainActivity.class);
            home.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(home);
            finish();
        });
    }

    private void fillPastAttempts() {
        TableLayout table = findViewById(R.id.tablePastAttempts);
        // keep the header row (index 0), remove anything else
        if (table.getChildCount() > 1) {
            table.removeViews(1, table.getChildCount() - 1);
        }

        for (QuizResult r : db.getAllQuizResults()) {
            TableRow row = new TableRow(this);

            row.addView(makeCell(r.getDate(), Gravity.START));
            row.addView(makeCell(r.getScore() + " / " + r.getTotal(), Gravity.CENTER));
            row.addView(makeCell("+" + r.getXpEarned(), Gravity.END));
            table.addView(row);
        }
    }

    private TextView makeCell(String text, int gravity) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setGravity(gravity);
        int pad = dp(8);
        tv.setPadding(pad, pad, pad, pad);   // pad the cell, not the row, so the last column is not cut off
        tv.setLayoutParams(new TableRow.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return tv;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
