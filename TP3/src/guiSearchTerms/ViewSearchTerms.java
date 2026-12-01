package guiSearchTerms;

import java.util.List;

import database.Database;
import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedCollection;
import entityClasses.User;
import guiLessonsHome.ControllerLessonsHome;
import guiLessonsHome.ViewLessonsHome;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * <p> Title: ViewSearchTerms </p>
 *
 * <p> Description: The JavaFX view for the Search Terms page. It lists the search terms for the lesson
 *  if they are already created, if not there is a button provided create them. After 5 seconds you will
 *  have to click the refresh button to view the search terms. There are also an add and delete search term button, 
 * and a confirm button to go to the previous page. The class is a singleton-style view: its widgets are
 * static and the layout is built once, the first time the page is displayed.</p>
 *
 * @author who do I put here?
 * @version 2.0
 * @see ControllerSearchTerms
 */

public class ViewSearchTerms{
	
	// LABELS:
	protected static Label topLabel = new Label("Search Terms Page");
	protected static Label message = new Label();
	
	// APPLICATION WINDOW DIMENSIONS:
		private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
		private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;
		
		// IMPORTANT VARIABLES FROM OTHER CLASSES:
		protected static User theUser;
		protected static ViewSearchTerms theView;
		private static Database theDatabase = applicationMain.FoundationsMain.database;
	
	// CORE javaFX stuff:
		protected static Stage theStage;
		protected static Scene theScene;
		protected static Pane theRootPane;
		
		// BUTTONS:
		protected static Button addButton = new Button("Add term");
		protected static Button deleteButton = new Button("Delete term");
		protected static Button createButton = new Button("Create Terms");
		protected static Button confirmButton = new Button("Confirm");
		protected static Button refreshButton = new Button("Refresh Page");
		
		
		protected static int lessonID = 0;
		
		//ALERT: 
		protected static Alert apiAlert = new Alert(AlertType.INFORMATION);
		// TEXT:
		protected static TextField addTerm = new TextField();
		
		// LIST VIEW :
		protected static ListView<String> list = new ListView<String>();
	
		
		
		/**
		 * Displays the search terms page. The list is refreshed with the current lessons
		 * search term each time the page is shown, and a prompt is displayed when the user has not
		 * created any lessons yet.
		 *
		 * @param ps the JavaFX stage on which to show the page
		 * @param user the currently logged-in user
		 * @param ID the current ID of the lesson
		 */
	public static void displaySearchTerms(Stage ps, User user, int ID) {
		if (theView == null) theView = new ViewSearchTerms();        // Instantiate singleton if needed
		theStage = ps;
		theUser = user;
		lessonID = ID;
		
		
		List<String> searchTerms = theDatabase.getSearchTermsByID(ID);
		
		//IF THERE ARE SEARCH TERMS DISPLAY THEM, ELSE 
		//LET THE CREATE BUTTON BE VISIBLE 
		
		if(searchTerms != null) {
			fillList(list, searchTerms);
			createButton.setVisible(false);
		} else {
			createButton.setVisible(true);
		}
		

		
		theStage.setTitle("Search Terms");
    	theStage.setScene(theScene);
    	theStage.show();
	}
	
	private ViewSearchTerms() {
		// CONSTRUCTOR STUFF: 
    	theRootPane = new Pane();
    	theScene = new Scene(theRootPane, width, height);
    	
    	// LABEL UI:
    	setupLabelUI(topLabel, "Arial", 28, width, Pos.CENTER, 0, 15);
    	
    	// TEXT FIELD UI:
    	setupTextUI(addTerm, "Arial", 16, 350, Pos.CENTER_LEFT, 0, 200, true);
    	addTerm.setPromptText("The following word/phrase will be added when you click add");
    	
    	// BUTTON UI:
    	setupButtonUI(createButton, "Dialog", 18, 150, Pos.CENTER, 25, 120);
    	setupButtonUI(addButton, "Dialog", 18, 150, Pos.CENTER, 200, 120);
    	setupButtonUI(deleteButton, "Dialog", 18, 150, Pos.CENTER, 375, 120);
    	setupButtonUI(confirmButton, "Dialog", 18, 150, Pos.CENTER, 550, 120);
    	setupButtonUI(refreshButton, "Dialog", 18, 150, Pos.CENTER, 600, 60);
		
    	// SETUP THE LIST:
    	list.setPrefWidth(400);
    	list.setPrefHeight(400);
    	list.setLayoutX(400);
    	list.setLayoutY(200);
    	list.setFixedCellSize(28); 
    	
    	// BUTTON ACTIONS:
    	addButton.setOnAction((_) -> {ControllerSearchTerms.addTerm(lessonID);}); // CREATE BUTTON:
    	createButton.setOnAction((_) -> {ControllerSearchTerms.createTerms(lessonID);}); // CREATE BUTTON:
    	deleteButton.setOnAction((_) -> {ControllerSearchTerms.removeTerm(lessonID);}); // VIEW BUTTON:
    	confirmButton.setOnAction((_) -> {ControllerSearchTerms.goToLessonsHomeView(theStage, theUser);}); // DELETE BUTTON:
    	refreshButton.setOnAction((_) -> {ControllerSearchTerms.refresh(theStage, theUser, lessonID);}); // DELETE BUTTON:
    	
    	
    	// ADD ALL THE UI COMPONENTS TO THE SCENE:
    	theRootPane.getChildren().addAll(topLabel, addButton, deleteButton, createButton, confirmButton, refreshButton,
    			list,
    			message, addTerm);
	}
	
	/**
	 * Replaces the contents of a list view with one row per search term. 
	 *
	 * @param list the list view to fill
	 * @param lessonsList the search terms to display
	 */
	protected static void fillList(ListView<String> list, List<String> lessonsList) {
		list.getItems().clear(); // clear everytime this method is refreshed (so it doesnt duplicate)
		for (int i = 0; i < lessonsList.size(); i++) {
			String row = lessonsList.get(i);
			list.getItems().add(row);
		}
	}
	
    // copy pasted again
	/**********
	 * Private local method to initialize the standard fields for a label.
	 *
	 * @param l     The Label object to be initialized
	 * @param ff    The font to be used
	 * @param f     The size of the font to be used
	 * @param w     The width of the Label
	 * @param p     The alignment
	 * @param x     The location from the left edge (x axis)
	 * @param y     The location from the top (y axis)
	 */
	private void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y){
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);		
	}
	
	
	/**********
	 * Private local method to initialize the standard fields for a button
	 * 
	 * @param b		The Button object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the Button
	 * @param p		The alignment (e.g. left, centered, or right)
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 */
	private void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y){
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);		
	}

	
	/**********
	 * Private local method to initialize the standard fields for a text input field
	 * 
	 * @param t		The TextField object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the Button
	 * @param p		The alignment (e.g. left, centered, or right)
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 * @param e		Is this TextField user editable?
	 */
	private void setupTextUI(TextField t, String ff, double f, double w, Pos p, double x, double y, boolean e){
		t.setFont(Font.font(ff, f));
		t.setMinWidth(w);
		t.setMaxWidth(w);
		t.setAlignment(p);
		t.setLayoutX(x);
		t.setLayoutY(y);		
		t.setEditable(e);
	}	
	
	/*
	 * Private local method to initialize the standard attribute fields for a text field
	 */
	static private void setupTextWidget(TextField t, double x, double y, String ff, double f, double w, 
			Pos p, boolean e){
		t.setFont(Font.font(ff, f));	// The font face and the font size
		t.setMinWidth(w);
		t.setMaxWidth(w);
		t.setAlignment(p);
		t.setLayoutX(x);
		t.setLayoutY(y);		
		t.setEditable(e);
	}
	
}