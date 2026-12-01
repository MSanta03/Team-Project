package guiContributorLessons;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import entityClasses.LessonsLearned;

/**
 * Provides an interactive AI writing interface for contributors.
 *
 * Supports Contributor Epic 1 through three writing tools:
 * finding examples, identifying critical information,
 * and expressing lessons clearly.
 *
 * Collects lesson information, requests AI-generated
 * suggestions, displays the results, and allows users
 * to review suggestions before applying them.
 *
 * Collaborates with ViewContributorLessons and
 * ContributorWritingAI to reuse existing lesson
 * information and validation mechanisms.
 *
 * AI requests are processed in the background to maintain
 * a responsive user interface.
 *
 * Manual tests:
 * MT-01 - Find Examples.
 * MT-02 - Identify Critical Information.
 * MT-03 - Improve Writing Clarity and Save.
 *
 * Supporting automated tests:
 * ContributorWritingAITestAutomation.testSuccessfulModes(),
 * testFailures(), testApplyRules(), and testLongResponse().
 *
 * @author Tam Bui
 */
public final class ContributorWritingDialog {
    private ContributorWritingDialog() { }

    /** Opens the writing dialog. Validated by KAN4-M1 through KAN4-M5. */
    public static void show() {
        LessonsLearned selected = ViewContributorLessons.selectedLesson;
        String originalTitle = ViewContributorLessons.field_Title.getText();
        TextArea target = ViewContributorLessons.area_Description;
        Dialog<Void> dialog = new Dialog<>();
        Window owner = target.getScene().getWindow();
        dialog.initOwner(owner);
        dialog.setTitle("AI Writing Tools");
        dialog.setHeaderText("Explore examples, identify missing information, or clarify your lesson.");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        ComboBox<String> modes = new ComboBox<>();
        modes.getItems().setAll("Find example ideas", "Identify critical information", "Express lesson clearly");
        modes.getSelectionModel().selectFirst();
        TextArea focus = new TextArea();
        focus.setPromptText("Optional question or additional focus (max 500 characters)");
        focus.setPrefRowCount(2);
        TextArea result = new TextArea();
        result.setWrapText(true);
        result.setEditable(false);
        result.setPrefRowCount(10);
        Button generate = new Button("Generate suggestion");
        Button apply = new Button("Apply rewrite to draft");
        apply.setDisable(true);
        Label status = new Label("Uses Groq AI. Review suggestions for accuracy.");
        status.setWrapText(true);
        VBox content = new VBox(8, new Label("Writing tool"), modes, focus, generate, status, result, apply);
        content.setPadding(new Insets(10));
        content.setPrefWidth(520);
        dialog.getDialogPane().setContent(content);
        final Task<?>[] active = new Task<?>[1];
        modes.valueProperty().addListener((obs, oldValue, newValue) -> { apply.setDisable(true); result.clear(); });
        focus.textProperty().addListener((obs, oldValue, newValue) -> { apply.setDisable(true); result.clear(); });
        generate.setOnAction(event -> {
            int index = modes.getSelectionModel().getSelectedIndex();
            if (index < 0) return;
            ContributorWritingAI.Mode mode = ContributorWritingAI.Mode.values()[index];
            String draft = target.getText();
            String question = focus.getText();
            apply.setDisable(true); result.clear();
            try { ContributorWritingAI.buildPrompt(mode, originalTitle, draft, question); }
            catch (IllegalArgumentException error) { status.setText(error.getMessage()); return; }
            // Disable controls while a background request runs to prevent mismatched results and a frozen GUI.
            generate.setDisable(true); modes.setDisable(true); focus.setDisable(true);
            status.setText("Generating suggestion using Groq AI...");
            Task<String> task = new Task<>() {
                @Override protected String call() throws Exception {
                    return new ContributorWritingAI().suggest(mode, originalTitle, draft, question);
                }
            };
            active[0] = task;
            task.setOnSucceeded(e -> {
                result.setText(task.getValue());
                status.setText("Review the suggestion. Nothing has been saved.");
                generate.setDisable(false); modes.setDisable(false); focus.setDisable(false);
                apply.setDisable(mode != ContributorWritingAI.Mode.CLEAR_EXPRESSION || target.isDisabled());
            });
            task.setOnFailed(e -> {
                status.setText("AI unavailable: " + task.getException().toString());
                task.getException().printStackTrace();
                generate.setDisable(false); modes.setDisable(false); focus.setDisable(false);
            });
            Thread worker = new Thread(task, "contributor-writing-ai");
            worker.setDaemon(true); worker.start();
        });
        apply.setOnAction(event -> {
            // Recheck permissions immediately before modifying the form; normal Save still performs database checks.
            boolean locked = target.isDisabled() || (selected != null && selected.isFieldLocked("description"));
            if (selected != ViewContributorLessons.selectedLesson) { status.setText("The selected lesson has changed."); return; }
            String error = ContributorWritingAI.checkApply(result.getText(), locked);
            if (!error.isEmpty()) { status.setText(error); return; }
            target.setText(result.getText());
            dialog.close();
        });
        dialog.setOnHidden(event -> { if (active[0] != null && active[0].isRunning()) active[0].cancel(); });
        dialog.showAndWait();
    }
}
