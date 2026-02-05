package com.simon.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class GameIntegrationTest {
    @Test
    void testGameScorePersistsToHighScores() throws Exception {
        Path tempFile = Files.createTempFile("simon-integration", ".txt");
        try {
            GameLogic logic = new GameLogic();
            logic.resetGame();
            HighScoreManager<Integer> manager = new HighScoreManager<>(
                tempFile,
                Integer::valueOf,
                Object::toString
            );

            playRound(logic);
            logic.nextRound();
            playRound(logic);

            int score = logic.getScore();
            manager.addScore(score);

            HighScoreManager<Integer> reloaded = new HighScoreManager<>(
                tempFile,
                Integer::valueOf,
                Object::toString
            );
            assertEquals(1, reloaded.getTopScores().size(), "Should persist one score");
            assertEquals(score, reloaded.getTopScores().get(0), "Persisted score should match");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    @Test
    void testMultipleGameScoresOrderAfterReload() throws Exception {
        Path tempFile = Files.createTempFile("simon-integration", ".txt");
        try {
            GameLogic logic = new GameLogic();
            HighScoreManager<Integer> manager = new HighScoreManager<>(
                tempFile,
                Integer::valueOf,
                Object::toString
            );

            logic.resetGame();
            playRound(logic);
            manager.addScore(logic.getScore());

            logic.nextRound();
            playRound(logic);
            manager.addScore(logic.getScore());

            HighScoreManager<Integer> reloaded = new HighScoreManager<>(
                tempFile,
                Integer::valueOf,
                Object::toString
            );
            List<Integer> scores = reloaded.getTopScores();
            assertEquals(2, scores.size(), "Should persist both scores");
            assertEquals(1, scores.get(0), "Highest score should be first");
            assertEquals(0, scores.get(1), "Lowest score should be second");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static void playRound(GameLogic logic) {
        for (GameColors color : logic.getSequence()) {
            assertTrue(logic.checkInput(color), "Expected input to match sequence");
        }
        assertTrue(logic.isRoundFinished(), "Round should finish after sequence input");
    }
}
