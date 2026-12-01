//ControllerCuratorLessons.java
package guiCuratorLessons;

import entityClasses.LessonExperience;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.ListCell;
import java.util.ArrayList;
import java.util.List;
import entityClasses.LessonsLearned;
import guiContributorLessons.ContributorWritingAI;
import javafx.concurrent.Task;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert;
import lessonLearnedRecognizer.LessonLearnedRecognizer;

/*******
 * <p> Title: ControllerCuratorLessons Class. </p>
 * <p> Description: Handles the Curator's lock and unlock actions. </p>
 * @version 1.00 2026-10-16 Initial TP2 implementation
 */
public class ControllerCuratorLessons {

    /**
     * Constructs a ControllerCuratorLessons object.
     */
    public ControllerCuratorLessons() {
    }

    /** <p> Method: performLock(boolean locked) </p>
     * <p> Description: Changes the selected lesson's lock state and refreshes the list. </p>
     * @param locked true to lock the lesson; false to unlock it
     */
    protected static void performLock(boolean locked) {
        LessonsLearned lesson = ViewCuratorLessons.list_Lessons.getSelectionModel().getSelectedItem();
        if (lesson == null) {
            showMessage("Select a lesson first.");
            return;
        }
        if (!ModelCuratorLessons.setLocked(lesson.getLessonId(), locked,
                ViewCuratorLessons.theUser.getUserName())) {
            showMessage("Unable to change the lock. Check Curator permissions.");
            return;
        }
        ViewCuratorLessons.refreshLessons();
        showMessage(locked ? "The lesson was locked." : "The lesson was unlocked.");
    }
    /**
     * <p> Method: showMessage() </p>
     * <p> Description: Displays an information message to the user. </p>
     * @param message the message displayed to the user
     */
    private static void showMessage(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }
    /**
     * <p> Method: performFieldLock() </p>
     * <p> Description: Locks or unlocks a field of the selected lesson. </p>
     * @param field the field to lock or unlock
     * @param locked true to lock the field; false to unlock it
     */
    protected static void performFieldLock(String field, boolean locked) {
        LessonsLearned lesson = ViewCuratorLessons.list_Lessons.getSelectionModel().getSelectedItem();
        if (lesson == null) {
            showMessage("Select a lesson first.");
            return;
        }
        if (!ModelCuratorLessons.setFieldLocked(lesson.getLessonId(), field, locked,
                ViewCuratorLessons.theUser.getUserName())) {
            showMessage("Unable to change the field lock. Check Curator permissions.");
            return;
        }
        ViewCuratorLessons.refreshLessons();
        showMessage(locked ? "Field locked." : "Field unlocked.");
    }
    /**
     * Handles AI-assisted lesson description refinement
     * for Curator Epic 2.
     *
     * Verifies that a lesson is selected and that neither
     * the lesson nor its description is locked.
     *
     * Requests an AI-generated refinement in the background
     * and presents the original and revised descriptions
     * for curator review.
     *
     * Changes are saved only after curator approval
     * and successful validation. Failed or canceled
     * requests leave the original description unchanged.
     *
     * Collaborates with ContributorWritingAI,
     * ModelCuratorLessons, and ViewCuratorLessons.
     *
     * Related manual tests:
     * MT-04 - Approve and save refinement.
     * MT-05 - Respect locking restrictions.
     * MT-06 - Reject suggested refinement.
     * MT-07 - Handle AI service failure.
     *
     * Supporting automated tests are provided by
     * ContributorWritingAITestAutomation and
     * CuratorAIEditTestAutomation.
     */
    protected static void performAIEdit() {

        LessonsLearned lesson = ViewCuratorLessons
            .list_Lessons.getSelectionModel().getSelectedItem();

        if (lesson == null) {
            showMessage("Select a lesson first.");
            return;
        }

        if (lesson.getLocked()) {
            showMessage("This lesson is locked.");
            return;
        }

        String fields = lesson.getLockedFields();

        if (fields != null &&
                ("," + fields + ",").contains(",description,")) {
            showMessage("The description field is locked.");
            return;
        }

        int lessonId = lesson.getLessonId();
        String original = lesson.getDescription();
        String title = lesson.getTitle();
        String username = ViewCuratorLessons.theUser.getUserName();

        // Use a background task so the AI request does not
        // freeze the JavaFX user interface.
     // Run the AI request in the background to prevent
     // blocking the JavaFX application thread.
        Task<String> task = new Task<String>() {
            @Override
            protected String call() throws Exception {
                ContributorWritingAI ai =
                    new ContributorWritingAI();
             // Require explicit curator approval to prevent
             // AI-generated content from being saved automatically.
                return ai.suggest(
                    ContributorWritingAI.Mode.CLEAR_EXPRESSION,
                    title,
                    original,
                    "Refine this lesson for clarity and professionalism. "
                    + "Preserve all original facts.");
            }
        };

        Alert progress = new Alert(
            Alert.AlertType.INFORMATION,
            "Generating AI refinement...",
            ButtonType.CANCEL);

        progress.setTitle("Curator AI Editing");

        task.setOnSucceeded(event -> {
            progress.close();

            String revised = task.getValue();

            String error = ContributorWritingAI
                .checkApply(revised, false);

            if (!error.isEmpty()) {
                showMessage(error);
                return;
            }

            TextArea comparison = new TextArea(
                "Original description:\n" + original
                + "\n\nAI-refined description:\n" + revised);

            comparison.setEditable(false);
            comparison.setWrapText(true);
            comparison.setPrefSize(500, 300);

            Alert review = new Alert(
                Alert.AlertType.CONFIRMATION);

            review.setTitle("Review AI Refinement");
            review.setHeaderText(
                "Would you like to save this refinement?");
            review.getDialogPane().setContent(comparison);

            // Require explicit approval because AI-generated
            // text may contain inaccurate information.
            if (review.showAndWait().orElse(ButtonType.CANCEL)
                    == ButtonType.OK) {

                boolean saved = ModelCuratorLessons
                    .updateDescription(
                        lessonId, original, revised, username);

                if (saved) {
                    ViewCuratorLessons.refreshLessons();
                    showMessage("AI refinement saved successfully.");
                } else {
                    showMessage("Unable to save. Check permissions, "
                        + "locks or recent lesson changes.");
                }
            }
        });

        task.setOnFailed(event -> {
            progress.close();
            showMessage("AI unavailable: "
                + task.getException().getMessage());
        });

        progress.setOnHidden(event -> {
            if (task.isRunning()) {
                task.cancel();
            }
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        progress.show();
        worker.start();
    }

    /**
     * <p> Method: performMerge() </p>
     * <p> Description: Displays a dialog to select lessons and merge their measurements. </p>
     * Validated by the Curator merge manual test.
     */
    protected static void performMerge() {
        ListView<LessonsLearned> choices = new ListView<LessonsLearned>();
        choices.getItems().setAll(ViewCuratorLessons.list_Lessons.getItems());
        choices.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        choices.setCellFactory(list -> new ListCell<LessonsLearned>() {
            @Override protected void updateItem(LessonsLearned lesson, boolean empty) {
                super.updateItem(lesson, empty);
                setText(empty || lesson == null ? null : lesson.getTitle() + " - " + lesson.getCreatedBy());
            }
        });
        Dialog<ButtonType> dialog = new Dialog<ButtonType>();
        dialog.setTitle("Merge Time and Effort");
        dialog.setHeaderText("Select at least two lessons (Ctrl or Shift + click).");
        dialog.getDialogPane().setContent(choices);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        List<Integer> ids = new ArrayList<Integer>();
        for (LessonsLearned lesson : choices.getSelectionModel().getSelectedItems())
            ids.add(lesson.getLessonId());
        if (ids.size() < 2) {
            showMessage("Select at least two different lessons.");
            return;
        }
        try {
            showMessage(ModelCuratorLessons.mergeExperiences(ids, ViewCuratorLessons.theUser.getUserName()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            showMessage(e.getMessage());
        }
    }

    /** <p> Method: performExperience() </p> <p> Description: Adds a record of using the selected lesson. </p> */
    protected static void performExperience() {
        LessonsLearned lesson = ViewCuratorLessons.selectedLesson;
        if (lesson == null) {
            showMessage("Select a lesson first.");
            return;
        }
        // A saved experience is for viewing only. Start a new entry before adding another.
        if (ViewCuratorLessons.list_Experiences.getSelectionModel().getSelectedItem() != null) {
            showMessage("Click New Experience before adding another experience.");
            return;
        }
        try {
            int minutes = Integer.parseInt(ViewCuratorLessons.field_Minutes.getText().trim());
            double effort = Double.parseDouble(ViewCuratorLessons.field_Effort.getText().trim());
            String what = ViewCuratorLessons.area_What.getText().trim();
            String how = ViewCuratorLessons.area_How.getText().trim();
            boolean visible = ViewCuratorLessons.visibility_Toggle.isSelected();
            String error = LessonLearnedRecognizer.checkExperience(what, how, minutes, effort);
            if (!error.isEmpty()) {
                showMessage(error);
                return;
            }
            LessonExperience experience = new LessonExperience(lesson.getLessonId(), what, how, minutes, effort, visible, ViewCuratorLessons.theUser.getUserName());
            if (ModelCuratorLessons.addExperience(experience,
                    lesson.getCreatedBy())) {
                ViewCuratorLessons.refreshExperiences();
                ViewCuratorLessons.clearExperience();
                showMessage("The experience was saved.");
            } else showMessage("The experience could not be saved.");
        } catch (NumberFormatException e) {
            showMessage("Enter a valid number for minutes and effort.");
        }
    }
    
    /**
    *Generates AI-Assisted search terms for a selected lesson
    *
    *Allows the curator to review, add, edit, or remove suggested search terms before approving them.
    *
    *Uses ContributorWritingAI to generate relevant terms
    *based on the lesson title and description
    *
    *Approved search terms are saved through 
    *ModelCuratorLessons after curator conformation
    *
    *Planned manual tests:
    * - verify lesson selection validation
    * - verify AI-generated search term relevance
    * - verify editing and cancellation of suggested terms.
    */
    protected static void performAISearchTerms() {
    	LessonsLearned lesson = ViewCuratorLessons
    			.list_Lessons.getSelectionModel().getSelectedItem();
    	
    	if(lesson == null) {
    		showMessage("Select a lesson first.");
    		return;
    	}
    	
    	String title = lesson.getTitle();
    	String description = lesson.getDescription();
    	
    	//Run the AI request in the background to prevent the JavaFX interface from becoming unresponsive
    	Task<String> task = new Task<String>() {
    		@Override
    		protected String call() throws Exception{
    			ContributorWritingAI ai = new ContributorWritingAI();
    			
    			return ai.suggest(
    					ContributorWritingAI.Mode.SEARCH_TERMS,
    					title,
    					description,
    					"Generate relevant synonyms and related search terms.");
    		}
    	};
    
    Alert progress = new Alert(
    		Alert.AlertType.INFORMATION,
    		"Generating AI search terms...",
    		ButtonType.CANCEL);
    
    progress.setTitle("AI Search Terms");
    
    task.setOnSucceeded(event -> {
    	progress.close();
    	String generatedTerms = task.getValue();
    	
    	if(generatedTerms == null || generatedTerms.isBlank()) {
    		showMessage("No search terms were generated.");
    		return;
    	}
    	
    	TextArea terms = new TextArea(generatedTerms);
    	
    	terms.setEditable(true);
    	terms.setWrapText(true);
    	terms.setPrefSize(450, 200);
    	
    	Alert review = new Alert(
    			Alert.AlertType.CONFIRMATION
    			);
    	review.setTitle("Review AI Search Terms");
    	review.setHeaderText(
    			"Review, add, edit, or remove search terms.");
    	
    	review.getDialogPane().setContent(terms);
    	
    	//require curator approvla because AI suggestions may contain irrelevant or inaccurate terms
    	review.showAndWait().ifPresent(response -> {
    		if(response == ButtonType.OK) {
    			String approvedTerms = 
    					terms.getText().trim();
    			
    			if(approvedTerms.isEmpty()) {
    				showMessage("Enter at least one search term.");
    				return;
    			}
    			
    			//save only after curator approval to prevent unreviewed AI suggestions from being stored
    			boolean saved = ModelCuratorLessons.updateSearchTerms(lesson.getLessonId(), approvedTerms, ViewCuratorLessons.theUser.getUserName());
    			if(saved) {
    				ViewCuratorLessons.refreshLessons();
    				showMessage("Search terms saved successfully.");
    			}else {
    				showMessage("Unable to save search terms.");
    			}
    		}
    	});
    });
    
    task.setOnFailed(event -> {
    	progress.close();
    	
    	showMessage(
    			"Unable to generate search terms: "
    			+ task.getException().getMessage()
    			);
    });
    
    progress.setOnCloseRequest(event -> {
    	if(!task.isDone()) {
    		task.cancel();
    	}
    });
    
    Thread worker = new Thread(task);
    worker.setDaemon(true);
    
    progress.show();
    worker.start();
    }
    
    /**
     * Searches lessons accessible to the logged-in curator.
     * Includes curator-approved AI search terms.
         *
     * Planned manual test: MT-ST-06 Curator Search.
     */
    protected static void performSearch() {
    	String keyword = ViewCuratorLessons.field_Search.getText().trim();
    	ViewCuratorLessons.list_Lessons.getSelectionModel().clearSelection();
    	ViewCuratorLessons.list_Lessons.getItems().setAll(
    			ModelCuratorLessons.searchLessons(
    					ViewCuratorLessons.theUser.getUserName(),
    					keyword).getLessons());
    	if(ViewCuratorLessons.list_Lessons.getItems().isEmpty()) {
    		showMessage("No matching lessons found.");
    	}
    }
    
    /**
     * Allows the curator to review and modify previously
 * saved search terms without making another AI request.
 *
 * Changes are stored only after curator approval.
 * Canceling the dialog preserves the existing terms.
 *
 * Planned manual tests:
 * edit existing search terms
 * Cancel Search Term Changes.
     */
    protected static void performEditSearchTerms() {
    	LessonsLearned lesson = ViewCuratorLessons.list_Lessons.getSelectionModel().getSelectedItem();
    	if(lesson == null) {
    		showMessage("Select a lesson first.");
    		return;
    	}
    	
    	//load existing terms so the curator does not need to regenerate suggestions to make small changes
    	TextArea terms = new TextArea(lesson.getSearchTerms());
    	terms.setEditable(true);
    	terms.setWrapText(true);
    	terms.setPrefSize(450, 200);
    	
    	Alert review = new Alert(Alert.AlertType.CONFIRMATION);
    	
    	review.setTitle("Edit Search Terms");
    	review.setHeaderText("Review, add, edit, or remove search terms.");
    	review.getDialogPane().setContent(terms);
    	
    	//require approval before chanigng stored search metadata
    	if(review.showAndWait().orElse(ButtonType.CANCEL)
    			!= ButtonType.OK) {
    		return;
    	}
    	String approvedTerms = terms.getText().trim();
    	
    	if(approvedTerms.isEmpty()) {
    		showMessage("Enter at least one search term.");
    		return;
    	}
    	if(approvedTerms.length() > 2000) {
    		showMessage("Search terms cannot exceed 2000 characters.");
    		return;
    	}
    	boolean saved = ModelCuratorLessons.updateSearchTerms(
    			lesson.getLessonId(),
    			approvedTerms,
    			ViewCuratorLessons.theUser.getUserName());
    	
    	if(saved) {
    		ViewCuratorLessons.refreshLessons();
    		showMessage("Search terms saved successfully.");
    	} else {
    		showMessage("Unable to save search terms.");
    	}
    }
    
}