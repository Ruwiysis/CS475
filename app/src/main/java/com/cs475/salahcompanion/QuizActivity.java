package com.cs475.salahcompanion;

import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class QuizActivity extends AppCompatActivity {

    private static final int TOTAL = 10;
    private static final int XP_PER_CORRECT = 5;
    private static final String KEY_ORDER = "order";
    private static final String KEY_INDEX = "index";
    private static final String KEY_SCORE = "score";

    private int[] order;          // which questions of the bank are used, in order
    private int currentIndex = 0;
    private int score = 0;

    private TextView tvProgress, tvQuestion, tvQuestionArabic;
    private ProgressBar progressBar;
    private RadioGroup rgOptions;
    private RadioButton[] options;
    private Button btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvProgress = findViewById(R.id.tvQuizProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvQuestionArabic = findViewById(R.id.tvQuestionArabic);
        progressBar = findViewById(R.id.progressQuiz);
        rgOptions = findViewById(R.id.rgOptions);
        btnNext = findViewById(R.id.btnNext);
        options = new RadioButton[]{
                findViewById(R.id.rbOption0), findViewById(R.id.rbOption1),
                findViewById(R.id.rbOption2), findViewById(R.id.rbOption3)};

        // Rotation: restore the same questions, position and score
        if (savedInstanceState != null) {
            order = savedInstanceState.getIntArray(KEY_ORDER);
            currentIndex = savedInstanceState.getInt(KEY_INDEX, 0);
            score = savedInstanceState.getInt(KEY_SCORE, 0);
        }
        if (order == null || order.length != TOTAL || currentIndex < 0 || currentIndex >= TOTAL) {
            order = QuestionBank.randomOrder(TOTAL);
            currentIndex = 0;
            score = 0;
        }

        btnNext.setOnClickListener(v -> onNextClicked());
        showQuestion();
    }

    private void showQuestion() {
        Question q = QuestionBank.get(order[currentIndex]);

        tvProgress.setText(getString(R.string.quiz_progress, currentIndex + 1, TOTAL));
        progressBar.setMax(TOTAL);
        progressBar.setProgress(currentIndex + 1);
        tvQuestion.setText(q.getText());

        if (q.getArabicPrompt() == null) {
            tvQuestionArabic.setVisibility(View.GONE);
        } else {
            tvQuestionArabic.setVisibility(View.VISIBLE);
            tvQuestionArabic.setText(q.getArabicPrompt());
        }

        rgOptions.clearCheck();
        float arabicSize = getResources().getDimension(R.dimen.text_arabic);
        for (int i = 0; i < options.length; i++) {
            options[i].setText(q.getOptions()[i]);
            if (q.hasArabicOptions()) {
                options[i].setTextSize(TypedValue.COMPLEX_UNIT_PX, arabicSize);
                options[i].setTextDirection(View.TEXT_DIRECTION_RTL);
            } else {
                options[i].setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                options[i].setTextDirection(View.TEXT_DIRECTION_LOCALE);
            }
        }

        btnNext.setText(currentIndex == TOTAL - 1 ? R.string.quiz_finish : R.string.quiz_next);
    }

    private void onNextClicked() {
        int checkedId = rgOptions.getCheckedRadioButtonId();
        if (checkedId == -1) {
            Toast.makeText(this, R.string.quiz_choose, Toast.LENGTH_SHORT).show();
            return;
        }

        Question q = QuestionBank.get(order[currentIndex]);
        int chosen = rgOptions.indexOfChild(findViewById(checkedId));

        if (chosen == q.getCorrectIndex()) {
            score++;
            Toast.makeText(this, R.string.quiz_correct, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this,
                    getString(R.string.quiz_wrong, q.getOptions()[q.getCorrectIndex()]),
                    Toast.LENGTH_SHORT).show();
        }

        currentIndex++;
        if (currentIndex >= TOTAL) {
            finishQuiz();
        } else {
            showQuestion();
        }
    }

    private void finishQuiz() {
        if (isFinishing()) return;

        int xp = score * XP_PER_CORRECT;
        StatsManager.addXp(this, xp);

        // DATA PASSING #2: send score, total and XP to the result screen
        Intent intent = new Intent(QuizActivity.this, QuizResultActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("total", TOTAL);
        intent.putExtra("xp", xp);
        startActivity(intent);
        finish();   // so Back does not return to a finished quiz
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putIntArray(KEY_ORDER, order);
        outState.putInt(KEY_INDEX, currentIndex);
        outState.putInt(KEY_SCORE, score);
    }
}
