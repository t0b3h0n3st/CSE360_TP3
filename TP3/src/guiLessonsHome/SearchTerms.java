package guiLessonsHome;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.ArrayList;

/**
 * <p>Title: SearchTerms</p>
 *
 * <p>Description: Generates lesson search terms using the Groq AI API.
 * A lesson title is submitted to the language model and the returned
 * JSON response is parsed into a list of search terms that can later
 * be stored in the database and used by the lesson search feature.</p>
 *
 * @author Ivan Salinas
 * @version 1.0
 */

public class SearchTerms{
	
	 private static final String GROQ_URL =
	            "https://api.groq.com/openai/v1/chat/completions";

	    private static final String GROQ_MODEL =
	            "openai/gpt-oss-120b";

	    private static final String API_KEY =
	            applicationMain.FoundationsMain.llmApiKey;
	
	private static final String SYSTEM_PROMPT =
	        "Generate exactly 10 search keywords that are either one word long or a phrase."
	        + "ensure these search terms are related to the lesson's text and title which I have provided. "
	        + "Include synonyms and related concepts. "
	        + "Return ONLY a JSON array.";

	
	/**
	 * Generates search terms for a lesson title using the Groq AI API.
	 *
	 * @param title the title of the lesson
	 * @return a list of generated search terms
	 * @throws Exception if an error occurs while communicating with the API
	 *         or processing the response
	 */
	    public List<String> generateTerms(String title, String lessonText) throws Exception {
	        String prompt = "Lesson Title: " + title + ". Lesson Text: " + lessonText;


	        String response = callAI(prompt);
	        
	        String content = extractAssistantMessage(response);

	        return parseJsonStringArray(content);
	    }

	    /**
	     * Sends a request to the Groq API and returns the raw JSON response.
	     *
	     * @param prompt the user prompt supplied to the model
	     * @return the raw JSON response from the API
	     * @throws Exception if the request cannot be sent or the response
	     *         cannot be received
	     */
	    
	    private String callAI(String prompt) throws Exception {

	    	String body =
	                "{"
	                + "\"model\":\"" + GROQ_MODEL + "\","
	                + "\"messages\":["
	                + "{"
	                + "\"role\":\"system\","
	                + "\"content\":\"" + escapeJson(SYSTEM_PROMPT) + "\""
	                + "},"
	                + "{"
	                + "\"role\":\"user\","
	                + "\"content\":\"" + escapeJson(prompt) + "\""
	                + "}"
	                + "]"
	                + "}";

	        HttpClient client =
	                HttpClient.newHttpClient();

	        HttpRequest request =
	                HttpRequest.newBuilder()
	                        .uri(URI.create(GROQ_URL))
	                        .header("Content-Type", "application/json")
	                        .header("Authorization",
	                                "Bearer " + API_KEY)
	                        .POST(HttpRequest.BodyPublishers.ofString(body))
	                        .build();

	        HttpResponse<String> response =
	                client.send(
	                        request,
	                        HttpResponse.BodyHandlers.ofString());

	        return response.body();
	    }
	    
	    /**
	     * Extracts the assistant's response content from the JSON response
	     * returned by the Groq API.
	     *
	     * @param json the raw JSON response
	     * @return the extracted assistant message, or an empty string if
	     *         no content field is found
	     */
	    private String extractAssistantMessage(String json) {

	        int msgIdx = json.indexOf("\"message\"");

	        int searchFrom = msgIdx >= 0 ? msgIdx : 0;

	        int contentIdx = json.indexOf("\"content\"", searchFrom);

	        if (contentIdx < 0) {
	            return "";
	        }
	        int colon =
	                json.indexOf(':', contentIdx);

	        if (colon < 0) {
	            return "";
	        }
	            
	        int start =
	                json.indexOf('"', colon + 1);

	        if (start < 0) {
	            return "";
	        }
	            
	        StringBuilder out = new StringBuilder();

	        boolean escape = false;

	        for (int i = start + 1; i < json.length(); i++) {

	            char c = json.charAt(i);

	            if (escape) {

	                switch (c) {

	                case 'n':
	                    out.append('\n');
	                    break;

	                case 't':
	                    out.append('\t');
	                    break;

	                case '"':
	                    out.append('"');
	                    break;

	                case '\\':
	                    out.append('\\');
	                    break;

	                default:
	                    out.append(c);
	                }

	                escape = false;
	            }
	            else if (c == '\\') {
	                escape = true;
	            }
	            else if (c == '"') {
	                return out.toString();
	            }
	            else {
	                out.append(c);
	            }
	        }

	        return out.toString();
	    }

	    
	    /**
	     * Parses a JSON array of strings into a Java List of strings.
	     *
	     * @param text the JSON array returned by the model
	     * @return a list containing the parsed search terms
	     */
	    private List<String> parseJsonStringArray(String text) {

	        List<String> terms =
	                new ArrayList<>();

	        if (text == null)
	            return terms;

	        int open =
	                text.indexOf('[');

	        int close =
	                text.lastIndexOf(']');

	        if (open < 0 || close < 0)
	            return terms;

	        String content =
	                text.substring(open + 1,
	                        close);

	        boolean inString = false;

	        StringBuilder current =
	                new StringBuilder();

	        for (int i = 0;
	             i < content.length();
	             i++) {

	            char c =
	                    content.charAt(i);

	            if (c == '"') {

	                if (inString) {

	                    terms.add(
	                            current.toString());

	                    current.setLength(0);
	                }

	                inString = !inString;
	            }
	            else if (inString) {

	                current.append(c);
	            }
	        }

	        return terms;
	    }
	    
	    
	    /**
	     * Escapes special characters so text can be safely placed into
	     * a JSON request body.
	     *
	     * @param text the text to escape
	     * @return the escaped text
	     */
	    private String escapeJson(String text) {

	        if (text == null)
	            return "";

	        return text
	                .replace("\\", "\\\\")
	                .replace("\"", "\\\"")
	                .replace("\n", "\\n")
	                .replace("\r", "\\r");
	    }
	    
	
}