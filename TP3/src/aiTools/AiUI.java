package aiTools;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextArea;

/**
 * <p> Title: AiUI </p>
 *
 * <p> Description: Small JavaFX helpers shared by every screen that uses the AI writing
 * tools: running a slow network call on a background thread and delivering the result (or the
 * error) back on the JavaFX thread, and showing AI output in a readable dialog.</p>
 *
 * @version 1.00 2026-11-30 initial
 */
public class AiUI {

	private AiUI() {}

	/**
	 * Runs {@code work} on a daemon thread, then calls {@code onSuccess} or {@code onError} on
	 * the JavaFX application thread.
	 *
	 * @param <T> the result type
	 * @param work the slow call (typically an {@link AIWritingService} method)
	 * @param onSuccess receives the result on the JavaFX thread
	 * @param onError receives the failure on the JavaFX thread
	 */
	public static <T> void runAsync(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onError) {
		Thread t = new Thread(() -> {
			try {
				T result = work.call();
				Platform.runLater(() -> onSuccess.accept(result));
			} catch (Exception ex) {
				Platform.runLater(() -> onError.accept(ex));
			}
		});
		t.setDaemon(true);
		t.start();
	}

	/**
	 * Shows AI output in a resizable, wrapped, read-only dialog.
	 *
	 * @param title the window title
	 * @param header the header line
	 * @param text the AI output
	 */
	public static void showResult(String title, String header, String text) {
		Alert alert = new Alert(AlertType.INFORMATION);
		alert.setTitle(title);
		alert.setHeaderText(header);
		TextArea area = new TextArea(text);
		area.setEditable(false);
		area.setWrapText(true);
		area.setPrefRowCount(10);
		area.setPrefColumnCount(46);
		alert.getDialogPane().setContent(area);
		alert.setResizable(true);
		alert.showAndWait();
	}

	/**
	 * Shows a plain error dialog.
	 *
	 * @param header the header line
	 * @param message the detail text
	 */
	public static void showError(String header, String message) {
		Alert alert = new Alert(AlertType.ERROR);
		alert.setTitle("AI Tools");
		alert.setHeaderText(header);
		alert.setContentText(message);
		alert.showAndWait();
	}

	/**
	 * Shows the standard "no key configured" error.
	 */
	public static void showNotConfigured() {
		showError("Groq API key missing",
				"The AI tools need a Groq API key. Add a line  groq.api.key=YOUR_KEY  to config.properties "
						+ "in the project folder and restart the application.");
	}
}
