package game.scoring.test;

import game.scoring.test.service.GameService;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.LocalDate;

@SpringBootApplication
public class TestApplication {
	/**
	 application for calculate and retrieve leaderboard, retrieve game played by users
	 * @param args, arguments
	 * @throws Exception, exception class
	 */

	public static void main(String[] args) throws Exception {

		// initiate object service
		GameService service = new GameService();

		// printing leaderboard
		System.out.println("initiate leaderboard: " + service.getLeaderboard());

		service.storeData("Bob", 100);
		service.storeData("Tim", 500);
		// should printing 2 data, and bob should be 500 and tim = 100
		System.out.println("\nleaderboard 1: " + service.getLeaderboard());

		service.storeData("Bob", 700);
		// should printing 2 data, and bob should be 700
		System.out.println("\nleaderboard 2: " + service.getLeaderboard());

		// should printing 3 data
		service.storeData("Timus", 200);
		System.out.println("\nleaderboard 3: " + service.getLeaderboard());

		service.storeData("Michael", 300);
		// should printing 3 data, timus should be removed
		System.out.println("\nleaderboard 4: " + service.getLeaderboard());

		// try adding the highest Timus's score on yesterday to overwrite the data
		service.storeData("Timus", 500, LocalDate.now().minusDays(1));
		// should printing 3 data, timus still printed for all leaderboard
		System.out.println("\nleaderboard 5: " + service.getLeaderboard());

		// should printing 2 data, timus did not printed for today leaderboard (timus biggest score on yesterday)
		System.out.println("\nleaderboard 6: " + service.getLeaderboard(TimeScope.DAY));

		System.out.println("\nTODAY GAME SUBMISSION: " + service.getGameData(TimeScope.DAY));
		System.out.println("\nALL GAME SUBMISSION: " + service.getGameData());
	}

}
