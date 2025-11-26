package game.scoring.test.util;

import game.scoring.test.TimeScope;
import game.scoring.test.constants.GameConstant;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class GameCacheStorer {

    // keep the largest score for users based on config
    // key: nickname of the user
    // value: score
    // submission date: Local Date

    // storing leaderboard
    Map<String, Map<String, Object>> gameLeaderboard = new ConcurrentHashMap<>();

    // storing whole game user
    Map<String, Map<String, Object>> gameCache = new ConcurrentHashMap<>();

    /**

     * @param key, nickname
     * @param value, score
     */
    public void putKeyValue(String key, int value, LocalDate date) throws Exception {
        // NOTE:
        //      if gameLeaderboard size < 3, put data
        //      otherwise, evict/remove the smallest data, then put the score of user

        // handling input
        if (value <= 0) {
            throw new Exception(GameConstant.MESSAGE_INVALID_SCORE);
        }

        if (gameLeaderboard.size() < GameConstant.LEADERBOARD_COUNT) {
            // update cache data
            updateAllCache(key, value, date);
        } else {
            // NOTE:
            // if nickname has score:
            //      if new value greater than previous one, update data
            //      otherwise, do nothing
            // otherwise, evict the smallest one before adding
            if (gameLeaderboard.containsKey(key)) {
                Map<String, Object> previousScore = gameLeaderboard.get(key);
                if (value > (int)previousScore.get(GameConstant.KEY_SCORE)) {
                    // update cache data
                    updateAllCache(key, value, date);
                }
            } else {
                Iterator<Map.Entry<String, Map<String, Object>>> iterator = gameLeaderboard.entrySet().iterator();

                int minValue = Integer.MAX_VALUE;
                String removedKeyCache = null;

                while (iterator.hasNext()) {
                    Map.Entry<String, Map<String, Object>> keyValue = iterator.next();
                    int userScore = (int)keyValue.getValue().get(GameConstant.KEY_SCORE);
                    // update minimum
                    if (minValue > userScore) {
                        minValue = userScore;
                        removedKeyCache = keyValue.getKey();
                    }
                }

                // evict key and put the new value
                if (removedKeyCache != null) {
                    System.out.println("Removing nickname = " + removedKeyCache);
                    gameLeaderboard.remove(removedKeyCache);
                    updateAllCache(key, value, date);
                }
            }
        }

    }

    /**
     update all cache: game cache and leaderboard cache
     */
    private void updateAllCache(String key, int score, LocalDate date) {

        Map<String, Object> cacheData = new HashMap<>();
        // add nickname and time before update cache
        cacheData.put(GameConstant.KEY_SCORE, score);
        cacheData.put(GameConstant.KEY_SUBMIT_TIME, (date!=null ? date : LocalDate.now()));

        gameLeaderboard.put(key, cacheData);
        gameCache.put(key, cacheData);
    }

    /**
     get leaderboard data
     */
    public Map<String, Map<String, Object>> getLeaderboardData() {
        return gameLeaderboard;
    }

    /**
     get whole game data
     */
    public Map<String, Map<String, Object>> getGameData() {
        return gameCache;
    }

    /**
     get game data filtered by scope time
     * @param scope, TimeScope
     * @return game cache
     */
    public Map<String, Map<String, Object>> getGameData(TimeScope scope) throws Exception {
        return getFilteredCacheByScope(gameCache, scope);
    }

    /**
     get leaderboard filtered by scope time
     * @param scope, TimeScope
     * @return game cache
     */
    public Map<String, Map<String, Object>> getLeaderboardData(TimeScope scope) throws Exception {
        return getFilteredCacheByScope(gameLeaderboard, scope);
    }

    /**
     logic get cache data filter by time scope
     * @param cache, either game cache or leaderboard cache
     * @param scope, based on TimeScope class
     * @return filtered cache data
     * @throws Exception, when scope not found
     */
    private Map<String, Map<String, Object>> getFilteredCacheByScope(Map<String, Map<String, Object>> cache, TimeScope scope) throws Exception {
        LocalDate filterDateAfter = LocalDate.now();
        LocalDate filterDateBefore = LocalDate.now().plusDays(1);
        switch (scope) {
            case DAY:
                filterDateAfter = filterDateAfter.minusDays(1);
                filterDateBefore = LocalDate.now().plusDays(1);
                break;
            case WEEK:
                filterDateAfter = filterDateAfter.minusWeeks(1);
                break;
            case MONTH:;
                filterDateAfter = filterDateAfter.minusMonths(1);
                break;
            case YEAR:
                filterDateAfter = filterDateAfter.minusYears(1);
                break;
            default:
                throw new Exception(GameConstant.MESSAGE_INVALID_TIME_SCOPE);
        }

        LocalDate finalFilterDateAfter = filterDateAfter;
        LocalDate finalFilterDateBefore = filterDateBefore;
        return cache.entrySet().stream()
                .filter(entry -> (
                        // after filter date
                        ((LocalDate)entry.getValue().get(GameConstant.KEY_SUBMIT_TIME)).isAfter(finalFilterDateAfter)) &&
                        // and before tomorrow
                        ((LocalDate)entry.getValue().get(GameConstant.KEY_SUBMIT_TIME)).isBefore(finalFilterDateBefore)
                )
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
