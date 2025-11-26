package game.scoring.test.dto.response;

import java.util.List;

public class LeaderboardResponse {
    private List<LeaderboardDetailResponse> data;

    public List<LeaderboardDetailResponse> getData() {
        return data;
    }

    public void setData(List<LeaderboardDetailResponse> data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "data=" + data;
    }
}
