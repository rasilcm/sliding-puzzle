package com.puzzle.sliding;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScoreManager {
    private static final String PREFS_NAME = "PuzzleScores";
    private static final int MAX_SCORES = 10;
    private final SharedPreferences prefs;

    public static class ScoreEntry implements Comparable<ScoreEntry> {
        public final int score, moves, timeSeconds;
        public final String difficulty, date;

        public ScoreEntry(int score, int moves, int timeSeconds, String difficulty, String date) {
            this.score = score; this.moves = moves;
            this.timeSeconds = timeSeconds; this.difficulty = difficulty; this.date = date;
        }

        @Override public int compareTo(ScoreEntry other) {
            return Integer.compare(other.score, this.score); // descending
        }
    }

    public ScoreManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** Score formula: higher is better — fewer moves, less time = more score */
    public static int calcScore(String difficulty, int moves, int seconds) {
        int base = difficulty.equals("EASY") ? 1000 : difficulty.equals("MEDIUM") ? 3000 : 6000;
        int movePenalty = moves * (difficulty.equals("EASY") ? 5 : difficulty.equals("MEDIUM") ? 8 : 12);
        int timePenalty = seconds * 2;
        return Math.max(0, base - movePenalty - timePenalty);
    }

    public void saveScore(String difficulty, int score, int moves, int seconds) {
        List<ScoreEntry> entries = getScores(difficulty);
        String date = android.text.format.DateFormat.format("MM/dd HH:mm",
                new java.util.Date()).toString();
        entries.add(new ScoreEntry(score, moves, seconds, difficulty, date));
        Collections.sort(entries);
        if (entries.size() > MAX_SCORES) entries = entries.subList(0, MAX_SCORES);

        SharedPreferences.Editor ed = prefs.edit();
        ed.putInt(difficulty + "_count", entries.size());
        for (int i = 0; i < entries.size(); i++) {
            ScoreEntry e = entries.get(i);
            ed.putInt(difficulty + "_score_" + i, e.score);
            ed.putInt(difficulty + "_moves_" + i, e.moves);
            ed.putInt(difficulty + "_time_"  + i, e.timeSeconds);
            ed.putString(difficulty + "_date_" + i, e.date);
        }
        ed.apply();
    }

    public List<ScoreEntry> getScores(String difficulty) {
        int count = prefs.getInt(difficulty + "_count", 0);
        List<ScoreEntry> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(new ScoreEntry(
                prefs.getInt(difficulty + "_score_" + i, 0),
                prefs.getInt(difficulty + "_moves_" + i, 0),
                prefs.getInt(difficulty + "_time_"  + i, 0),
                difficulty,
                prefs.getString(difficulty + "_date_" + i, "")
            ));
        }
        return list;
    }

    public int getBestScore(String difficulty) {
        List<ScoreEntry> scores = getScores(difficulty);
        return scores.isEmpty() ? 0 : scores.get(0).score;
    }

    public void clearAll() {
        prefs.edit().clear().apply();
    }
}
