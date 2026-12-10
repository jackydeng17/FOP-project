public abstract class Question {
    protected String id;
    protected String subject;
    protected String prompt;
    protected String correctAnswer;
    protected int points;

    public Question(String id, String subject, String prompt, String correctAnswer, int points) {
        this.id = id;
        this.subject = subject;
        this.prompt = prompt;
        this.correctAnswer = correctAnswer;
        this.points = points;
    }

    // 多态抽象方法：由子类重写
    public abstract boolean checkAnswer(String userAnswer);
    public abstract String getQuestionType();
    public abstract String toFileString();
    public abstract String getFormattedOptions();

    public String getId() { return id; }
    public String getSubject() { return subject; }
    public String getPrompt() { return prompt; }
    public String getCorrectAnswer() { return correctAnswer; }
    public int getPoints() { return points; }
}