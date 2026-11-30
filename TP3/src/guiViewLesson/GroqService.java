
package guiViewLesson;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GroqService {

    private static final String API_KEY =
            System.getenv("GROQ_API_KEY");

    /**
     * Uses the Groq API to generate a clearer version of the provided
     * lesson-learned text while preserving its original meaning.
     *
     * The method validates the input and API key, sends the lesson text
     * to Groq, handles temporary service failures and timeouts, and
     * returns either the refined lesson text or an error message.
     *
     * This functionality is to be validated through manual testing of
     * the AI refinement workflow, including successful refinement,
     * applying or canceling a suggestion, saving the refined lesson,
     * and handling API errors.
     *
     * @param originalText the original lesson text to be refined
     * @return the AI-refined lesson text, an empty string for blank input,
     *         or an error message if the Groq request fails
     */
    public static String refineLessonWithAI(String originalText) {

        // Do not send a request if there is no lesson text.
        if (originalText == null || originalText.isBlank()) {
            return "";
        }

        // Make sure the Groq API key is available.
        if (API_KEY == null || API_KEY.isBlank()) {
            return "ERROR: Groq API key is not configured.";
        }

        // Ask AI to improve the lesson while keeping its meaning.
        String prompt =
                "Rewrite the following lesson learned so it is clearer and easier "
                + "to understand. Keep the original meaning. "
                + "Return only the revised lesson text.\n\n"
                + originalText;

        // Build the JSON request body.
        String requestBody =
                "{"
                + "\"model\":\"openai/gpt-oss-120b\","
                + "\"reasoning_effort\":\"low\","
                + "\"include_reasoning\":false,"
                + "\"messages\":[{"
                + "\"role\":\"user\","
                + "\"content\":\"" + escapeJson(prompt) + "\""
                + "}]"
                + "}";

        // Build the Groq API request.
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        "https://api.groq.com/openai/v1/chat/completions"))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        try {
            HttpClient client = HttpClient.newHttpClient();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            System.out.println("Groq status: " + response.statusCode());

            // If Groq is temporarily unavailable,
            // wait two seconds and try one more time.
            if (response.statusCode() == 503) {

                System.out.println(
                        "Groq unavailable. Retrying in 2 seconds...");

                Thread.sleep(2000);

                response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString());

                System.out.println(
                        "Groq retry status: " + response.statusCode());
            }

            // Successful request.
            if (response.statusCode() == 200) {
                return extractGroqText(response.body());
            }

            // Groq is still unavailable after the retry.
            if (response.statusCode() == 503) {
                return "ERROR: Groq is temporarily unavailable. "
                        + "Please try again later.";
            }

            // Handle rate limits.
            if (response.statusCode() == 429) {
                return "ERROR: Groq rate limit reached. "
                        + "Please try again later.";
            }

            // Handle other HTTP errors.
            return "ERROR: Groq request failed with status "
                    + response.statusCode() + ".";

        } catch (java.net.http.HttpTimeoutException e) {

            return "ERROR: Groq request timed out. Please try again.";

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            return "ERROR: Groq request was interrupted.";

        } catch (Exception e) {

            return "ERROR: " + e.getMessage();
        }
    }

    /**
     * Escapes special characters so the lesson text can safely
     * be included in the JSON request.
     */
    private static String escapeJson(String text) {

        StringBuilder escaped = new StringBuilder();

        for (char c : text.toCharArray()) {
            switch (c) {
                case '\\': escaped.append("\\\\"); break;
                case '"': escaped.append("\\\""); break;
                case '\n': escaped.append("\\n"); break;
                case '\r': escaped.append("\\r"); break;
                case '\t': escaped.append("\\t"); break;
                case '\b': escaped.append("\\b"); break;
                case '\f': escaped.append("\\f"); break;
                default:
                    if (c < 32) {
                        escaped.append(String.format("\\u%04x", (int) c));
                    } else {
                        escaped.append(c);
                    }
            }
        }

        return escaped.toString();
    }

    /**
     * Extracts the generated lesson text from the Groq response.
     */
    private static String extractGroqText(String responseBody) {

        Pattern pattern = Pattern.compile(
                "\"content\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

        Matcher matcher = pattern.matcher(responseBody);

        if (!matcher.find()) {
            return "ERROR: Could not read Groq response.";
        }

        String text;

        try {
            text = ("\"" + matcher.group(1) + "\"")
                    .substring(1, matcher.group(1).length() + 1);

            // Decode escaped JSON characters.
            Pattern escapePattern = Pattern.compile(
                    "\\\\(u[0-9a-fA-F]{4}|[\"\\\\/bfnrt])");

            Matcher escapeMatcher = escapePattern.matcher(text);
            StringBuilder decoded = new StringBuilder();

            while (escapeMatcher.find()) {
                String value = escapeMatcher.group(1);
                String replacement;

                switch (value) {
                    case "n": replacement = "\n"; break;
                    case "r": replacement = "\r"; break;
                    case "t": replacement = "\t"; break;
                    case "b": replacement = "\b"; break;
                    case "f": replacement = "\f"; break;
                    default:
                        replacement = value.startsWith("u")
                                ? String.valueOf((char) Integer.parseInt(
                                        value.substring(1), 16))
                                : value;
                }

                escapeMatcher.appendReplacement(decoded,
                        Matcher.quoteReplacement(replacement));
            }

            escapeMatcher.appendTail(decoded);
            text = decoded.toString().trim();

        } catch (Exception e) {
            return "ERROR: Could not read Groq response.";
        }

        if (text.isBlank()) {
            return "ERROR: Groq returned an empty suggestion.";
        }

        return text;
    }
}
