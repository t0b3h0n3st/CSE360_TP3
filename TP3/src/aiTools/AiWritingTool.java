package aiTools;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * <p> Title: AiWritingTool </p>
 *
 * <p> Description: The AI writing tools for TP3, ported from LessonShare's
 * {@code BrainstormService}. All tools call the Groq (OpenAI-compatible) chat completions
 * endpoint using the API key that {@link applicationMain.FoundationsMain} loads from
 * {@code config.properties}. The class has no JavaFX dependencies so it can be called from
 * any controller; use {@link AIUi#runAsync} to keep calls off the JavaFX thread.</p>
 *
 * <p> Tools:</p>
 * <ul>
 * <li>{@link #chat(List)} - interviewer that draws a lesson out of the user (Brainstorm)</li>
 * <li>{@link #extractTakeaways(List)} - turns a brainstorm conversation into lessons</li>
 * <li>{@link #coachEntry(String, String)} - writing-coach feedback on a draft lesson</li>
 * <li>{@link #summarizeLesson(String, String)} - one-sentence summary of a lesson</li>
 * <li>{@link #suggestKeywords(String)} - alternative search keywords for a query</li>
 * </ul>
 *
 * @version 1.00 2026-11-30 initial port from LessonShare
 */
public class AiWritingTool {

	private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";
	private static final String GROQ_MODEL = "openai/gpt-oss-120b";

	/** Lesson text in TP3 is capped at 255 characters, so extracted lessons must fit. */
	public static final int MAX_LESSON_TEXT = 255;

	private static final String CHAT_SYSTEM_PROMPT = "You are a rigorous interviewer helping a user document a high-quality lesson "
			+ "learned from a real project experience. Your goal is to extract entries "
			+ "specific and honest enough to serve as training data for a future AI model. "
			+ "Ask exactly one focused question per reply. Push past surface-level answers: "
			+ "ask what specifically went wrong (not just that something did), what assumption "
			+ "turned out to be false, what the user would do differently and why, or what "
			+ "they now believe that they did not believe before. If an answer is vague, "
			+ "press for a concrete example or a specific moment. Never lecture, summarize, "
			+ "or offer advice. Keep replies to 2-3 sentences. Do not list takeaways unless "
			+ "explicitly asked.";

	private static final String COACH_SYSTEM_PROMPT = "You are a writing coach reviewing a 'lesson learned' post. "
			+ "Give 3-4 specific, actionable bullet points of feedback. "
			+ "Focus on: clarity of the lesson, specificity of details, "
			+ "what would make it more valuable to readers, and any missing context. "
			+ "Be direct and constructive. Start each bullet with a dash (-).";

	private static final String EXTRACT_SYSTEM_PROMPT = "Based on the conversation that follows, extract 3 or 4 distinct "
			+ "lessons learned. Requirements: each lesson must be specific to what was "
			+ "actually described (no generic advice that could apply to any project), "
			+ "written in the user's voice and first person where natural, and actionable "
			+ "enough that someone else could apply it. Prioritize lessons about false "
			+ "assumptions, specific decisions that backfired, and concrete things the user "
			+ "would do differently. Discard anything vague or obvious. "
			+ "Keep each lesson to one short sentence, and keep ALL lessons combined under "
			+ (MAX_LESSON_TEXT - 25) + " characters in total. "
			+ "Return ONLY a JSON array of strings, with no surrounding prose, no markdown "
			+ "fences, no keys. Example: [\"First lesson.\", \"Second lesson.\"]";

	private static final String KEYWORD_SYSTEM_PROMPT = "Suggest exactly 3 alternative search keywords or short phrases that would "
			+ "help find relevant lessons learned entries related to the user's query. "
			+ "Return ONLY a JSON array of 3 strings, no prose, no markdown fences. "
			+ "Example: [\"keyword one\", \"keyword two\", \"keyword three\"]";

	private static final String SUMMARY_SYSTEM_PROMPT = "Summarize this lesson learned in exactly one sentence. "
			+ "Be specific to what this lesson actually says - no generic advice. "
			+ "Return only the sentence, no preamble.";

	// === Public API ==========================================================================

	/**
	 * @return true when a Groq API key was found in {@code config.properties}
	 */
	public static boolean isConfigured() {
		String key = applicationMain.FoundationsMain.llmApiKey;
		return key != null && !key.isBlank();
	}

	/**
	 * Sends the brainstorm conversation so far and returns the interviewer's next question.
	 *
	 * @param history the conversation so far (roles "user" and "model")
	 * @return the assistant's reply
	 * @throws Exception on network or API errors
	 */
	public static String chat(List<ChatMessage> history) throws Exception {
		return extractAssistantMessage(postToGroq(buildRequestBody(history, CHAT_SYSTEM_PROMPT)));
	}

	/**
	 * Extracts a handful of short lessons from a brainstorm conversation.
	 *
	 * @param history the conversation so far
	 * @return the extracted lessons (possibly empty if the model returned nothing parseable)
	 * @throws Exception on network or API errors
	 */
	public static List<String> extractTakeaways(List<ChatMessage> history) throws Exception {
		String text = extractAssistantMessage(postToGroq(buildRequestBody(history, EXTRACT_SYSTEM_PROMPT)));
		return parseJsonStringArray(text);
	}

	/**
	 * Gives writing-coach feedback on a draft lesson.
	 *
	 * @param title the draft title
	 * @param body the draft lesson text
	 * @return 3-4 bullet points of feedback
	 * @throws Exception on network or API errors
	 */
	public static String coachEntry(String title, String body) throws Exception {
		List<ChatMessage> msgs = new ArrayList<>();
		msgs.add(new ChatMessage("user", "Title: " + title + "\n\nLesson:\n" + body));
		return extractAssistantMessage(postToGroq(buildRequestBody(msgs, COACH_SYSTEM_PROMPT)));
	}

	/**
	 * Summarizes a lesson in one sentence.
	 *
	 * @param title the lesson title
	 * @param body the lesson text
	 * @return a one-sentence summary
	 * @throws Exception on network or API errors
	 */
	public static String summarizeLesson(String title, String body) throws Exception {
		List<ChatMessage> msgs = new ArrayList<>();
		msgs.add(new ChatMessage("user", "Title: " + title + "\n\nBody: " + body));
		return extractAssistantMessage(postToGroq(buildRequestBody(msgs, SUMMARY_SYSTEM_PROMPT))).trim();
	}

	/**
	 * Suggests three alternative search keywords for a query.
	 *
	 * @param query what the user typed into the search box
	 * @return up to three keyword suggestions
	 * @throws Exception on network or API errors
	 */
	public static List<String> suggestKeywords(String query) throws Exception {
		List<ChatMessage> msgs = new ArrayList<>();
		msgs.add(new ChatMessage("user", query));
		return parseJsonStringArray(extractAssistantMessage(postToGroq(buildRequestBody(msgs, KEYWORD_SYSTEM_PROMPT))));
	}

	// === HTTP plumbing =======================================================================

	private static String postToGroq(String body) throws Exception {
		if (!isConfigured())
			throw new IllegalStateException("No Groq API key found. Add groq.api.key to config.properties.");
		HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(GROQ_URL)).timeout(Duration.ofSeconds(60))
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer " + applicationMain.FoundationsMain.llmApiKey)
				.POST(HttpRequest.BodyPublishers.ofString(body)).build();
		HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
		if (resp.statusCode() != 200) {
			throw new RuntimeException("Groq API error " + resp.statusCode() + ": " + truncate(resp.body(), 300));
		}
		return resp.body();
	}

	private static String truncate(String s, int n) {
		if (s == null)
			return "";
		return s.length() <= n ? s : s.substring(0, n) + "...";
	}

	// === Request construction ================================================================

	private static String buildRequestBody(List<ChatMessage> history, String systemPrompt) {
		StringBuilder sb = new StringBuilder();
		sb.append("{");
		sb.append("\"model\":\"").append(GROQ_MODEL).append("\",");
		sb.append("\"temperature\":0.7,");
		// gpt-oss spends part of the budget on reasoning, so leave headroom for the answer
		sb.append("\"max_tokens\":2048,");
		sb.append("\"reasoning_effort\":\"low\",");
		sb.append("\"messages\":[");
		sb.append("{\"role\":\"system\",\"content\":\"").append(escapeJson(systemPrompt)).append("\"}");
		for (ChatMessage m : history) {
			// Groq uses "assistant" rather than "model"
			String role = m.role.equals("model") ? "assistant" : m.role;
			sb.append(",{\"role\":\"").append(role).append("\",\"content\":\"").append(escapeJson(m.text))
					.append("\"}");
		}
		sb.append("]}");
		return sb.toString();
	}

	// === Response parsing (no JSON library needed) ===========================================

	// Pulls the assistant's content out of an OpenAI-style response: the first "content"
	// field after the "message" field.
	private static String extractAssistantMessage(String json) {
		int msgIdx = json.indexOf("\"message\"");
		int contentIdx = json.indexOf("\"content\"", msgIdx >= 0 ? msgIdx : 0);
		if (contentIdx < 0)
			return "";
		int colon = json.indexOf(':', contentIdx);
		if (colon < 0)
			return "";
		int p = colon + 1;
		while (p < json.length() && Character.isWhitespace(json.charAt(p)))
			p++;
		// "content": null  -> nothing to read
		if (p >= json.length() || json.charAt(p) != '"')
			return "";
		StringBuilder out = new StringBuilder();
		boolean escape = false;
		for (int i = p + 1; i < json.length(); i++) {
			char c = json.charAt(i);
			if (escape) {
				switch (c) {
				case 'n': out.append('\n'); break;
				case 't': out.append('\t'); break;
				case 'r': out.append('\r'); break;
				case '"': out.append('"'); break;
				case '\\': out.append('\\'); break;
				case '/': out.append('/'); break;
				case 'u':
					if (i + 4 < json.length()) {
						try {
							out.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16));
							i += 4;
						} catch (NumberFormatException e) {
							out.append(c);
						}
					}
					break;
				default: out.append(c);
				}
				escape = false;
			} else if (c == '\\') {
				escape = true;
			} else if (c == '"') {
				return out.toString();
			} else {
				out.append(c);
			}
		}
		return out.toString();
	}

	// Parses a JSON array of strings, tolerating markdown fences around it.
	static List<String> parseJsonStringArray(String text) {
		List<String> out = new ArrayList<>();
		if (text == null)
			return out;
		String s = text.trim();
		if (s.startsWith("```")) {
			int firstNewline = s.indexOf('\n');
			if (firstNewline >= 0)
				s = s.substring(firstNewline + 1);
			if (s.endsWith("```"))
				s = s.substring(0, s.length() - 3);
			s = s.trim();
		}
		int open = s.indexOf('[');
		int close = s.lastIndexOf(']');
		if (open < 0 || close < 0 || close <= open)
			return out;
		s = s.substring(open + 1, close);
		StringBuilder current = new StringBuilder();
		boolean inString = false;
		boolean escape = false;
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (escape) {
				switch (c) {
				case 'n': current.append('\n'); break;
				case 't': current.append('\t'); break;
				case '"': current.append('"'); break;
				case '\\': current.append('\\'); break;
				default: current.append(c);
				}
				escape = false;
			} else if (c == '\\') {
				escape = true;
			} else if (c == '"') {
				if (inString) {
					out.add(current.toString());
					current.setLength(0);
					inString = false;
				} else {
					inString = true;
				}
			} else if (inString) {
				current.append(c);
			}
		}
		return out;
	}

	private static String escapeJson(String s) {
		if (s == null)
			return "";
		StringBuilder sb = new StringBuilder(s.length() + 16);
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			switch (c) {
			case '"': sb.append("\\\""); break;
			case '\\': sb.append("\\\\"); break;
			case '\n': sb.append("\\n"); break;
			case '\r': sb.append("\\r"); break;
			case '\t': sb.append("\\t"); break;
			case '\b': sb.append("\\b"); break;
			case '\f': sb.append("\\f"); break;
			default:
				if (c < 0x20)
					sb.append(String.format("\\u%04x", (int) c));
				else
					sb.append(c);
			}
		}
		return sb.toString();
	}

	// === Chat history type ===================================================================

	/** One turn of a brainstorm conversation. */
	public static class ChatMessage {
		/** "user" or "model" (translated to "assistant" before sending). */
		public String role;
		/** The message text. */
		public String text;

		/**
		 * @param role "user" or "model"
		 * @param text the message text
		 */
		public ChatMessage(String role, String text) {
			this.role = role;
			this.text = text;
		}
	}
}
