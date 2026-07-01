package game;

import javax.swing.JLabel;

public class ScoreManager {

    // =========================================
    // SCORE
    // =========================================
    private int score = 0;

    private static int highScore = 0;

    // =========================================
    // LABELS
    // =========================================
    private JLabel scoreLabel;

    private JLabel bestLabel;

    // =========================================
    // CONSTRUCTOR
    // =========================================
    public ScoreManager(
            JLabel scoreLabel,
            JLabel bestLabel
    ) {

        this.scoreLabel = scoreLabel;

        this.bestLabel = bestLabel;

        updateLabels();
    }

    // =========================================
    // UPDATE SCORE
    // =========================================
    public void addScore(int amount) {

        score += amount;

        if (score > highScore) {

            highScore = score;
        }

        updateLabels();
    }

    // =========================================
    // RESET
    // =========================================
    public void reset() {

        score = 0;

        updateLabels();
    }

    // =========================================
    // UPDATE LABELS
    // =========================================
    private void updateLabels() {

        if (scoreLabel != null) {

            scoreLabel.setText(
                    "SCORE: "
                            + String.format(
                                    "%05d",
                                    score
                            )
            );
        }

        if (bestLabel != null) {

            bestLabel.setText(
                    "BEST SCORE: "
                            + String.format(
                                    "%05d",
                                    highScore
                            )
            );
        }
    }

    // =========================================
    // GETTERS
    // =========================================
    public int getScore() {

        return score;
    }

    public int getHighScore() {

        return highScore;
    }
}
