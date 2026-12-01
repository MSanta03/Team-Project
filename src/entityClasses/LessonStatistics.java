package entityClasses;

import java.util.List;
import java.util.Locale;

/*******
 * <p> Title: LessonStatistics Class. </p>
 * <p> Description: Combines experience measurements for Curator Epic 3.
 * Validated by LessonStatisticsTestAutomation. </p>
 */
public class LessonStatistics {
	/*******
	 * <p> Method: summarize() </p>
	 * <p> Description: Returns a read-only statistical summary of the selected lessons. </p>
	 * Tested by LessonStatisticsTestAutomation.
	 * @param ids selected lesson identifiers
	 * @param records available experience records
	 * @return count, average, minimum and maximum, or a no-data message
	 * @throws IllegalArgumentException for invalid selections or measurements
	 */
	public static String summarize(List<Integer> ids, List<LessonExperience> records) {
		if (ids == null || ids.size() < 2)
			throw new IllegalArgumentException("Select at least two different lessons.");
		for (Integer id : ids) {
			if (id == null || ids.indexOf(id) != ids.lastIndexOf(id))
				throw new IllegalArgumentException("Select at least two different lessons.");
		}
		if (records == null) throw new IllegalArgumentException("Missing experience records.");
		int count = 0;
		double timeTotal = 0;
		double effortAverage = 0;
		double timeMin = Double.POSITIVE_INFINITY;
		double effortMin = Double.POSITIVE_INFINITY;
		double timeMax = 0;
		double effortMax = 0;
		// Count individual experiences rather than averaging lesson averages, which would
		// give lessons with fewer experiences too much weight.
		for (LessonExperience record : records) {
			if (record == null) throw new IllegalArgumentException("Missing experience record.");
			if (!ids.contains(record.getLessonId())) continue;
			int time = record.getTimeTakenMinutes();
			double effort = record.getEffortUsed();
			if (time < 0 || effort < 0 || !Double.isFinite(effort))
				throw new IllegalArgumentException("Invalid time or effort measurement.");
			count++;
			timeTotal += time;
			// Keep a running average so large finite effort values cannot overflow a sum.
			effortAverage += (effort - effortAverage) / count;
			timeMin = Math.min(timeMin, time);
			timeMax = Math.max(timeMax, time);
			effortMin = Math.min(effortMin, effort);
			effortMax = Math.max(effortMax, effort);
		}
		if (count == 0) return "No experience records for the selected lessons.";
		return String.format(Locale.ROOT,
				"Records combined: %d%nTime (minutes): average %.2f, minimum %.2f, maximum %.2f%n" +
				"Effort: average %.2f, minimum %.2f, maximum %.2f",
				count, timeTotal / count, timeMin, timeMax, effortAverage, effortMin, effortMax);
	}
}
