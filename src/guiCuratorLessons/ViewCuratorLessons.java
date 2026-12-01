package guiCuratorLessons;

import entityClasses.LessonExperience;
import entityClasses.LessonsLearned;
import entityClasses.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.text.Font;
import javafx.scene.shape.Line;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/*******
 * <p> Title: ViewCuratorLessons Class. </p>
 * <p> Description: JavaFX Curator lesson review page. The Curator can inspect lessons
 * from all contributors and lock or unlock entire lessons. More detailed Curator epics,
 * including private Curator additions, are planned for TP3. Field-level locking is available here. </p>
 * @version 1.00 2026-10-16 Initial TP2 implementation
 * @version 2.00 2026-11-20 TP3 Epic 4 Implementation
 */
public class ViewCuratorLessons {

    /**
     * Constructs a ViewCuratorLessons object.
     *  * <p>TP3 Enhancement - Curator Epic 2:</p>
 *
 * <p>Provides access to AI-assisted lesson description
 * refinement through the AI Edit &amp; Refine button.</p>
 *
 * <p>Collaborates with ControllerCuratorLessons to allow
 * curators to review AI-generated suggestions before
 * approving or rejecting changes.</p>
 *
 * <p>This enhancement maintains the existing MVC
 * architecture and respects lesson locking, field
 * protection, and curator authorization.</p>
 *
 * <p>Related manual tests: MT-04, MT-05, MT-06,
 * and MT-07.</p>
 *
 * <p>Supporting automated tests are provided by
 * CuratorAIEditTestAutomation and
 * ContributorWritingAITestAutomation.</p>
     */
    public ViewCuratorLessons() {
    }

    // Attributes used by the lesson management page.
    protected static Stage theStage;
    protected static User theUser;
    protected static LessonsLearned selectedLesson = null;
    protected static LessonExperience selectedExperience = null;
    protected static ListView<LessonsLearned> list_Lessons = new ListView<LessonsLearned>();
    private static TextArea area_Details = new TextArea();
    private static ComboBox<String> box_Field = new ComboBox<String>();
    protected static TextArea area_What = new TextArea();
    protected static TextArea area_How = new TextArea();
    protected static TextField field_Minutes = new TextField();
    protected static TextField field_Effort = new TextField();
    protected static CheckBox visibility_Toggle = new CheckBox();
    protected static Label createdBy_Label = new Label();
    protected static ListView<LessonExperience> list_Experiences = new ListView<LessonExperience>();
    protected static TextField field_Search = new TextField();

    /*******
     * <p> Method: displayCuratorLessons(Stage ps, User user) </p>
     * <p> Description: Displays the Curator lesson review page. </p>
     * @param ps the JavaFX stage
     * @param user the logged-in Curator
     */
    public static void displayCuratorLessons(Stage ps, User user) {
        theStage = ps;
        theUser = user;
        list_Lessons = new ListView<LessonsLearned>();
        list_Lessons.setCellFactory((_) -> new ListCell<LessonsLearned>() {
            @Override protected void updateItem(LessonsLearned lesson, boolean empty) {
                super.updateItem(lesson, empty);
                setText(empty || lesson == null ? null : lesson.getTitle() + " - " +
                        lesson.getCreatedBy() + (lesson.getLocked() ? " (Locked)" : ""));
            }
        });
        list_Lessons.getSelectionModel().selectedItemProperty().addListener((_, _, lesson) -> {
            selectedLesson = lesson;

        	
        	clearExperience();
        	
            if (lesson == null) area_Details.clear();
            else area_Details.setText("Title: " + lesson.getTitle() + "\nContributor: " +
                    lesson.getCreatedBy() + "\nCategory: " + lesson.getCategory() +
                    "\nTags: " + lesson.getTags() + 
                    "\nSearch Terms: " + lesson.getSearchTerms() +
                    "\nLocked: " + lesson.getLocked() +
                    "\nLocked fields: " + lesson.getLockedFields() +
                    "\n\n" + lesson.getDescription());
            
            refreshExperiences();
        });
        area_Details.setEditable(false);
        area_Details.setWrapText(true);
        Button button_Lock = new Button("Lock Lesson");
        button_Lock.setOnAction((_) -> ControllerCuratorLessons.performLock(true));
        Button button_Unlock = new Button("Unlock Lesson");
        button_Unlock.setOnAction((_) -> ControllerCuratorLessons.performLock(false));
        box_Field.getItems().setAll("title", "description", "category", "tags");
        box_Field.setValue("title");
        Button button_LockField = new Button("Lock Field");
        button_LockField.setOnAction((_) -> ControllerCuratorLessons.performFieldLock(box_Field.getValue(), true));
        Button button_UnlockField = new Button("Unlock Field");
        button_UnlockField.setOnAction((_) -> ControllerCuratorLessons.performFieldLock(box_Field.getValue(), false));
        // Delegate AI refinement to the controller to keep
     // business logic separate from the user interface.
        Button button_AI = new Button("AI Edit & Refine");
        button_AI.setOnAction(event -> ControllerCuratorLessons.performAIEdit());
        //Delegate search term generation to the controller
        //to maintain separation between the GUI and AI logic
        Button button_SearchTerms = new Button("Generate Search Terms");
        button_SearchTerms.setOnAction(event -> ControllerCuratorLessons.performAISearchTerms());
        //allow curators to modify stored terms without requiring another external AI request
        Button button_EditSearchTerms = new Button("Edit Search Terms");
        button_EditSearchTerms.setOnAction(event -> ControllerCuratorLessons.performEditSearchTerms());
        field_Search.clear();
        field_Search.setPromptText("Search lessons...");
        Button button_Search = new Button("Search");
        button_Search.setOnAction(event -> ControllerCuratorLessons.performSearch());
        field_Search.setOnAction(event -> ControllerCuratorLessons.performSearch());
        Button button_ClearSearch = new Button("Clear");
        button_ClearSearch.setOnAction(event -> {
        	field_Search.clear();
        	refreshLessons();
        });
        Button button_Merge = new Button("Merge Time and Effort");
        button_Merge.setOnAction(event -> ControllerCuratorLessons.performMerge());
        area_What.setPrefRowCount(2);
        area_How.setPrefRowCount(2);
        list_Experiences = new ListView<LessonExperience>();
        list_Experiences.setPrefHeight(90);
        list_Experiences.setCellFactory((_) -> new ListCell<LessonExperience>() {
            @Override protected void updateItem(LessonExperience item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getWhatWasDone() + " (" +
                        item.getTimeTakenMinutes() + " minutes, effort " + item.getEffortUsed() + ")");
            }
        });
        // Selecting a saved experience shows its complete details without changing the record.
        list_Experiences.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
            if (newValue == null) {
                return;
            }
            
            selectedExperience = newValue;
            
            area_What.setText(newValue.getWhatWasDone());
            area_How.setText(newValue.getHowItWasDone());
            field_Minutes.setText(Integer.toString(newValue.getTimeTakenMinutes()));
            field_Effort.setText(Double.toString(newValue.getEffortUsed()));
            createdBy_Label.setText("Created By: " + newValue.getCreatedBy());
            visibility_Toggle.setSelected(newValue.getIsVisible());
            
            setExperienceReadOnly(true);
            // if the curator is the one who added the experience information, they're allowed to update its visibility.
            visibility_Toggle.setDisable(newValue.getCreatedBy() == null || !(newValue.getCreatedBy().equals(theUser.getUserName())));
        });
        
        // whenever the visibility changes, update the database.
        visibility_Toggle.setOnAction(_ -> {
        	if (selectedExperience == null) {
        		return;
        	}
        	        	
        	System.out.println(visibility_Toggle.isSelected());
        	
        	ModelCuratorLessons.setExperienceVisibility(selectedExperience, theUser.getUserName(), visibility_Toggle.isSelected());
        	refreshExperiences();
        });
        
        Button button_NewExperience = new Button("New Experience");
        button_NewExperience.setOnAction((_) -> clearExperience());
        Button button_Experience = new Button("Add Experience");
        button_Experience.setOnAction((_) -> ControllerCuratorLessons.performExperience());
        
        Button button_Back = new Button("Back to Curator Home");
        button_Back.setOnAction((_) -> guiRole2.ViewRole2Home.displayRole2Home(theStage, theUser));
        // Match the original Foundations role home page: title, user, separators, and footer.
        double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
        double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;
        Pane root = new Pane();
        Label pageTitle = new Label("Curator Lessons");
        pageTitle.setFont(Font.font("Arial", 28));
        pageTitle.setPrefWidth(width);
        pageTitle.setAlignment(Pos.CENTER);
        pageTitle.setLayoutY(5);
        Label userDetails = new Label("User: " + user.getUserName());
        userDetails.setFont(Font.font("Arial", 20));
        userDetails.setLayoutX(20);
        userDetails.setLayoutY(55);
        Button accountUpdate = new Button("Account Update");
        accountUpdate.setFont(Font.font("Dialog", 18));
        accountUpdate.setPrefWidth(170);
        accountUpdate.setLayoutX(width - 190);
        accountUpdate.setLayoutY(45);
        accountUpdate.setOnAction((_) -> guiUserUpdate.ViewUserUpdate.displayUserUpdate(theStage, theUser));
        Line topLine = new Line(20, 95, width - 20, 95);
        Line bottomLine = new Line(20, height - 75, width - 20, height - 75);
        Label lessonsHeading = new Label("All Contributor Lessons");
        lessonsHeading.setFont(Font.font("Arial", 17));
        list_Lessons.setPrefHeight(160);
        area_Details.setPrefHeight(165);
        VBox content = new VBox(10, lessonsHeading,
        		new HBox(10, field_Search, button_Search, button_ClearSearch),
        		list_Lessons, area_Details,
        		new HBox(10, button_Lock, button_Unlock, button_AI),
        		new HBox(10, button_SearchTerms, button_EditSearchTerms),
                new HBox(10, new Label("Field"), box_Field, button_LockField, button_UnlockField, button_Merge),
                new Separator(), new Label("Experience Using This Lesson"), new Label("What was done"),
                area_What, new Label("How it was done"), area_How,
                new HBox(10, new Label("Minutes"), field_Minutes, new Label("Effort"), field_Effort),
                new HBox(10, new Label("Visibility"), visibility_Toggle),
                new HBox(10, createdBy_Label),
                new HBox(10, button_NewExperience, button_Experience), new Label("Previous Experiences"), list_Experiences);
        content.setPadding(new Insets(12));
        ScrollPane scroll = new ScrollPane(content);
        scroll.setLayoutX(20);
        scroll.setLayoutY(110);
        scroll.setPrefWidth(width - 40);
        scroll.setPrefHeight(height - 200);
        scroll.setFitToWidth(true);
        button_Back.setFont(Font.font("Dialog", 18));
        button_Back.setPrefWidth(280);
        button_Back.setLayoutX(20);
        button_Back.setLayoutY(height - 60);
        root.getChildren().addAll(pageTitle, userDetails, accountUpdate, topLine,
                scroll, bottomLine, button_Back);
        theStage.setTitle("CSE 360 Foundations: Curator Lessons");
        theStage.setScene(new Scene(root, width, height));
        theStage.show();
        refreshLessons();
    }
    /** <p> Method: refreshLessons() </p> <p> Description: Reloads the lessons after a change. </p> */
    protected static void refreshLessons() {
    	clearExperience();
    	
        list_Lessons.getItems().setAll(ModelCuratorLessons.getLessons(theUser.getUserName()).getLessons());
        area_Details.clear();
        
        refreshExperiences();
    }
    
    /** <p> Method: refreshExperiences() </p>
     * <p> Description: Lists the saved experience objects for the selected lesson. Keeping
     * the objects in the list allows the Contributor to view all saved fields. </p> */
    protected static void refreshExperiences() {
        list_Experiences.getItems().clear();
        if (selectedLesson == null) {
            return;
        }
        list_Experiences.getItems().setAll(ModelCuratorLessons.getExperiences(
                selectedLesson.getLessonId(), selectedLesson.getCreatedBy()));
    }
    
    /** <p> Method: setExperienceReadOnly(boolean readOnly) </p>
     * <p> Description: Prevents saved experience details from being edited in the new
     * experience form. The New Experience button enables the fields again. </p>
     * @param readOnly true when viewing a saved experience
     */
    private static void setExperienceReadOnly(boolean readOnly) {
        area_What.setEditable(!readOnly);
        area_How.setEditable(!readOnly);
        field_Minutes.setEditable(!readOnly);
        field_Effort.setEditable(!readOnly);
        visibility_Toggle.setDisable(readOnly);
    }

    /** <p> Method: clearExperience() </p>
     * <p> Description: Clears the experience fields and prepares a new entry. </p> */
    protected static void clearExperience() {
        list_Experiences.getSelectionModel().clearSelection();
        setExperienceReadOnly(false);
        area_What.clear(); area_How.clear(); field_Minutes.clear(); field_Effort.clear(); visibility_Toggle.setSelected(false); createdBy_Label.setText("");
        selectedExperience = null;
    }
}
