public class QuizAttempt {
    private String studentName;
    private String subject;
    private int score;
    private int totalPoints;
    private String timestamp;

    public QuizAttempt(String studentName, String subject, int score, int totalPoints, String timestamp) {
        this.studentName = studentName;
        this.subject = subject;
        this.score = score;
        this.totalPoints = totalPoints;
        this.timestamp = timestamp;
    }

    public String getStudentName() { return studentName; }
    public String getSubject() { return subject; }
    public int getScore() { return score; }
    public int getTotalPoints() { return totalPoints; }
    public String getTimestamp() { return timestamp; }

    public String toFileString() {
        return studentName + "|" + subject + "|" + score + "|" + totalPoints + "|" + timestamp;
    }
}
