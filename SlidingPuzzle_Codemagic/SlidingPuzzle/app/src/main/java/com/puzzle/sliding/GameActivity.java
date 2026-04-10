package com.puzzle.sliding;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.BounceInterpolator;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {

    private GameBoardView boardView;
    private PuzzleBoard board;
    private SoundManager soundManager;
    private ScoreManager scoreManager;

    private TextView tvMoves, tvTimer, tvDifficulty;
    private String difficulty;
    private int moveCount = 0, elapsedSeconds = 0;
    private boolean timerRunning = false, gameOver = false;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable timerRunnable = new Runnable() {
        @Override public void run() {
            if (timerRunning) {
                elapsedSeconds++;
                updateTimerDisplay();
                handler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        difficulty  = getIntent().getStringExtra("DIFFICULTY");
        boolean snd = getIntent().getBooleanExtra("SOUND_ON", true);
        if (difficulty == null) difficulty = "MEDIUM";

        soundManager = new SoundManager();
        soundManager.setEnabled(snd);
        scoreManager = new ScoreManager(this);

        tvMoves      = findViewById(R.id.tvMoves);
        tvTimer      = findViewById(R.id.tvTimer);
        tvDifficulty = findViewById(R.id.tvDifficulty);
        boardView    = findViewById(R.id.boardView);

        ImageButton btnBack    = findViewById(R.id.btnBack);
        Button      btnShuffle = findViewById(R.id.btnShuffle);

        int gridSize = difficulty.equals("EASY") ? 3 : difficulty.equals("MEDIUM") ? 4 : 5;
        tvDifficulty.setText(difficulty + " (" + gridSize + "×" + gridSize + ")");

        board = new PuzzleBoard(gridSize);
        board.shuffle();
        boardView.setBoard(board);
        boardView.setOnMoveListener(new GameBoardView.OnMoveListener() {
            @Override public void onMoveMade(boolean valid) {
                if (valid) {
                    soundManager.playSlide();
                    moveCount++;
                    tvMoves.setText(String.valueOf(moveCount));
                    if (!timerRunning && !gameOver) startTimer();
                } else {
                    soundManager.playInvalid();
                    shakeView(boardView);
                }
            }
            @Override public void onPuzzleSolved() { handleWin(); }
        });

        btnBack.setOnClickListener(v -> { soundManager.playTap(); finish(); });
        btnShuffle.setOnClickListener(v -> {
            soundManager.playTap();
            restartGame();
        });

        updateTimerDisplay();
    }

    private void startTimer() {
        timerRunning = true;
        handler.postDelayed(timerRunnable, 1000);
    }

    private void stopTimer() {
        timerRunning = false;
        handler.removeCallbacks(timerRunnable);
    }

    private void updateTimerDisplay() {
        int m = elapsedSeconds / 60, s = elapsedSeconds % 60;
        tvTimer.setText(String.format("%02d:%02d", m, s));
    }

    private void handleWin() {
        stopTimer();
        gameOver = true;
        soundManager.playWin();

        int score = ScoreManager.calcScore(difficulty, moveCount, elapsedSeconds);
        scoreManager.saveScore(difficulty, score, moveCount, elapsedSeconds);

        // Celebrate animation
        boardView.animate().scaleX(1.05f).scaleY(1.05f).setDuration(200)
                .withEndAction(() -> boardView.animate().scaleX(1f).scaleY(1f).setDuration(200).start())
                .start();

        handler.postDelayed(() -> showWinDialog(score), 500);
    }

    private void showWinDialog(int score) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_win);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT);
        dialog.setCancelable(false);

        TextView tvScore  = dialog.findViewById(R.id.tvWinScore);
        TextView tvMovesW = dialog.findViewById(R.id.tvWinMoves);
        TextView tvTimeW  = dialog.findViewById(R.id.tvWinTime);
        Button btnPlay    = dialog.findViewById(R.id.btnPlayAgain);
        Button btnMenu    = dialog.findViewById(R.id.btnMenu);

        tvScore.setText(String.valueOf(score));
        tvMovesW.setText(moveCount + " moves");
        int m = elapsedSeconds / 60, s = elapsedSeconds % 60;
        tvTimeW.setText(String.format("%02d:%02d", m, s));

        // Bounce in
        View card = dialog.findViewById(R.id.winCard);
        card.setScaleX(0.3f); card.setScaleY(0.3f); card.setAlpha(0f);
        card.animate().scaleX(1f).scaleY(1f).alpha(1f)
                .setDuration(500).setInterpolator(new BounceInterpolator()).start();

        btnPlay.setOnClickListener(v -> {
            soundManager.playTap();
            dialog.dismiss();
            restartGame();
        });
        btnMenu.setOnClickListener(v -> {
            soundManager.playTap();
            dialog.dismiss();
            finish();
        });

        dialog.show();
    }

    private void restartGame() {
        stopTimer();
        elapsedSeconds = 0;
        moveCount = 0;
        gameOver = false;
        timerRunning = false;
        updateTimerDisplay();
        tvMoves.setText("0");
        board.shuffle();
        boardView.setBoard(board);
    }

    private void shakeView(View v) {
        float d = 14f;
        v.animate().translationX(-d).setDuration(50).withEndAction(() ->
        v.animate().translationX(d).setDuration(50).withEndAction(() ->
        v.animate().translationX(-d/2).setDuration(50).withEndAction(() ->
        v.animate().translationX(0).setDuration(50).start()).start()).start()).start();
    }

    @Override protected void onPause()   { super.onPause();   stopTimer(); }
    @Override protected void onResume()  { super.onResume();  if (!gameOver && moveCount > 0) startTimer(); }
    @Override protected void onDestroy() { super.onDestroy(); stopTimer(); }
}
