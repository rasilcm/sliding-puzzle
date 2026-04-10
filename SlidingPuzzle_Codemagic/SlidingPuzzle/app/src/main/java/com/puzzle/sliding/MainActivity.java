package com.puzzle.sliding;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private SoundManager soundManager;
    private ScoreManager scoreManager;
    private boolean soundOn = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        soundManager = new SoundManager();
        scoreManager = new ScoreManager(this);

        Button btnEasy   = findViewById(R.id.btnEasy);
        Button btnMedium = findViewById(R.id.btnMedium);
        Button btnHard   = findViewById(R.id.btnHard);
        Button btnLeaderboard = findViewById(R.id.btnLeaderboard);
        ImageButton btnSound = findViewById(R.id.btnSound);
        TextView tvBestEasy   = findViewById(R.id.tvBestEasy);
        TextView tvBestMedium = findViewById(R.id.tvBestMedium);
        TextView tvBestHard   = findViewById(R.id.tvBestHard);

        // Animate title
        View title = findViewById(R.id.tvTitle);
        title.startAnimation(AnimationUtils.loadAnimation(this, android.R.anim.fade_in));

        // Animate buttons in sequence
        animateButton(btnEasy,   200);
        animateButton(btnMedium, 350);
        animateButton(btnHard,   500);
        animateButton(btnLeaderboard, 650);

        updateBestScores(tvBestEasy, tvBestMedium, tvBestHard);

        btnEasy.setOnClickListener(v   -> launchGame("EASY"));
        btnMedium.setOnClickListener(v -> launchGame("MEDIUM"));
        btnHard.setOnClickListener(v   -> launchGame("HARD"));

        btnLeaderboard.setOnClickListener(v -> {
            soundManager.playTap();
            startActivity(new Intent(this, LeaderboardActivity.class));
        });

        btnSound.setOnClickListener(v -> {
            soundOn = !soundOn;
            soundManager.setEnabled(soundOn);
            btnSound.setImageResource(soundOn
                    ? android.R.drawable.ic_lock_silent_mode_off
                    : android.R.drawable.ic_lock_silent_mode);
            Toast.makeText(this, soundOn ? "Sound ON" : "Sound OFF", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        TextView tvBestEasy   = findViewById(R.id.tvBestEasy);
        TextView tvBestMedium = findViewById(R.id.tvBestMedium);
        TextView tvBestHard   = findViewById(R.id.tvBestHard);
        updateBestScores(tvBestEasy, tvBestMedium, tvBestHard);
    }

    private void updateBestScores(TextView easy, TextView medium, TextView hard) {
        int be = scoreManager.getBestScore("EASY");
        int bm = scoreManager.getBestScore("MEDIUM");
        int bh = scoreManager.getBestScore("HARD");
        easy.setText(be > 0 ? "Best: " + be : "No record yet");
        medium.setText(bm > 0 ? "Best: " + bm : "No record yet");
        hard.setText(bh > 0 ? "Best: " + bh : "No record yet");
    }

    private void launchGame(String difficulty) {
        soundManager.playTap();
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra("DIFFICULTY", difficulty);
        intent.putExtra("SOUND_ON", soundOn);
        startActivity(intent);
    }

    private void animateButton(View v, long delayMs) {
        v.setAlpha(0f);
        v.setTranslationY(60f);
        v.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .setStartDelay(delayMs)
                .start();
    }
}
