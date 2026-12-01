package guiBrainstorm;

import java.util.List;
import java.util.Optional;

import aiTools.AiUI;
import aiTools.AiWritingTool;
import aiTools.AiWritingTool.ChatMessage;
import database.Database;
import entityClasses.LessonsLearned;
import guiCreateLesson.ModelCreateLesson;
import guiCreateLesson.ViewCreateLesson;
import guiLessonsHome.ViewLessonsHome;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.paint.Color;

/**
 * <p> Title: ControllerBrainstorm </p>
 *
 * <p> Description: The controller for the AI Brainstorm page. It sends the user's replies to the
 * AI interviewer, asks the AI to extract lessons from the conversation, keeps the editable
 * takeaway list in step with the widgets, and saves the final result as a
 * {@link LessonsLearned} through the {@link Database}. AI calls run on a background thread via
 * {@link AIUi#runAsync} so the window never freezes.</p>
 *
 * @version 1.00 2026-11-30 initial port from LessonShare
 * @see ViewBrainstorm
 * @see ModelBrainstorm
 */
public class ControllerBrainstorm {

	private static Database database = applicationMain.FoundationsMain.database;

	/** Resets the model and widgets for a new conversation and shows the chat phase. */
	protected static void startConversation() {
		ModelBrainstorm.reset();
		ViewBrainstorm.chatContainer.getChildren().clear();
		ViewBrainstorm.addBubble(ModelBrainstorm.OPENING, false);
		ViewBrainstorm.inputText.clear();
		ViewBrainstorm.lessonTitle.clear();
		ViewBrainstorm.errorLabel.setText("");
		ViewBrainstorm.category.setValue(entityClasses.Category.General);
		setBusy(false, "");
		showChatPhase();
	}

	/** Shows the chat phase. */
	protected static void showChatPhase() {
		ViewBrainstorm.setReviewPhaseVisible(false);
		ViewBrainstorm.setChatPhaseVisible(true);
	}

	private static void showReviewPhase() {
		ViewBrainstorm.setChatPhaseVisible(false);
		ViewBrainstorm.setReviewPhaseVisible(true);
		ViewBrainstorm.errorLabel.setText("");
		renderTakeaways();
	}

	private static void setBusy(boolean busy, String status) {
		ViewBrainstorm.inputText.setDisable(busy);
		ViewBrainstorm.sendButton.setDisable(busy);
		ViewBrainstorm.extractButton.setDisable(busy);
		ViewBrainstorm.statusLabel.setText(status);
	}

	// ---- chat ----

	/** Handles the Send button: shows the user's message and asks the AI for its next question. */
	protected static void sendMessage() {
		String txt = ViewBrainstorm.inputText.getText().trim();
		if (txt.isEmpty())
			return;
		if (!AiWritingTool.isConfigured()) {
			AiUI.showNotConfigured();
			return;
		}
		ViewBrainstorm.inputText.clear();
		ViewBrainstorm.addBubble(txt, true);
		ModelBrainstorm.history.add(new ChatMessage("user", txt));
		setBusy(true, "Thinking...");

		// copy so the background thread does not race with later edits to the history
		List<ChatMessage> snapshot = List.copyOf(ModelBrainstorm.history);
		AiUI.runAsync(() -> AiWritingTool.chat(snapshot), reply -> {
			String text = (reply == null || reply.isBlank()) ? "(no reply)" : reply;
			ViewBrainstorm.addBubble(text, false);
			ModelBrainstorm.history.add(new ChatMessage("model", text));
			setBusy(false, "");
		}, ex -> setBusy(false, "Could not reach the AI: " + ex.getMessage()));
	}

	/** Handles the Create lessons button: asks the AI to extract lessons from the conversation. */
	protected static void extract() {
		if (!AiWritingTool.isConfigured()) {
			AiUI.showNotConfigured();
			return;
		}
		if (!ModelBrainstorm.hasUserTurn()) {
			ViewBrainstorm.statusLabel.setText("Tell the AI about your project first.");
			return;
		}
		setBusy(true, "Extracting lessons...");
		List<ChatMessage> snapshot = List.copyOf(ModelBrainstorm.history);
		AiUI.runAsync(() -> AiWritingTool.extractTakeaways(snapshot), list -> {
			setBusy(false, "");
			ModelBrainstorm.takeaways.clear();
			if (list.isEmpty())
				ModelBrainstorm.takeaways.add("");
			else
				ModelBrainstorm.takeaways.addAll(list);
			showReviewPhase();
			if (list.isEmpty())
				ViewBrainstorm.errorLabel.setText("The AI did not return any lessons. Write your own below or keep chatting.");
		}, ex -> setBusy(false, "Could not extract lessons: " + ex.getMessage()));
	}

	// ---- review ----

	private static void renderTakeaways() {
		ViewBrainstorm.takeawaysBox.getChildren().clear();
		int n = ModelBrainstorm.takeaways.size();
		for (int i = 0; i < n; i++)
			ViewBrainstorm.takeawaysBox.getChildren().add(ViewBrainstorm.buildTakeawayRow(i, n));
		updateCounter();
	}

	/** Refreshes the "x / 255 characters" label, turning it red when the text is too long. */
	protected static void updateCounter() {
		int len = ModelBrainstorm.composeLessonText().length();
		int max = AiWritingTool.MAX_LESSON_TEXT;
		ViewBrainstorm.counterLabel.setText("Lesson text: " + len + " / " + max + " characters");
		ViewBrainstorm.counterLabel.setTextFill(len > max ? Color.web("#b91c1c") : Color.BLACK);
	}

	/** Adds an empty takeaway row. */
	protected static void addBlankTakeaway() {
		ModelBrainstorm.takeaways.add("");
		renderTakeaways();
	}

	/** Deletes the takeaway at {@code idx}. */
	protected static void deleteTakeaway(int idx) {
		ModelBrainstorm.takeaways.remove(idx);
		renderTakeaways();
	}

	/** Swaps the takeaway at {@code idx} with its neighbour ({@code delta} is -1 or +1). */
	protected static void moveTakeaway(int idx, int delta) {
		int other = idx + delta;
		if (other < 0 || other >= ModelBrainstorm.takeaways.size())
			return;
		String tmp = ModelBrainstorm.takeaways.get(other);
		ModelBrainstorm.takeaways.set(other, ModelBrainstorm.takeaways.get(idx));
		ModelBrainstorm.takeaways.set(idx, tmp);
		renderTakeaways();
	}

	/**
	 * Handles Save as Lesson. The title and the combined takeaway text are validated with the
	 * same rules as the Create Lesson page; if both pass, the user confirms and the lesson is
	 * stored with the logged-in user as author.
	 */
	protected static void saveLesson() {
		String title = ViewBrainstorm.lessonTitle.getText().trim();
		String titleErr = ModelCreateLesson.validateTitle(title);
		String textErr = ModelBrainstorm.validateComposedText();
		if (!titleErr.isEmpty() || !textErr.isEmpty()) {
			ViewBrainstorm.errorLabel.setText((titleErr + " " + textErr).trim());
			return;
		}
		Alert confirm = new Alert(AlertType.CONFIRMATION, "Save this lesson?", ButtonType.YES, ButtonType.NO);
		confirm.setTitle("Confirmation");
		confirm.setHeaderText("Are You Sure?");
		Optional<ButtonType> result = confirm.showAndWait();
		if (result.isEmpty() || result.get() != ButtonType.YES)
			return;

		LessonsLearned lesson = new LessonsLearned(ViewBrainstorm.theUser.getUserName(), title,
				ModelBrainstorm.composeLessonText(), ViewBrainstorm.category.getValue(), "");
		if (database.addLesson(lesson)) {
			Alert ok = new Alert(AlertType.INFORMATION, "Successfully added the lesson.");
			ok.setTitle("Success");
			ok.showAndWait();
			ViewLessonsHome.displayLessonsHome(ViewBrainstorm.theStage, ViewBrainstorm.theUser);
		} else {
			ViewBrainstorm.errorLabel.setText("Database error. Please try again.");
		}
	}

	/** Returns to the Create Lesson page; the conversation is discarded. */
	protected static void performReturn() {
		ViewCreateLesson.displayCreateLesson(ViewBrainstorm.theStage, ViewBrainstorm.theUser);
	}
}
