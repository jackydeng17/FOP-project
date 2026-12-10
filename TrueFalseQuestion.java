public class TrueFalseQuestion extends Question {
    public TrueFalseQuestion(String id, String subject, String prompt, String correctAnswer, int points) {
        super(id, subject, prompt, correctAnswer.trim(), points);
    }

    @Override
    public boolean checkAnswer(String userAnswer) {
        if (userAnswer == null) return false;
        return this.correctAnswer.equalsIgnoreCase(userAnswer.trim());
    }

    @Override
    public String getQuestionType() {
        return "TF";
    }

    @Override
    public String getFormattedOptions() {
        return "[True / False]";
    }

    @Override
    public String toFileString() {
        return "TF|" + id + "|" + subject + "|" + points + "|" + prompt + "|NONE|" + correctAnswer;
    }
}