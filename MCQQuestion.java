public class MCQQuestion extends Question {
    private String[] options; // 纯数组存储4个选项

    public MCQQuestion(String id, String subject, String prompt, String[] options, String correctAnswer, int points) {
        super(id, subject, prompt, correctAnswer.trim().toUpperCase(), points);
        this.options = options;
    }

    public String[] getOptions() {
        return options;
    }

    @Override
    public boolean checkAnswer(String userAnswer) {
        if (userAnswer == null) return false;
        return this.correctAnswer.equalsIgnoreCase(userAnswer.trim());
    }

    @Override
    public String getQuestionType() {
        return "MCQ";
    }

    @Override
    public String getFormattedOptions() {
        return "A. " + options[0] + "   |   B. " + options[1] + "\n"
                + "C. " + options[2] + "   |   D. " + options[3];
    }

    @Override
    public String toFileString() {
        String optStr = options[0] + ";" + options[1] + ";" + options[2] + ";" + options[3];
        return "MCQ|" + id + "|" + subject + "|" + points + "|" + prompt + "|" + optStr + "|" + correctAnswer;
    }
}