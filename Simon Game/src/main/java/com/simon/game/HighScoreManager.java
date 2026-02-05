package com.simon.game;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public class HighScoreManager<T extends Number & Comparable<T>> {
    private final List<T> scores = new ArrayList<>();
    private final Path storagePath;
    private final Function<String, T> parser;
    private final Function<T, String> formatter;

    public HighScoreManager(Path storagePath, Function<String, T> parser, Function<T, String> formatter) {
        this.storagePath = storagePath;
        this.parser = parser;
        this.formatter = formatter;
        loadScores();
    }

    public void addScore(T score) {
        scores.add(score);
        sortAndTrim();
        persistScores();
    }

    public List<T> getTopScores() {
        return Collections.unmodifiableList(scores);
    }

    private void sortAndTrim() {
        scores.sort(Collections.reverseOrder());
        if (scores.size() > 10) {
            scores.subList(10, scores.size()).clear();
        }
    }

    private void loadScores() {
        if (!Files.exists(storagePath)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(storagePath)) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    scores.add(parser.apply(trimmed));
                }
            }
            sortAndTrim();
        } catch (IOException | RuntimeException ignored) {
            scores.clear();
        }
    }

    private void persistScores() {
        List<String> lines = new ArrayList<>();
        for (T score : scores) {
            lines.add(formatter.apply(score));
        }
        try {
            Files.write(storagePath, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException ignored) {
            // Ignore persistence failures; game still runs.
        }
    }
}
