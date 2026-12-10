import java.io.*;

public class FileHandler {
    private static final String QUESTIONS_FILE = "questions.txt";
    private static final String RESULTS_FILE = "results.txt";

    public static int loadQuestions(Question[] questions) {
        File file = new File(QUESTIONS_FILE);
        if (!file.exists()) {
            seedDefaultQuestions(); // 首次运行自动生成默认题库
        }

        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(QUESTIONS_FILE))) {
            String line;
            while ((line = br.readLine()) != null && count < questions.length) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 7) continue;

                String type = parts[0];
                String id = parts[1];
                String subject = parts[2];
                int points = Integer.parseInt(parts[3]);
                String prompt = parts[4];
                String optField = parts[5];
                String answer = parts[6];

                if (type.equals("MCQ")) {
                    String[] opts = optField.split(";");
                    questions[count++] = new MCQQuestion(id, subject, prompt, opts, answer, points);
                } else if (type.equals("TF")) {
                    questions[count++] = new TrueFalseQuestion(id, subject, prompt, answer, points);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading questions: " + e.getMessage());
        }
        return count;
    }

    public static void saveQuestions(Question[] questions, int count) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(QUESTIONS_FILE))) {
            for (int i = 0; i < count; i++) {
                bw.write(questions[i].toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving questions: " + e.getMessage());
        }
    }

    public static int loadAttempts(QuizAttempt[] attempts) {
        File file = new File(RESULTS_FILE);
        if (!file.exists()) return 0;

        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(RESULTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null && count < attempts.length) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 5) continue;
                attempts[count++] = new QuizAttempt(
                        parts[0], parts[1],
                        Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[3]),
                        parts[4]
                );
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading attempts: " + e.getMessage());
        }
        return count;
    }

    public static void saveAttempts(QuizAttempt[] attempts, int count) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RESULTS_FILE))) {
            for (int i = 0; i < count; i++) {
                bw.write(attempts[i].toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving attempts: " + e.getMessage());
        }
    }

    private static void seedDefaultQuestions() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(QUESTIONS_FILE))) {
            bw.write("MCQ|Q01|Java|10|Which keyword is used to inherit a class in Java?|implements;extends;inherits;super|B\n");
            bw.write("TF|Q02|Java|5|An abstract class in Java can be instantiated directly using 'new'.|NONE|False\n");
            bw.write("MCQ|Q03|Java|10|What is the index of the first element in a Java array?|1;-1;0;null|C\n");
            bw.write("TF|Q04|Math|5|The sum of angles in a triangle is 180 degrees.|NONE|True\n");
        } catch (IOException e) {
            System.out.println("Error seeding file: " + e.getMessage());
        }
    }
}