package com.simon.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameLogicTest {
    @Test
    void testSequenceGrows() {
        GameLogic logic = new GameLogic();
        logic.resetGame();
        assertEquals(1, logic.getSequence().size(), "Sequence should start with 1 color");

        logic.nextRound();
        assertEquals(2, logic.getSequence().size(), "Sequence should grow to 2");
    }

    @Test
    void testInputValidation() {
        GameLogic logic = new GameLogic();
        logic.resetGame();

        GameColors correctColor = logic.getSequence().get(0);
        assertTrue(logic.checkInput(correctColor), "Input should match sequence");
        assertTrue(logic.isRoundFinished(), "Round should be finished after 1 input");

        logic.nextRound();
        GameColors wrongColor = (correctColor == GameColors.RED) ? GameColors.BLUE : GameColors.RED;
        assertFalse(logic.checkInput(wrongColor), "Wrong color should return false");
    }
}
