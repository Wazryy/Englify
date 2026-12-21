package components;

import java.sql.Timestamp;

public class UserProgress {
    private int id;
    private int userId;
    private int lessonId;
    private String lessonTitle;
    private int score;
    private int total;
    private boolean completed;
    private Timestamp completedAt;

    public UserProgress() {
    }

    public UserProgress(int id, int userId, int lessonId, String lessonTitle,
            int score, int total, boolean completed, Timestamp completedAt) {
        this.id = id;
        this.userId = userId;
        this.lessonId = lessonId;
        this.lessonTitle = lessonTitle;
        this.score = score;
        this.total = total;
        this.completed = completed;
        this.completedAt = completedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getLessonId() {
        return lessonId;
    }

    public void setLessonId(int lessonId) {
        this.lessonId = lessonId;
    }

    public String getLessonTitle() {
        return lessonTitle;
    }

    public void setLessonTitle(String lessonTitle) {
        this.lessonTitle = lessonTitle;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public Timestamp getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Timestamp completedAt) {
        this.completedAt = completedAt;
    }

    public int getAccuracyPercent() {
        return total > 0 ? (score * 100 / total) : 0;
    }
}
