package guiCreateLesson;

import entityClasses.User;
import entityClasses.Category;
import guiDeleteUser.ViewDeleteUser;
import guiLessonsHome.ViewLessonsHome;
import entityClasses.LessonsLearned;

import java.util.Optional;

import database.Database;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import aiTools.AiUI;
import aiTools.AiWritingTool;
import guiBrainstorm.ViewBrainstorm;

/**
 * <p> Title: ControllerCreateLesson </p>
 *
 * <p> Description: The controller for the Create Lesson page. It reads the values entered in
 * {@link ViewCreateLesson}, validates them through {@link ModelCreateLesson}, and stores
 * new lessons in the database.</p>
 *
 * @version 2.0
 */

public class ControllerCreateLesson {
	
	private static Database database = applicationMain.FoundationsMain.database;
	
	/**
	 * Handles the Confirm button. The title and text are read from the form and validated; if
	 * either is invalid an alert listing the errors is shown and nothing is saved. Otherwise
	 * the user is asked to confirm, and on confirmation a new
	 * {@link entityClasses.LessonsLearned} is written to the database with the current user
	 * as its author. After a successful save the form fields are cleared.
	 *
	 * @param theUser the currently logged-in user, who becomes the author of the lesson
	 */
	
	protected static void confirmCreation(User theUser) {
		// PARAMETERS FROM TEXT FIELDS:
		String title = ViewCreateLesson.lessonTitle.getText().trim();
		String text = ViewCreateLesson.lessonText.getText().trim();
		String author = theUser.getUserName(); // automatically set
		Category category = ViewCreateLesson.category.getValue(); // get the value selected in the combo box:
		
		// VALIDATE ALL TEXT FIELDS NEEDED (LENGTH CHECKS)
		String titleErr = ModelCreateLesson.validateTitle(title);
		String textErr = ModelCreateLesson.validateText(text);
		
		// check for an error:
		if (!titleErr.equals("") || !textErr.equals("")) {
			// display an alert:
			ViewCreateLesson.alertMsg.setContentText(titleErr + "\n" + textErr);
			ViewCreateLesson.alertMsg.showAndWait();
			return;
		}
				
		// prompt the User for final confirmation:
		ViewCreateLesson.alertConfirmation.setContentText("Are you sure you want to create this lesson?"); 
		Optional<ButtonType> result = ViewCreateLesson.alertConfirmation.showAndWait();
				
		// if the user clicks not "OK", return.
		if (result.get() == ButtonType.NO) {
			return;
		}
		
		// create the lesson object
		// edit: contributors would not have access to curator additional information, so it's just blank
		LessonsLearned lesson = new LessonsLearned(author, title, text, category, "");
		
		// send it to the database:
		database.addLesson(lesson);
		
		// alert the user of a success:
		ViewCreateLesson.resultMsg.setContentText("Successfully added the lesson.");
		
		// clear on a success:
		ViewCreateLesson.lessonTitle.clear();
		ViewCreateLesson.lessonText.clear();
	}
	
	/**
	* Handles the AI Writing Coach button. The current draft title and text are sent to the AI,
	* which replies with a few bullet points of feedback shown in a dialog. Nothing is changed
	* or saved. The call runs on a background thread so the window stays responsive.
	*/
	   
	   protected static void requestCoaching() {
	       String title = ViewCreateLesson.lessonTitle.getText().trim();
	       String text = ViewCreateLesson.lessonText.getText().trim();
       
	       if (!AiWritingTool.isConfigured()) {
	           AiUI.showNotConfigured();
	           return;
	       }
	       if (text.isEmpty()) {
	           AiUI.showError("Nothing to review", "Write some of your lesson first, then ask the coach for feedback.");
	           return;
	       }
	       
	       ViewCreateLesson.coachButton.setDisable(true);
	       ViewCreateLesson.coachButton.setText("Thinking...");
	       AiUI.runAsync(() -> AiWritingTool.coachEntry(title, text), feedback -> {
	           ViewCreateLesson.coachButton.setDisable(false);
	           ViewCreateLesson.coachButton.setText("AI Writing Coach");
	           AiUI.showResult("AI Writing Coach", "Feedback on your draft", feedback);
	       }, ex -> {
	           ViewCreateLesson.coachButton.setDisable(false);
	           ViewCreateLesson.coachButton.setText("AI Writing Coach");
	           AiUI.showError("The coach could not respond", ex.getMessage());
	       });
	   }
	   
	   /**
	    * Opens the AI Brainstorm page, where an AI interviewer helps the user draw lessons out of
	    * a project and save them as a new lesson. The current draft in this form is not carried over.
	    *
	    * @param theStage the JavaFX stage on which to display the page
	    * @param theUser the currently logged-in user
	    */
	   
	   protected static void goToBrainstorm(Stage theStage, User theUser) {
	       if (!AiWritingTool.isConfigured()) {
	           AiUI.showNotConfigured();
	           return;
	       }
	       ViewBrainstorm.displayBrainstorm(theStage, theUser);
	   }
	   
	
	/**
	 * Handles the Return button by navigating back to the Lessons Learned Home page. Any
	 * text left in the form is not saved.
	 */
	
	protected static void performReturn() {	
		// DO WE WANT THIS BEHAVIOR? delete when you return, or just have it save during the local session?
//		ViewCreateLesson.lessonTitle.clear();
//		ViewCreateLesson.lessonText.clear();
		ViewLessonsHome.displayLessonsHome(ViewCreateLesson.theStage, ViewCreateLesson.theUser);
	}
}
