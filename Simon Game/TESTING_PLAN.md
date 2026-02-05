# Testing & Validation

## Unit Test Case: Sequence Generation
Goal: Verify the ArrayList grows by exactly one each round.

Method: `testSequenceGrows()` in `src/test/java/com/simon/game/GameLogicTest.java`

Requirement Satisfied: Collection Manipulation.

## Unit Test Case: Generic Score Comparison
Goal: Ensure the `HighScoreManager<T>` correctly sorts different values.

Method: `testTop10Logic()` in `src/test/java/com/simon/game/HighScoreManagerTest.java`

Requirement Satisfied: Generics & Comparable Interface.

## Manual Visual Test: The "Simon" Timing
Goal: Ensure the `javax.swing.Timer` creates a gap between flashes.

Action: Start the game and observe if two identical colors in a row (e.g., Red-Red) flash twice rather than staying lit once.
