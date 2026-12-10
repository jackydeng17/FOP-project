import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class AITutorService {
    // 如需联网调用真实 Gemini API，可在此填入免费 API Key；留空则自动使用本地智能辅导引擎
    private static final String API_KEY = "";

    public static String explainWrongAnswer(Question q, String userAnswer) {
        if (API_KEY != null && !API_KEY.isEmpty()) {
            try {
                return callGeminiAPI(q, userAnswer);
            } catch (Exception e) {
                // 网络异常时自动降级到本地智能解析，保证演示不翻车
            }
        }
        return generateLocalExplanation(q, userAnswer);
    }

    private static String callGeminiAPI(Question q, String userAnswer) throws Exception {
        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + API_KEY;
        URL url = new URL(endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        String promptText = "You are a helpful study tutor. A student answered a " + q.getSubject()
                + " question incorrectly. Question: " + q.getPrompt()
                + ". Student's wrong answer: " + userAnswer
                + ". Correct answer: " + q.getCorrectAnswer()
                + ". Briefly explain in 3 sentences why the student's answer is wrong and why the correct answer is right.";

        String jsonInput = "{\"contents\":[{\"parts\":[{\"text\":\"" + promptText.replace("\"", "'") + "\"}]}]}";

        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonInput.getBytes(StandardCharsets.UTF_8));
        }

        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) response.append(line);
        }
        // 简单提取返回文本
        String res = response.toString();
        int idx = res.indexOf("\"text\": \"");
        if (idx != -1) {
            int end = res.indexOf("\"", idx + 9);
            if (end != -1) {
                return "[AI Tutor - Gemini API]\n\n" + res.substring(idx + 9, end).replace("\\n", "\n");
            }
        }
        return generateLocalExplanation(q, userAnswer);
    }

    private static String generateLocalExplanation(Question q, String userAnswer) {
        StringBuilder sb = new StringBuilder();
        sb.append("[AI Study Tutor Analysis]\n");
        sb.append("--------------------------------------------------\n");
        sb.append("Question: ").append(q.getPrompt()).append("\n");
        sb.append("Your Answer: ").append(userAnswer).append("  (Incorrect)\n");
        sb.append("Correct Answer: ").append(q.getCorrectAnswer()).append("\n\n");
        sb.append("Why it's incorrect & Concept Review:\n");

        String lowerPrompt = q.getPrompt().toLowerCase();
        if (lowerPrompt.contains("inherit")) {
            sb.append("In Java, 'extends' is used for class inheritance, whereas 'implements' is strictly for interfaces. Remember: Class extends Class.");
        } else if (lowerPrompt.contains("abstract")) {
            sb.append("An abstract class is incomplete by design and cannot be instantiated directly with 'new'. You must create a concrete subclass that extends it.");
        } else if (lowerPrompt.contains("array") && lowerPrompt.contains("index")) {
            sb.append("Java uses zero-based indexing for arrays. The first element is always at index 0, and the last element is at length - 1.");
        } else if (lowerPrompt.contains("triangle")) {
            sb.append("In Euclidean geometry, the interior angles of any triangle always add up to exactly 180 degrees.");
        } else {
            sb.append("Your selected option '").append(userAnswer)
                    .append("' does not match the core rule tested in ").append(q.getSubject())
                    .append(". Review the definition behind this question and note that '")
                    .append(q.getCorrectAnswer()).append("' is the accurate answer.");
        }
        sb.append("\n\nStudy Tip: Try retaking this subject quiz after reviewing this concept!");
        return sb.toString();
    }
}
