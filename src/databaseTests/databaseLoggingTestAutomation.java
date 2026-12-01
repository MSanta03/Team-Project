package databaseTests;

import java.sql.SQLException;

import database.Database;
import entityClasses.User;
import entityClasses.LessonsLearned;

public class databaseLoggingTestAutomation {

	static Database database = new Database();
	static final String username = "autotest";
	static String password = "!Password01";
	
	public static void main(String[] args) {
		try {
			database.connectToDatabase();
			
			userRegisterTest();
			newLessonTest();
			deleteUserTest();
		} catch (SQLException e) {
			System.out.println("***Failure*** The database could not be opened for testing.");
			e.printStackTrace();
		} finally {
			database.closeConnection();
		}
	}
	
	private static void userRegisterTest() {
		User user = new User(username, password, "", "", "", "", "", false, true, false);
		try {
			database.register(user);
		} catch (SQLException e) { }
	}
	
	private static void newLessonTest() {
		LessonsLearned lesson = new LessonsLearned("autotest", "this is an auto test", "General", "test", "autotest");
		database.createLesson(lesson);
	}
	
	private static void deleteUserTest() {
		database.deleteUser(username);
	}
}
