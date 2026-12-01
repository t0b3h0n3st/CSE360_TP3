package guiBrainstorm;

import entityClasses.Category;
import entityClasses.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * <p> Title: ViewBrainstorm </p>
 *
 * <p> Description: The JavaFX view for the AI Brainstorm page, ported from LessonShare's
 * BrainstormScreen. The page has two phases that share one scene. In the chat phase an AI
 * interviewer asks follow-up questions about a project; in the review phase the lessons the AI
 * extracted can be reworded, reordered, deleted, or added to before being saved as a lesson.
 * Like the other TP3 views it is a singleton whose widgets are static.</p>
 *
 * @version 1.00 2026-11-30 initial port from LessonShare
 * @see ControllerBrainstorm
 * @see ModelBrainstorm
 */
public class ViewBrainstorm {

	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	protected static User theUser;
	protected static ViewBrainstorm theView;

	protected static Stage theStage;
	protected static Scene theScene;
	protected static Pane theRootPane;

	// ---- chat phase ----
	protected static Label chatTitle = new Label("AI Brainstorm");
	protected static Label chatSubtitle = new Label("Talk through what you learned. The AI will ask follow-up questions.");
	protected static VBox chatContainer = new VBox(10);
	protected static ScrollPane chatScroll = new ScrollPane(chatContainer);
	protected static TextArea inputText = new TextArea();
	protected static Button sendButton = new Button("Send");
	protected static Button extractButton = new Button("Create lessons");
	protected static Button returnButton = new Button("Return to Create Lesson");
	protected static Label statusLabel = new Label("");

	// ---- review phase ----
	protected static Label reviewTitle = new Label("Review Your Lessons");
	protected static Label reviewSubtitle = new Label("Reword, reorder, delete, or add your own. Then save.");
	protected static Label titleLabel = new Label("Title: ");
	protected static TextField lessonTitle = new TextField();
	protected static Label categoryLabel = new Label("Category: ");
	protected static ComboBox<Category> category = new ComboBox<>();
	protected static VBox takeawaysBox = new VBox(8);
	protected static ScrollPane takeawaysScroll = new ScrollPane(takeawaysBox);
	protected static Label counterLabel = new Label("");
	protected static Label errorLabel = new Label("");
	protected static Button addButton = new Button("+ Add my own");
	protected static Button backToChatButton = new Button("Keep chatting");
	protected static Button saveButton = new Button("Save as Lesson");

	/**
	 * Displays the Brainstorm page with a fresh conversation.
	 *
	 * @param ps the JavaFX stage
	 * @param user the logged-in contributor, who becomes the lesson's author
	 */
	public static void displayBrainstorm(Stage ps, User user) {
		if (theView == null) theView = new ViewBrainstorm();
		theStage = ps;
		theUser = user;

		ControllerBrainstorm.startConversation();

		theStage.setTitle("AI Brainstorm");
		theStage.setScene(theScene);
		theStage.show();
	}

	private ViewBrainstorm() {
		theRootPane = new Pane();
		theScene = new Scene(theRootPane, width, height);

		// ---- chat phase layout ----
		setupLabel(chatTitle, 28, width, Pos.CENTER, 0, 10);
		setupLabel(chatSubtitle, 14, width, Pos.CENTER, 0, 50);

		chatContainer.setPadding(new Insets(12));
		chatScroll.setLayoutX(20);
		chatScroll.setLayoutY(85);
		chatScroll.setPrefWidth(width - 40);
		chatScroll.setPrefHeight(355);
		chatScroll.setFitToWidth(true);
		chatScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

		inputText.setPromptText("Type your reply...");
		inputText.setWrapText(true);
		inputText.setLayoutX(20);
		inputText.setLayoutY(450);
		inputText.setPrefWidth(width - 40 - 200);
		inputText.setPrefHeight(80);

		setupButton(sendButton, 16, 190, 600, 450);
		setupButton(extractButton, 16, 190, 600, 492);
		setupButton(returnButton, 16, 230, 20, 550);
		setupLabel(statusLabel, 14, 500, Pos.CENTER_LEFT, 270, 555);

		// ---- review phase layout ----
		setupLabel(reviewTitle, 28, width, Pos.CENTER, 0, 10);
		setupLabel(reviewSubtitle, 14, width, Pos.CENTER, 0, 50);
		setupLabel(titleLabel, 18, 150, Pos.CENTER_RIGHT, 100, 82);
		setupLabel(categoryLabel, 18, 150, Pos.CENTER_RIGHT, 100, 122);

		lessonTitle.setFont(Font.font("Arial", 16));
		lessonTitle.setPromptText("Enter a title");
		lessonTitle.setMinWidth(400);
		lessonTitle.setMaxWidth(400);
		lessonTitle.setLayoutX(280);
		lessonTitle.setLayoutY(80);

		category.getItems().addAll(Category.values());
		category.setValue(Category.General);
		category.setStyle("-fx-font: 16 Dialog;");
		category.setMinWidth(250);
		category.setLayoutX(280);
		category.setLayoutY(120);

		takeawaysBox.setPadding(new Insets(4));
		takeawaysScroll.setLayoutX(20);
		takeawaysScroll.setLayoutY(160);
		takeawaysScroll.setPrefWidth(width - 40);
		takeawaysScroll.setPrefHeight(300);
		takeawaysScroll.setFitToWidth(true);
		takeawaysScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

		setupLabel(counterLabel, 14, 300, Pos.CENTER_LEFT, 20, 468);
		setupLabel(errorLabel, 14, width - 40, Pos.CENTER_LEFT, 20, 495);
		errorLabel.setTextFill(Color.web("#b91c1c"));
		setupButton(addButton, 16, 180, 600, 463);

		setupButton(backToChatButton, 16, 200, 20, 550);
		setupButton(saveButton, 16, 200, 580, 550);

		// ---- actions ----
		sendButton.setOnAction((_) -> ControllerBrainstorm.sendMessage());
		extractButton.setOnAction((_) -> ControllerBrainstorm.extract());
		returnButton.setOnAction((_) -> ControllerBrainstorm.performReturn());
		addButton.setOnAction((_) -> ControllerBrainstorm.addBlankTakeaway());
		backToChatButton.setOnAction((_) -> ControllerBrainstorm.showChatPhase());
		saveButton.setOnAction((_) -> ControllerBrainstorm.saveLesson());

		theRootPane.getChildren().addAll(chatTitle, chatSubtitle, chatScroll, inputText, sendButton, extractButton,
				returnButton, statusLabel, reviewTitle, reviewSubtitle, titleLabel, lessonTitle, categoryLabel,
				category, takeawaysScroll, counterLabel, errorLabel, addButton, backToChatButton, saveButton);
	}

	// ---- phase visibility ----

	/** Shows the chat widgets and hides the review widgets. */
	protected static void setChatPhaseVisible(boolean v) {
		chatTitle.setVisible(v);
		chatSubtitle.setVisible(v);
		chatScroll.setVisible(v);
		inputText.setVisible(v);
		sendButton.setVisible(v);
		extractButton.setVisible(v);
		returnButton.setVisible(v);
		statusLabel.setVisible(v);
	}

	/** Shows the review widgets and hides the chat widgets. */
	protected static void setReviewPhaseVisible(boolean v) {
		reviewTitle.setVisible(v);
		reviewSubtitle.setVisible(v);
		titleLabel.setVisible(v);
		lessonTitle.setVisible(v);
		categoryLabel.setVisible(v);
		category.setVisible(v);
		takeawaysScroll.setVisible(v);
		counterLabel.setVisible(v);
		errorLabel.setVisible(v);
		addButton.setVisible(v);
		backToChatButton.setVisible(v);
		saveButton.setVisible(v);
	}

	/** Adds a chat bubble. Assistant bubbles are left-aligned and grey; user bubbles right and dark. */
	protected static void addBubble(String text, boolean fromUser) {
		HBox row = new HBox();
		row.setAlignment(fromUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
		Label bubble = new Label(text);
		bubble.setWrapText(true);
		bubble.setMaxWidth(width * 0.62);
		bubble.setFont(Font.font("Arial", 14));
		bubble.setStyle("-fx-padding: 8 12 8 12; -fx-background-radius: 10; -fx-background-color: "
				+ (fromUser ? "#1a1a1a" : "#ececec") + ";");
		bubble.setTextFill(fromUser ? Color.WHITE : Color.web("#222222"));
		row.getChildren().add(bubble);
		chatContainer.getChildren().add(row);
		chatScroll.layout();
		chatScroll.setVvalue(1.0);
	}

	/** Builds one editable row (number, text, up, down, delete) for the review phase. */
	protected static HBox buildTakeawayRow(int idx, int count) {
		HBox row = new HBox(8);
		row.setAlignment(Pos.CENTER_LEFT);

		Label num = new Label((idx + 1) + ".");
		num.setFont(Font.font("Arial", 16));
		num.setMinWidth(26);

		TextArea ta = new TextArea(ModelBrainstorm.takeaways.get(idx));
		ta.setWrapText(true);
		ta.setPrefRowCount(2);
		ta.setPrefHeight(60);
		HBox.setHgrow(ta, Priority.ALWAYS);
		ta.textProperty().addListener((_, _, nv) -> {
			ModelBrainstorm.takeaways.set(idx, nv);
			ControllerBrainstorm.updateCounter();
		});

		Button up = new Button("\u2191");
		up.setDisable(idx == 0);
		up.setOnAction((_) -> ControllerBrainstorm.moveTakeaway(idx, -1));
		Button down = new Button("\u2193");
		down.setDisable(idx == count - 1);
		down.setOnAction((_) -> ControllerBrainstorm.moveTakeaway(idx, 1));
		Button del = new Button("\u2715");
		del.setOnAction((_) -> ControllerBrainstorm.deleteTakeaway(idx));

		row.getChildren().addAll(num, ta, new VBox(4, up, down), del);
		return row;
	}

	private static void setupLabel(Label l, double f, double w, Pos p, double x, double y) {
		l.setFont(Font.font("Arial", f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);
	}

	private static void setupButton(Button b, double f, double w, double x, double y) {
		b.setFont(Font.font("Dialog", f));
		b.setMinWidth(w);
		b.setAlignment(Pos.CENTER);
		b.setLayoutX(x);
		b.setLayoutY(y);
	}
}
