package game.scoring.test.dto.response;

import java.time.LocalDate;

public class LeaderboardDetailResponse {
    private String nickname;
    private int score;
    private LocalDate submissionTime;

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public LocalDate getSubmissionTime() {
        return submissionTime;
    }

    public void setSubmissionTime(LocalDate submissionTime) {
        this.submissionTime = submissionTime;
    }

    @Override
    public String toString() {
        return "[" +
                "nickname='" + nickname + '\'' +
                ", score=" + score +
                ", submission-time=" + submissionTime +
                ']';
    }
}
