package guiBrainstorm;

import java.util.ArrayList;
import java.util.List;

import aiTools.AiWritingTool.ChatMessage;
import guiCreateLesson.ModelCreateLesson;

/**
 * <p> Title: ModelBrainstorm </p>
 *
 * <p> Description: State and rules for the Brainstorm page. It holds the conversation with the
 * AI interviewer and the list of takeaways the user is editing, and it turns the takeaways into
 * lesson text that satisfies {@link ModelCreateLesson}'s rules.</p>
 *
 * @version 1.00 2026-11-30 initial
 * @see ViewBrainstorm
 * @see ControllerBrainstorm
 */
public class ModelBrainstorm {

	/** The opening question the interviewer asks. */
	public static final String OPENING = "Hi! Let's surface the lessons from your project. "
			+ "What was the project, and what's one moment from it that still sticks with you?";

	/** The conversation so far. */
	protected static final List<ChatMessage> history = new ArrayList<>();

	/** The takeaways currently being edited. */
	protected static final List<String> takeaways = new ArrayList<>();

	/** Starts a fresh conversation containing only the opening question. */
	protected static void reset() {
		history.clear();
		takeaways.clear();
		history.add(new ChatMessage("model", OPENING));
	}

	/**
	 * @return true once the user has said at least one thing
	 */
	protected static boolean hasUserTurn() {
		for (ChatMessage m : history)
			if (m.role.equals("user"))
				return true;
		return false;
	}

	/**
	 * Joins the non-blank takeaways into lesson text, one "- " bullet per line.
	 *
	 * @return the lesson text
	 */
	protected static String composeLessonText() {
		StringBuilder sb = new StringBuilder();
		for (String t : takeaways) {
			String trimmed = t == null ? "" : t.trim();
			if (trimmed.isEmpty())
				continue;
			if (sb.length() > 0)
				sb.append("\n");
			sb.append("- ").append(trimmed);
		}
		return sb.toString();
	}

	/**
	 * Validates the composed lesson text with the same rules as the Create Lesson page.
	 *
	 * @return an empty string if valid, otherwise the error message
	 */
	protected static String validateComposedText() {
		return ModelCreateLesson.validateText(composeLessonText());
	}
}
