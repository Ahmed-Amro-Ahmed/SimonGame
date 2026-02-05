package com.simon.game;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class HighScoreManagerTest {
    @Test
    void testTop10Logic() throws Exception {
        Path tempFile = Files.createTempFile("simon-scores", ".txt");
        try {
            HighScoreManager<Integer> manager = new HighScoreManager<>(
                tempFile,
                Integer::valueOf,
                Object::toString
            );

            for (int i = 0; i < 12; i++) {
                manager.addScore(i);
            }

            assertEquals(10, manager.getTopScores().size(), "Should only keep top 10 scores");
            assertEquals(11, manager.getTopScores().get(0), "First score should be the highest (11)");
            assertEquals(2, manager.getTopScores().get(9), "10th score should be 2");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}
