package guiLessonsHome;

import guiContributor.ViewContributorHome;	
import guiCurator.ViewCuratorHome;
import guiCreateLesson.ViewCreateLesson;
import guiDeleteUser.ViewDeleteUser;
import guiSearchTerms.ViewSearchTerms;
import guiViewLesson.ViewViewLesson;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import database.Database;
import entityClasses.User;
import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedCollection;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.stage.Stage;




/**
 * <p> Title: ControllerLessonsHome </p>
 *
 * <p> Description: The controller for the Lessons Learned Home page. It handles navigation to
 * the create and view pages, deletion of the selected lesson, and returning to the
 * contributor home page. Lessons are shown in the list as {@code "[title] (ID: [id])"}, and
 * the ID is parsed back out of the selected row to look up the lesson.</p>
 *
 * @author who do i put here?
 * @version 2.0
 * @see ViewLessonsHome
 */
public class ControllerLessonsHome {
	private static Database database = applicationMain.FoundationsMain.database;
	
	
	/**
	 * Navigates to the Create Lesson page.
	 *
	 * @param theStage the JavaFX stage on which to display the page
	 * @param theUser the currently logged-in user
	 */
	protected static void goToCreation(Stage theStage, User theUser) {
		ViewCreateLesson.displayCreateLesson(theStage, theUser);
	}
	
	/**
	 * Opens the lesson selected in the list on the View / Edit Lesson page. If no row is
	 * selected, an alert is shown instead. The lesson ID is parsed from the selected row text
	 * and used to load the full lesson from the database.
	 *
	 * @param theStage the JavaFX stage on which to display the page
	 * @param theUser the currently logged-in user
	 */
	
	protected static void goToView(Stage theStage, User theUser) {
		String selectedRow = ViewLessonsHome.list.getSelectionModel().getSelectedItem(); // this line is what gets the selected row String.]
		
		// no row selected, return & show error alert:
		if (selectedRow == null) {
			ViewLessonsHome.viewAlert.setContentText("You must select a row in order to view a lesson.");
			ViewLessonsHome.viewAlert.showAndWait();
			return;
		}
		
		// Rows in the form of "[title] (ID: [id])"
		int start = selectedRow.lastIndexOf("(ID: ") + 5; // get the last index of the opening parantheses, then the int value is 5 indices more
		int end = selectedRow.lastIndexOf(")"); // get the index of the last closing parantheses, we will not include this in the substring
		int id = Integer.parseInt(selectedRow.substring(start, end)); // parse the substring which returns the ID value in a string (into an integer)
		
		LessonsLearned lesson = database.getLessonByID(id);
		ViewViewLesson.displayViewLesson(theStage, theUser, lesson);
	}

	/**
	 * Deletes the lesson selected in the list. If no row is selected, an alert is shown. The
	 * user is asked to confirm before the lesson is removed from the database; on success the
	 * row is also removed from the list, and an alert reports the outcome (including database
	 * failures).
	 */
	protected static void performDeletion() {
		String selectedRow = ViewLessonsHome.list.getSelectionModel().getSelectedItem(); // this line is what gets the selected row String.
		if (selectedRow == null) {
			ViewLessonsHome.deleteAlert.setContentText("You must select a row in order to delete.");
			ViewLessonsHome.deleteAlert.showAndWait();
			return;
		}
		
		//TP2:  Before the deletion can go through, the lesson has to be checked if it has anything locked
		
				// Rows in the form of "[title] (ID: [id])"
				int start = selectedRow.lastIndexOf("(ID: ") + 5; // get the last index of the opening parantheses, then the int value is 5 indices more
				int end = selectedRow.lastIndexOf(")"); // get the index of the last closing parantheses, we will not include this in the substring
				int id = Integer.parseInt(selectedRow.substring(start, end)); // parse the substring which returns the ID value in a string (into an integer)
						
				LessonsLearned lesson = database.getLessonByID(id);
				
				if(lesson.getIsLessonLocked() || lesson.getIsTitleLocked() || lesson.getIsDescriptionLocked()) {
					ViewLessonsHome.deleteAlert.setContentText("The lesson or a part of the lesson is locked");
					ViewLessonsHome.deleteAlert.showAndWait();
					
					return;
				}
				
				//TP2 End
				
		
		// before the deletion method goes through, send a confirmation alert to the user.
		ViewLessonsHome.deleteConfirm.setContentText("Are you sure you want to delete lesson: " + selectedRow + "?");
		Optional<ButtonType> result = ViewLessonsHome.deleteConfirm.showAndWait();
				
		
		if (result.get() == ButtonType.NO) {
			return;
		}
		
		// PERFORM THE DELETION (should work unless given database issues)
		
		// PERFORM DELETION:
		if (database.deleteLesson(id)) {
			ViewLessonsHome.list.getItems().remove(selectedRow); // remove it from the list, so that it doesn't show in the UI:
			
			if (ViewLessonsHome.list.getItems().isEmpty()) {
				ViewLessonsHome.message.setText("Please create a lesson to see it in the list view.");
			}
			
			ViewLessonsHome.deleteAlert.setContentText("Lesson successfully deleted.");
			ViewLessonsHome.deleteAlert.showAndWait();
		}
		else {
			ViewLessonsHome.deleteAlert.setContentText("Database error. Please try again");
			ViewLessonsHome.deleteAlert.showAndWait();
		}
		
	}
	
	// [IVAN] TP2 Lock Lesson Function
	/**
	 * Toggles the lock status of the selected lesson. If the lesson is
	 * currently unlocked, it becomes locked; if it is locked, it becomes
	 * unlocked. The database and button text are updated to reflect the
	 * current state.
	 *
	 * If no lesson is selected, an alert is displayed.
	 */
		protected static void performLessonLock() {
			String selectedRow = ViewLessonsHome.list.getSelectionModel().getSelectedItem(); // this line is what gets the selected row String.
			
			// if the user does not have a lesson selected - just prompt them to select one.
			if (selectedRow == null) {
				ViewLessonsHome.lockAlert.setContentText("You must first select a lesson in order to lock it.");
				ViewLessonsHome.lockAlert.showAndWait();
				return;
			}
			
			// Rows in the form of "[title] (ID: [id])"
			int start = selectedRow.lastIndexOf("(ID: ") + 5; // get the last index of the opening parantheses, then the int value is 5 indices more
			int end = selectedRow.lastIndexOf(")"); // get the index of the last closing parantheses, we will not include this in the substring
			int id = Integer.parseInt(selectedRow.substring(start, end)); // parse the substring which returns the ID value in a string (into an integer)
	
			LessonsLearned lesson = database.getLessonByID(id);	
			
			/* ------------------------------------------------------------------
			 * if lesson locked and you clicked the button -> set it to unlocked.
			 * if lesson unlocked --> set it to locked on button click.
			 * you're basically setting it to the opposite value of what it was before (since it's a toggle)
			   ------------------------------------------------------------------ */
			lesson.setIsLessonLocked(!lesson.getIsLessonLocked());
			if (lesson.getIsLessonLocked()) {
				database.lockLesson(lesson.getAuthor(), id);
				ViewLessonsHome.lockLessonButton.setText("Unlock Lesson"); // Lock it in the database
			} else {
				database.unlockLesson(lesson.getAuthor(), id); // Unlock the data in the database
				ViewLessonsHome.lockLessonButton.setText("Lock Lesson");
			}
			
//			if (ViewLessonsHome.lockLessonButton.getText() == "Lock Lesson") {
//				ViewLessonsHome.lockLessonButton.setText("Unlock Lesson");	
//			database.lockLesson(lesson.getAuthor(), id); //Update the data in the database
//			lesson.setIsLessonLocked(true); //updates in the LessonsLearned
//			
//			 return;
//			} else if (ViewLessonsHome.lockLessonButton.getText() == "Unlock Lesson") {
//				ViewLessonsHome.lockLessonButton.setText("Lock Lesson");	
//				database.unlockLesson(lesson.getAuthor(), id); //Update the data in the database
//				lesson.setIsLessonLocked(false); //updates in the LessonsLearned
//			}
			
			
		}
		
		
		/**
		 * Updates the Lock Lesson button text based on the lock status of the
		 * currently selected lesson.
		 *
		 * Displays "Unlock Lesson" when the selected lesson is locked and
		 * "Lock Lesson" when the selected lesson is unlocked. If no lesson
		 * is selected, the button defaults to "Lock Lesson".
		 */
		protected static void lockButtonStatus() {
			String selectedRow = ViewLessonsHome.list.getSelectionModel().getSelectedItem(); // this line is what gets the selected row String.
			
			// if the user does not have a lesson selected - just prompt them to select one.
			if (selectedRow == null) {
				ViewLessonsHome.lockLessonButton.setText("Lock Lesson");
				return;
			}
			
			// Rows in the form of "[title] (ID: [id])"
			int start = selectedRow.lastIndexOf("(ID: ") + 5; // get the last index of the opening parantheses, then the int value is 5 indices more
			int end = selectedRow.lastIndexOf(")"); // get the index of the last closing parantheses, we will not include this in the substring
			int id = Integer.parseInt(selectedRow.substring(start, end)); // parse the substring which returns the ID value in a string (into an integer)
				
			LessonsLearned lesson = database.getLessonByID(id);	
						
			if (lesson.getIsLessonLocked()) {
				ViewLessonsHome.lockLessonButton.setText("Unlock Lesson");
			} else {
				ViewLessonsHome.lockLessonButton.setText("Lock Lesson");
			}
			
		}
	
	/**
	 * Returns to the appropriate home page based on the user's active role.
	 * Curators return to the Curator Home page, while Contributors return
	 * to the Contributor Home page.
	 */
	protected static void performReturn() {
	    if (applicationMain.FoundationsMain.activeHomePage == 3) {
	        ViewCuratorHome.displayCuratorHome(
	            ViewLessonsHome.theStage, ViewLessonsHome.theUser);
	    }
	    else {
	        ViewContributorHome.displayContributorHome(
	            ViewLessonsHome.theStage, ViewLessonsHome.theUser);
	    }
	}
	
	//THE FOLLOWING IS FOR TP3: 
	
	/** 
	 * reads from text from searchFilter every time text is entered.
	 * If it is null or empty, just display all users.
	 * If there's a keyword, filter it by whether it contains that keyword or SearchTerm.
	 *  @param list the ListView containing the lessons to display
	   */
	protected static void filterList(ListView<String> list) {
		LessonsLearnedCollection lessonsCollection;
		
		// curator : filter the list to see everyone : 
		if ("Curator".equals(ViewLessonsHome.currentRole) || "Viewer".equals(ViewLessonsHome.currentRole)) {
			lessonsCollection = database.getAllLessons();
		} else {
			lessonsCollection = database.getLessonByAuthor(ViewLessonsHome.theUser.getUserName());
		}
		
		String filterKey = ViewLessonsHome.searchFilter.getText().toLowerCase();
		if (filterKey == null || filterKey.isEmpty()) {
			list.getItems().clear();
			ViewLessonsHome.fillList(list, lessonsCollection.getLessons());
			return;
		}
		
		List<String> filtered = new ArrayList<String>(); // bugs when you use ListView and remove items, so better to use a arraylist.
		
		for (LessonsLearned lesson : lessonsCollection.getLessons()) {
			
			// 1) seeing if the search filter matches the title : (ignore case)
			String title = lesson.getLessonTitle().toLowerCase();
			boolean match = title.contains(filterKey);
			
			// 2) compare filterKey with search terms.
		    List<String> terms = database.getSearchTermsByID(lesson.getLessonID());
		    // DEBUGGING: System.out.println(terms);

		    if (!match && terms != null) {
		        for (String term : terms) {
		            if (term.toLowerCase().contains(filterKey)) {
		                match = true;
		                break;
		            }
		        }
		    }

		    if (match) {
		    	filtered.add(lesson.getLessonTitle() + " / " + lesson.getCategory() + " / by " 
		    			+lesson.getAuthor() + " (ID: " + lesson.getLessonID() + ")");
		    }
		    // System.out.println(match);
		}
		
		list.getItems().setAll(filtered);
		
	}
	
	
	
	
	
	 /*
	 * Opens the search terms of the selected lesson in the list on the search term Lesson page. 
	 * If no row is selected, an alert is shown instead. The lesson ID is parsed from the selected row 
	 * text and used to load the search terms from the database.
	 *
	 * @param theStage the JavaFX stage on which to display the page
	 * @param theUser the currently logged-in user
	 */

	protected static void goToSearchTerms(Stage theStage, User theUser) {
		String selectedRow = ViewLessonsHome.list.getSelectionModel().getSelectedItem(); // this line is what gets the selected row String.
		
		if (selectedRow == null) {
			ViewLessonsHome.apiAlert.setHeaderText("Error.");
			ViewLessonsHome.apiAlert.setContentText("You must first select a lesson in order to generate search terms.");
			ViewLessonsHome.apiAlert.showAndWait();
			return;
		}
		
		// Rows in the form of "[title] (ID: [id])"
				int start = selectedRow.lastIndexOf("(ID: ") + 5; // get the last index of the opening parantheses, then the int value is 5 indices more
				int end = selectedRow.lastIndexOf(")"); // get the index of the last closing parantheses, we will not include this in the substring
				int id = Integer.parseInt(selectedRow.substring(start, end)); // parse the substring which returns the ID value in a string (into an integer)
				
		
		
		ViewSearchTerms.displaySearchTerms(theStage, theUser, id);
	
	}
	
	
}	
