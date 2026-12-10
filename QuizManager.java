public class QuizManager {
    private static final int MAX_SIZE = 100;
    private Question[] questions = new Question[MAX_SIZE];
    private int questionCount = 0;

    private QuizAttempt[] attempts = new QuizAttempt[MAX_SIZE];
    private int attemptCount = 0;

    public QuizManager() {
        // 启动时从文件加载数据
        questionCount = FileHandler.loadQuestions(questions);
        attemptCount = FileHandler.loadAttempts(attempts);
    }

    public void addQuestion(Question q) throws InvalidQuestionFormatException {
        if (questionCount >= MAX_SIZE) {
            throw new InvalidQuestionFormatException("Question bank is full (Max 100).");
        }
        if (q.getId().isEmpty() || q.getPrompt().isEmpty() || q.getSubject().isEmpty()) {
            throw new InvalidQuestionFormatException("ID, Subject, and Question Prompt cannot be empty.");
        }
        if (q.getPoints() <= 0) {
            throw new InvalidQuestionFormatException("Points must be greater than 0.");
        }
        // 检查ID是否重复
        for (int i = 0; i < questionCount; i++) {
            if (questions[i].getId().equalsIgnoreCase(q.getId())) {
                throw new InvalidQuestionFormatException("Question ID '" + q.getId() + "' already exists.");
            }
        }
        questions[questionCount++] = q;
        FileHandler.saveQuestions(questions, questionCount);
    }

    public boolean deleteQuestion(String id) {
        int index = -1;
        for (int i = 0; i < questionCount; i++) {
            if (questions[i].getId().equalsIgnoreCase(id)) {
                index = i;
                break;
            }
        }
        if (index == -1) return false;

        // 数组元素左移覆盖删除
        for (int i = index; i < questionCount - 1; i++) {
            questions[i] = questions[i + 1];
        }
        questions[--questionCount] = null;
        FileHandler.saveQuestions(questions, questionCount);
        return true;
    }

    public Question[] getAllQuestions() {
        Question[] result = new Question[questionCount];
        for (int i = 0; i < questionCount; i++) {
            result[i] = questions[i];
        }
        return result;
    }

    public Question[] getQuestionsBySubject(String subject) throws EmptyQuizException {
        int matchCount = 0;
        for (int i = 0; i < questionCount; i++) {
            if (subject.equalsIgnoreCase("All") || questions[i].getSubject().equalsIgnoreCase(subject)) {
                matchCount++;
            }
        }
        if (matchCount == 0) {
            throw new EmptyQuizException("No questions found for subject: " + subject);
        }
        Question[] filtered = new Question[matchCount];
        int idx = 0;
        for (int i = 0; i < questionCount; i++) {
            if (subject.equalsIgnoreCase("All") || questions[i].getSubject().equalsIgnoreCase(subject)) {
                filtered[idx++] = questions[i];
            }
        }
        return filtered;
    }

    public void recordAttempt(QuizAttempt attempt) {
        if (attemptCount < MAX_SIZE) {
            attempts[attemptCount++] = attempt;
            FileHandler.saveAttempts(attempts, attemptCount);
        }
    }

    public QuizAttempt[] getAllAttempts() {
        QuizAttempt[] result = new QuizAttempt[attemptCount];
        for (int i = 0; i < attemptCount; i++) {
            result[i] = attempts[i];
        }
        return result;
    }
}