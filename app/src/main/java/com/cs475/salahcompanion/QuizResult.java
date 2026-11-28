package com.cs475.salahcompanion;

public class QuizResult {
    private final int id;
    private final String date;
    private final int score;
    private final int total;
    private final int xpEarned;

    public QuizResult(int id, String date, int score, int total, int xpEarned) {
        this.id = id;
        this.date = date;
        this.score = score;
        this.total = total;
        this.xpEarned = xpEarned;
    }

    public int getId() { return id; }
    public String getDate() { return date; }
    public int getScore() { return score; }
    public int getTotal() { return total; }
    public int getXpEarned() { return xpEarned; }
}
