package game.scoring.test.service;

import game.scoring.test.TimeScope;
import game.scoring.test.dto.response.LeaderboardDetailResponse;
import game.scoring.test.dto.response.LeaderboardResponse;
import game.scoring.test.util.GameCacheStorer;
import game.scoring.test.constants.GameConstant;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

//@Service
public class GameService {
    private GameCacheStorer storer;
    public GameService() {
        storer = new GameCacheStorer();
    }

    /**
     * logic to retrieve cache data for list leaderboards
     * @return leaderboard response
     */
    public LeaderboardResponse getLeaderboard() {
        Map<String, Map<String, Object>> data = storer.getLeaderboardData();
        return mapGameResponse(data);
    }

    /**
     * logic to retrieve cache data for list leaderboards
     * @return leaderboard response
     */
    public LeaderboardResponse getLeaderboard(TimeScope scope) throws Exception {
        Map<String, Map<String, Object>> data = storer.getLeaderboardData(scope);
        return mapGameResponse(data);
    }

    /**
     * logic to retrieve cache data for whole submission in game
     * @return leaderboard response
     */
    public LeaderboardResponse getGameData() throws Exception {
        Map<String, Map<String, Object>> data = storer.getGameData();
        return mapGameResponse(data);
    }

    /**
     * logic to retrieve cache data for game submission based on scope
     * @return leaderboard response
     */
    public LeaderboardResponse getGameData(TimeScope scope) throws Exception {
        Map<String, Map<String, Object>> data = storer.getGameData(scope);
        return mapGameResponse(data);
    }

    /**
     * method for storing user's score
     * @param nickname, key cache
     * @param score, value cache
     * @throws Exception, if passing the invalid value
     */
    public void storeData(String nickname, int score) throws Exception {
       storer.putKeyValue(nickname, score, null);
    }

    /**
     * method for storing user's score
     * @param nickname, user nickname
     * @param score, game score
     * @param submissionDate, date submission
     * @throws Exception, if passing the invalid value
     */
    public void storeData(String nickname, int score, LocalDate submissionDate) throws Exception {
        storer.putKeyValue(nickname, score, submissionDate);
    }

    private LeaderboardResponse mapGameResponse(Map<String, Map<String, Object>> data) {
        LeaderboardResponse response = new LeaderboardResponse();

        List<LeaderboardDetailResponse> listDetail = new ArrayList<>();

        // iterate and mapping detail response from cache
        Iterator<Map.Entry<String, Map<String, Object>>> iterator = data.entrySet().iterator();
        while (iterator.hasNext()) {
            LeaderboardDetailResponse detail = new LeaderboardDetailResponse();

            // key: nickname
            // value: score
            Map.Entry<String, Map<String, Object>> keyValue = iterator.next();

            detail.setScore((int)keyValue.getValue().get(GameConstant.KEY_SCORE));
            detail.setNickname(keyValue.getKey());
            detail.setSubmissionTime((LocalDate) keyValue.getValue().get(GameConstant.KEY_SUBMIT_TIME));
            listDetail.add(detail);
        }
        response.setData(listDetail);

        return response;
    }
}
