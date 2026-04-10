package com.puzzle.sliding;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class GameBoardView extends View {

    public interface OnMoveListener {
        void onMoveMade(boolean valid);
        void onPuzzleSolved();
    }

    private PuzzleBoard board;
    private Paint tilePaint, textPaint, bgPaint, emptyPaint, borderPaint;
    private int tileSize, padX, padY;
    private boolean isAnimating = false;
    private OnMoveListener moveListener;

    // Animation state
    private int animTilePos = -1;
    private float animOffsetX = 0, animOffsetY = 0;

    private static final int[] TILE_COLORS = {
        0xFF6200EE, 0xFF3700B3, 0xFF03DAC5, 0xFF018786,
        0xFFBB86FC, 0xFF0288D1, 0xFF0097A7, 0xFF00796B,
        0xFF558B2F, 0xFFF57F17, 0xFFE65100, 0xFFAD1457,
        0xFF4527A0, 0xFF1565C0, 0xFF00695C, 0xFF283593,
        0xFF4E342E, 0xFF37474F, 0xFF880E4F, 0xFF1A237E,
        0xFF33691E, 0xFF827717, 0xFFBF360C, 0xFF006064
    };

    public GameBoardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GameBoardView(Context context) {
        super(context);
        init(context);
    }

    private void init(Context context) {
        tilePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setShadowLayer(3f, 1f, 1f, 0x66000000);

        bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(0xFF1A1A2E);

        emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        emptyPaint.setColor(0xFF0F3460);

        borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setColor(0xFF16213E);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
    }

    public void setBoard(PuzzleBoard board) {
        this.board = board;
        recalcLayout();
        invalidate();
    }

    public void setOnMoveListener(OnMoveListener l) { this.moveListener = l; }

    private void recalcLayout() {
        if (board == null) return;
        int gap = 12;
        int usable = Math.min(getWidth(), getHeight()) - gap * 2;
        tileSize = usable / board.getSize();
        padX = (getWidth()  - tileSize * board.getSize()) / 2;
        padY = (getHeight() - tileSize * board.getSize()) / 2;
        textPaint.setTextSize(tileSize * 0.38f);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        recalcLayout();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (board == null) return;
        int size = board.getSize();
        int[] tiles = board.getTiles();

        // Board background
        RectF bg = new RectF(padX - 10, padY - 10,
                padX + tileSize * size + 10, padY + tileSize * size + 10);
        canvas.drawRoundRect(bg, 20, 20, bgPaint);

        for (int i = 0; i < tiles.length; i++) {
            int row = i / size, col = i % size;
            float x = padX + col * tileSize;
            float y = padY + row * tileSize;

            if (i == animTilePos) {
                x += animOffsetX;
                y += animOffsetY;
            }

            float gap = 5f;
            RectF rect = new RectF(x + gap, y + gap, x + tileSize - gap, y + tileSize - gap);

            if (tiles[i] == 0 && i != animTilePos) {
                canvas.drawRoundRect(rect, 12, 12, emptyPaint);
            } else if (tiles[i] != 0) {
                int colorIdx = (tiles[i] - 1) % TILE_COLORS.length;
                tilePaint.setColor(TILE_COLORS[colorIdx]);

                // Shine effect
                tilePaint.setShadowLayer(6f, 3f, 3f, 0x44000000);
                canvas.drawRoundRect(rect, 12, 12, tilePaint);

                // Draw number
                float cx = rect.centerX();
                float cy = rect.centerY() - (textPaint.ascent() + textPaint.descent()) / 2f;
                canvas.drawText(String.valueOf(tiles[i]), cx, cy, textPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() != MotionEvent.ACTION_UP || board == null || isAnimating) return true;
        int col = (int)((event.getX() - padX) / tileSize);
        int row = (int)((event.getY() - padY) / tileSize);
        if (col < 0 || col >= board.getSize() || row < 0 || row >= board.getSize()) return true;
        int pos = row * board.getSize() + col;
        attemptMove(pos);
        return true;
    }

    private void attemptMove(int pos) {
        int emptyPos = board.getEmptyPos();
        int er = emptyPos / board.getSize(), ec = emptyPos % board.getSize();
        int tr = pos / board.getSize(), tc = pos % board.getSize();

        float targetDx = 0, targetDy = 0;
        boolean adjacent = false;
        if (tc == ec && Math.abs(tr - er) == 1) { targetDy = (er - tr) * tileSize; adjacent = true; }
        if (tr == er && Math.abs(tc - ec) == 1) { targetDx = (ec - tc) * tileSize; adjacent = true; }

        if (!adjacent) {
            if (moveListener != null) moveListener.onMoveMade(false);
            return;
        }

        final float dx = targetDx, dy = targetDy;
        animTilePos = pos;
        animOffsetX = 0; animOffsetY = 0;
        isAnimating = true;

        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(120);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            animOffsetX = dx * f;
            animOffsetY = dy * f;
            invalidate();
        });
        anim.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                board.tryMove(pos);
                animTilePos = -1;
                animOffsetX = 0; animOffsetY = 0;
                isAnimating = false;
                invalidate();
                if (moveListener != null) {
                    moveListener.onMoveMade(true);
                    if (board.isSolved()) moveListener.onPuzzleSolved();
                }
            }
        });
        anim.start();
    }
}
