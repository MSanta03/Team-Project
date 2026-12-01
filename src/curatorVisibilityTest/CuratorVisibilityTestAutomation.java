package curatorVisibilityTest;

import java.sql.SQLException;
import java.util.List;

import database.Database;
import entityClasses.LessonsLearned;
import entityClasses.LessonExperience;

/**
 * <p> Title: CuratorVisibilityTestAutomation Class </p>
 * 
 * <p> Description: This class is automation testbed that runs test relating to the phase three 
 * curator epic about setting the visibility of experience information. This class simply houses 
 * the methods to tests this functionality. </p>
 * 
 * <p> Copyright: Marcy Santana © 2026 </p>
 * 
 * @author Marcy Santana
 * @version 1.00	2026-11-9 Initial implementation for HW3
 */
public class CuratorVisibilityTestAutomation {
	
	private static Database database = new Database();
	private static final String curatorUser = "curator"; 
	private static final String contributorUser = "test";
	private static final String whatWasDone = "A test was implemented";
	
	private static int lessonID = 0;
	private static int experienceID = -1;
	
	/**
	 * <p> Method: main(String[] args) </p>
	 * 
	 * <p> Description: Runs the automated test methods and displays pass/fail results of each test </p>
	 * 
	 * @param args command-line arguments; not-used.
	 */
	public static void main(String[] args) {
		try {
			database.connectToDatabase();
			
			// get a valid lesson id.
			List<LessonsLearned> lessons = database.getLessonsForContributor(contributorUser).getLessons();
			lessonID = lessons.get(0).getLessonId();
			
			// get the corresponding experience id for the experience were testing.
			LessonExperience experience = new LessonExperience(lessonID, whatWasDone, "I coded it", 60, 8.0, true, curatorUser);
			database.addLessonExperience(experience, contributorUser);
			List<LessonExperience> experiences = database.getLessonExperiences(lessonID, contributorUser, true);
			for (LessonExperience xp : experiences) {
				if (xp.getWhatWasDone().equals(whatWasDone)) {
					experienceID = xp.getExperienceId();
					break;
				}
			}
						
			performExperienceNotVisibleTest();
			performExperienceVisibleTest();
			performContributorVisibilityUpdateTest();
			performNoInvisibleExperiencesTest();
		} catch (SQLException e) {
			System.out.println("***Failure*** The database could not be opened for testing.");
			e.printStackTrace();
		} finally {
			database.closeConnection();
		}
	}
	
	/**
	 * <p> Method: performExperienceVisibleTest() </p>
	 * 
	 * <p> Description: Sets a lessons first experience to visible, updates the database, and checks to make sure
	 * it was set to visible. </p>
	 * 
	 */
	private static void performExperienceVisibleTest() {
		database.setLessonExperienceVisible(lessonID, experienceID, true, curatorUser);

		List<LessonExperience> experiences = database.getLessonExperiences(lessonID, curatorUser, true);
		for (LessonExperience experience : experiences) {
			if (!experience.getIsVisible() && experience.getExperienceId() == experienceID) {
				System.out.println("Make Experience Visible Test Failed! The experience was set to visible");
				return;
			}
		}
		
		System.out.println("Make Experience Visible Test Passed! The experience was set to visible.");
	}
	
	/**
	 * <p> Method: performExperienceNotVisibleTest() </p>
	 * 
	 * <p> Description: Sets a lesson's first experience to invisible, updates the database, and checks to make sure
	 * it was set to invisible. </p>
	 */
	private static void performExperienceNotVisibleTest() {
		database.setLessonExperienceVisible(lessonID, experienceID, false, curatorUser);
		
		List<LessonExperience> experiences = database.getLessonExperiences(lessonID, curatorUser, true);
		for (LessonExperience experience : experiences) {
			if (experience.getIsVisible() && experience.getExperienceId() == experienceID) {
				System.out.println("Make Experience Invisible Test Failed! The experience was not set to not visible");
				return;
			}
		}
		
		System.out.println("Make Experience Invisible Test Passed! The experience was set to not visible.");
	}
	
	/**
	 * <p> Method: performContributorVisibilityUpdateTest() </p>
	 * <p> Description: This test ensures that a contributor user is unable to update the visibility
	 * of experience information for their lessons, as this privilege is only applied to curators. The
	 * test will attempt to update the experience's visibility, and then check it by querying the database and reading
	 * the visibility <p>
	 */
	private static void performContributorVisibilityUpdateTest() {
		database.setLessonExperienceVisible(lessonID, experienceID, false, contributorUser);
		
		List<LessonExperience> experiences = database.getLessonExperiences(lessonID, contributorUser, true);
		LessonExperience experience = null;
		for (LessonExperience xp : experiences) {
			if (xp.getExperienceId() == experienceID) {
				experience = xp;
				break;
			}
		}
		
		if (experience.getIsVisible()) {
			System.out.println("Contributor Update Visibility Test Passed! Contributor successfully failed to update experience visibility.");
		} else {
			System.out.println("Contirbutor Update Visibility Test Failed! Contributor was able to update experience visibility.");
		}
	}
	
	/**
	 * <p> Method: performNoInvisibleExperiencesTest </p>
	 * <p> Description: This test ensures that a contributor will never see an experience that is meant to be 
	 * marked as invisible. Contributors can only see experience information that is marked visible, so all experinces
	 * that they have created, and all those that curators allow them to see. </p>
	 */
	private static void performNoInvisibleExperiencesTest() {		
		List<LessonExperience> experiences = database.getLessonExperiences(lessonID, contributorUser, false);
		for (LessonExperience xp : experiences) {
			if (!xp.getIsVisible()) {
				System.out.println("No Invisible Experiences Test Failed! Contributor user gathered experiences that weren't meant to be visible!");
				return;
			}
		}
		
		System.out.println("No Invisible Experiences Test Passed! The Contributor only gathered visible experience information.");
	}
}
