package com.puzzle.sliding;

import java.util.Arrays;
import java.util.Random;

public class PuzzleBoard {
    private int[] tiles;
    private int size;
    private int emptyPos;
    private int moveCount;

    public PuzzleBoard(int size) {
        this.size = size;
        this.moveCount = 0;
        tiles = new int[size * size];
        reset();
    }

    private void reset() {
        for (int i = 0; i < tiles.length - 1; i++) tiles[i] = i + 1;
        tiles[tiles.length - 1] = 0;
        emptyPos = tiles.length - 1;
        moveCount = 0;
    }

    public void shuffle() {
        reset();
        Random rand = new Random();
        int shuffleMoves = size * size * 200;
        for (int i = 0; i < shuffleMoves; i++) {
            int[] neighbors = getValidNeighbors(emptyPos);
            int pick = neighbors[rand.nextInt(neighbors.length)];
            swapTiles(emptyPos, pick);
            emptyPos = pick;
        }
        moveCount = 0;
    }

    private int[] getValidNeighbors(int pos) {
        int row = pos / size, col = pos % size;
        int[] temp = new int[4];
        int count = 0;
        if (row > 0)        temp[count++] = pos - size;
        if (row < size - 1) temp[count++] = pos + size;
        if (col > 0)        temp[count++] = pos - 1;
        if (col < size - 1) temp[count++] = pos + 1;
        return Arrays.copyOf(temp, count);
    }

    private void swapTiles(int a, int b) {
        int tmp = tiles[a]; tiles[a] = tiles[b]; tiles[b] = tmp;
    }

    /** Returns direction of slide: 0=none, 1=left, 2=right, 3=up, 4=down */
    public int tryMove(int pos) {
        int row = pos / size, col = pos % size;
        int er = emptyPos / size, ec = emptyPos % size;
        if (col == ec && row - er == 1) { doMove(pos); return 3; }  // tile moves up
        if (col == ec && row - er == -1){ doMove(pos); return 4; }  // tile moves down
        if (row == er && col - ec == 1) { doMove(pos); return 1; }  // tile moves left
        if (row == er && col - ec == -1){ doMove(pos); return 2; }  // tile moves right
        return 0;
    }

    private void doMove(int pos) {
        swapTiles(pos, emptyPos);
        emptyPos = pos;
        moveCount++;
    }

    public boolean isSolved() {
        for (int i = 0; i < tiles.length - 1; i++) if (tiles[i] != i + 1) return false;
        return tiles[tiles.length - 1] == 0;
    }

    public int[] getTiles()   { return tiles; }
    public int getSize()      { return size; }
    public int getEmptyPos()  { return emptyPos; }
    public int getMoveCount() { return moveCount; }
}
