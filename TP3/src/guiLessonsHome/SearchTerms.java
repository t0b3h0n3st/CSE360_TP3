package guiLessonsHome;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.ArrayList;


public class SearchTerms{
	
	 private static final String GROQ_URL =
	            "https://api.groq.com/openai/v1/chat/completions";

	    private static final String GROQ_MODEL =
	            "openai/gpt-oss-120b";

	    private static final String API_KEY =
	            applicationMain.FoundationsMain.llmApiKey;
	
	private static final String SYSTEM_PROMPT =
	        "Generate exactly 10 search keywords or short phrases "
	        + "related to the lesson. "
	        + "Include synonyms and related concepts. "
	        + "Return ONLY a JSON array.";

	
	//
	    public List<String> generateTerms( String title) throws Exception {
	        String prompt = "Lesson Title: " + title;


	        String response = callAI(prompt);
	        
	        String content = extractAssistantMessage(response);

	        return parseJsonStringArray(content);
	    }

	    //
	    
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
	    
	    //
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

	    
	    //
	    private List<String> parseJsonStringArray(
	            String text) {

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
	    
	    
	    //
	    private String escapeJson(
	            String text) {

	        if (text == null)
	            return "";

	        return text
	                .replace("\\", "\\\\")
	                .replace("\"", "\\\"")
	                .replace("\n", "\\n")
	                .replace("\r", "\\r");
	    }
	    
	
}