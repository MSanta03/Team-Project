package guiCuratorLessons;

import java.util.ArrayList;

import java.util.List;
import entityClasses.LessonExperience;
import entityClasses.LessonStatistics;
import database.Database;
import entityClasses.LessonsLearnedList;

/*******
 * <p> Title: ModelCuratorLessons Class. </p>
 * <p> Description: Supplies the Curator GUI with lessons and lock operations. </p>
 * @version 1.00 2026-10-16 Initial TP2 implementation
 */
public class ModelCuratorLessons {

    /**
     * Constructs a ModelCuratorLessons object.
     */
    public ModelCuratorLessons() {
    }

    private static Database theDatabase = applicationMain.FoundationsMain.database;
    /**
     * <p> Method: getLessons(String username) </p>
     * <p> Description: Retrieves lessons for a Curator to review. </p>
     * @param username the logged-in Curator
     * @return lessons available for Curator review
     */
    protected static LessonsLearnedList getLessons(String username) {
        return theDatabase.getAllLessonsForCurator(username);
    }
    /**
     * <p> Method: setLocked() </p>
     * <p> Description: Changes the lock state of a lesson. </p>
     * @param id the lesson identifier
     * @param locked requested state
     * @param username curator
     * @return true when the lock state was changed
     */
    protected static boolean setLocked(int id, boolean locked, String username) {
        return theDatabase.setLessonLockedByCurator(id, locked, username);
    }
    /**
     * <p> Method: setFieldLocked() </p>
     * <p> Description: Changes the lock state of an individual lesson field. </p>
     * @param lessonId the lesson identifier
     * @param field the field to lock or unlock
     * @param locked true to lock the field; false to unlock it
     * @param username the logged-in Curator
     * @return true if the lock was updated; otherwise false
     */
    protected static boolean setFieldLocked(int lessonId, String field, boolean locked, String username) {
        return theDatabase.setLessonFieldLockedByCurator(
                lessonId, field, locked, username);
    }
/**
     * Saves an approved AI-refined lesson description
     * for Curator Epic 2.
     *
     * Delegates the update to the Database class to enforce
     * input validation, curator authorization, locking
     * restrictions, and stale-description protection.
     *
     * Separates database operations from the controller
     * to maintain the existing MVC architecture.
     *
     * Supporting automated tests:
     * CuratorAIEditTestAutomation.testSuccessfulUpdate(),
     * testLockedLesson(), testLockedDescription(),
     * testUnauthorizedUser(), testStaleDescription(),
     * and testInvalidDescription().
     *
     * Related manual tests: MT-04 and MT-05.
     *
     * @param lessonId identifier of the lesson
     * @param original original lesson description
     * @param revised approved revised description
     * @param username username of the curator
     * @return true if the update succeeds; otherwise false
     */
    protected static boolean updateDescription(
            int lessonId, String original,
            String revised, String username) {

        // Reuse database-level validation to keep permission
        // and lock enforcement independent of the GUI.
    	// Centralize update restrictions in the database layer
    	// to maintain consistent validation and authorization.
        return theDatabase.updateDescriptionByCurator(
                lessonId, original, revised, username);
    }

    /**
     * <p> Method: mergeExperiences() </p>
     * <p> Description: Retrieves and summarizes selected lessons for Epic 3. </p>
     * Validated by the Curator merge manual test.
     * @param ids selected lesson IDs
     * @param username current Curator
     * @return merged statistics
     */
    protected static String mergeExperiences(List<Integer> ids, String username) {
        List<LessonExperience> records = new ArrayList<LessonExperience>();
        for (int id : ids) records.addAll(theDatabase.getLessonExperiencesForCurator(id, username));
        return LessonStatistics.summarize(ids, records);
    }
    /**
     * <p> Method: getExperiences() </p>
     * <p> Description: Returns the recorded experiences for a lesson. </p>
     * @param lessonId the selected lesson
     * @param username the owner
     * @return recorded experiences
     */
    protected static List<LessonExperience> getExperiences(int lessonId, String username) {
        return theDatabase.getLessonExperiences(lessonId, username, true);
    }
    
    /**
     * <p> Method: addExperience() </p>
     * <p> Description: Saves an experience associated with a lesson. </p>
     * @param experience an experience record
     * @param username the owner
     * @return true when saved
     */
    protected static boolean addExperience(LessonExperience experience, String username) {
        return theDatabase.addLessonExperience(experience, username);
    }
    
    /**
     * <p> Method: setExperienceVisibility() </p>
     * <p> Description: Updates the visibility of lesson experience </p>
     * 
     * @param experience an experience record
     * @param username the curator editing the visibility
     * @param visibility the new visibility of the experience record
     * @return true when updated
     */
    protected static boolean setExperienceVisibility(LessonExperience experience, String username, boolean visibility) {
    	return theDatabase.setLessonExperienceVisible(experience.getLessonId(), experience.getExperienceId(), visibility, username);
    }
    
    /**
     * Saves approved search terms for a selected lesson
     * 
     * Delegates database operations to the Database class
     * to maintain the existing MVC architecture.
     * 
     * @param lessonId the selected lesson identifier
     * @param searchTerms the approved search terms
     * @param username the logged-in curator
     * @return true if the search terms were saved
     * 
     * planned test: testSaveSearchTerms()
     */
    protected static boolean updateSearchTerms(
    		int lessonId, String searchTerms, String username) {
    	return theDatabase.updateSearchTermsByCurator(lessonId, searchTerms, username);
    }
    
    /**
     * Retrieves accessible lessons matching a search keyword.
     * 
     * @param username the logged-in curator
     * @param keyword the search keyword
     * @return matching lessons
     * 
     * Planned test: testCuratorSearch()
     */
    protected static LessonsLearnedList searchLessons(
    		String username, String keyword) {
    	return theDatabase.searchCuratorLessons(
    			username, keyword);
    }
    
}
