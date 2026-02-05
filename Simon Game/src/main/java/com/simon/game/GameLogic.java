package com.simon.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameLogic {
    private final List<GameColors> sequence = new ArrayList<>();
    private final Random random = new Random();
    private int currentIndex = 0;

    public void resetGame() {
        sequence.clear();
        currentIndex = 0;
        addToSequence();
    }

    public void addToSequence() {
        GameColors[] colors = GameColors.values();
        sequence.add(colors[random.nextInt(colors.length)]);
    }

    public List<GameColors> getSequence() {
        return Collections.unmodifiableList(sequence);
    }

    public boolean checkInput(GameColors color) {
        if (sequence.isEmpty()) {
            return false;
        }
        GameColors target = sequence.get(currentIndex);
        if (target == color) {
            currentIndex++;
            return true;
        }
        return false;
    }

    public boolean isRoundFinished() {
        return currentIndex >= sequence.size();
    }

    public void nextRound() {
        currentIndex = 0;
        addToSequence();
    }

    public int getScore() {
        return Math.max(0, sequence.size() - 1);
    }

    public void resetInputIndex() {
        currentIndex = 0;
    }
}
