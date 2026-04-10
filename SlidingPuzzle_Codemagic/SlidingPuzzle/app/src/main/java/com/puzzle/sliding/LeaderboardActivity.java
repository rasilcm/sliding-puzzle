package com.puzzle.sliding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TabHost;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    private ScoreManager scoreManager;
    private SoundManager soundManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        scoreManager = new ScoreManager(this);
        soundManager = new SoundManager();

        ImageButton btnBack  = findViewById(R.id.btnBackLb);
        ImageButton btnClear = findViewById(R.id.btnClear);

        btnBack.setOnClickListener(v -> { soundManager.playTap(); finish(); });
        btnClear.setOnClickListener(v -> confirmClear());

        setupTabs();
    }

    private void setupTabs() {
        TabHost tabHost = findViewById(R.id.tabHost);
        tabHost.setup();

        String[] diffs = {"EASY", "MEDIUM", "HARD"};
        String[] labels = {"Easy", "Medium", "Hard"};

        for (int i = 0; i < diffs.length; i++) {
            final String diff = diffs[i];
            TabHost.TabSpec spec = tabHost.newTabSpec(diff);
            spec.setIndicator(labels[i]);
            spec.setContent(tag -> {
                ListView lv = new ListView(this);
                lv.setTag(diff);
                lv.setDivider(null);
                lv.setAdapter(new ScoreAdapter(scoreManager.getScores(diff)));
                return lv;
            });
            tabHost.addTab(spec);
        }
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
                .setTitle("Clear Scores")
                .setMessage("Delete all high scores?")
                .setPositiveButton("Clear", (d, w) -> {
                    scoreManager.clearAll();
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private class ScoreAdapter extends BaseAdapter {
        private final List<ScoreManager.ScoreEntry> data;

        ScoreAdapter(List<ScoreManager.ScoreEntry> data) { this.data = data; }

        @Override public int getCount() { return data.isEmpty() ? 1 : data.size(); }
        @Override public Object getItem(int pos) { return data.isEmpty() ? null : data.get(pos); }
        @Override public long getItemId(int pos) { return pos; }

        @Override
        public View getView(int pos, View cv, ViewGroup parent) {
            if (data.isEmpty()) {
                TextView empty = new TextView(LeaderboardActivity.this);
                empty.setText("No scores yet!\nPlay a game to set a record.");
                empty.setTextSize(16f);
                empty.setGravity(android.view.Gravity.CENTER);
                empty.setTextColor(0xFFAAAAAA);
                empty.setPadding(32, 80, 32, 80);
                return empty;
            }

            if (cv == null) {
                cv = LayoutInflater.from(LeaderboardActivity.this)
                        .inflate(R.layout.item_score, parent, false);
            }

            ScoreManager.ScoreEntry e = data.get(pos);
            ((TextView) cv.findViewById(R.id.tvRank)).setText("#" + (pos + 1));
            ((TextView) cv.findViewById(R.id.tvScoreVal)).setText(String.valueOf(e.score));
            ((TextView) cv.findViewById(R.id.tvMovesVal)).setText(e.moves + " moves");
            int m = e.timeSeconds / 60, s = e.timeSeconds % 60;
            ((TextView) cv.findViewById(R.id.tvTimeVal)).setText(String.format("%02d:%02d", m, s));
            ((TextView) cv.findViewById(R.id.tvDate)).setText(e.date);

            // Gold/silver/bronze tints
            int[] rankColors = {0xFFFFD700, 0xFFC0C0C0, 0xFFCD7F32};
            int rankColor = pos < 3 ? rankColors[pos] : 0xFFAAAAAA;
            ((TextView) cv.findViewById(R.id.tvRank)).setTextColor(rankColor);

            // Animate entry
            cv.setAlpha(0f);
            cv.animate().alpha(1f).setDuration(200).setStartDelay(pos * 50L).start();

            return cv;
        }
    }
}
