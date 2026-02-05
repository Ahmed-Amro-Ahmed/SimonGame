package com.simon.game;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class GameGUI extends JFrame {
    private static final int FLASH_MS = 350;
    private static final int STEP_MS = 900;

    private final GameLogic gameLogic = new GameLogic();
    private final HighScoreManager<Integer> scoreManager = new HighScoreManager<>(
        Paths.get("scores.txt"),
        Integer::valueOf,
        Object::toString
    );

    private final Map<GameColors, JButton> buttons = new HashMap<>();
    private final JLabel statusLabel = new JLabel("Press Start to Play!", SwingConstants.CENTER);
    private final JLabel scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
    private boolean isPlayerTurn = false;
    private Timer sequenceTimer;

    public GameGUI() {
        setTitle("Simon Retro Game");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setResizable(false);
        setupUI();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void setupUI() {
        JPanel topPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        topPanel.add(statusLabel);
        topPanel.add(scoreLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel gamePanel = new JPanel(new GridLayout(2, 2, 12, 12));
        for (GameColors color : GameColors.values()) {
            JButton btn = createColorButton(color);
            buttons.put(color, btn);
            gamePanel.add(btn);
        }
        add(gamePanel, BorderLayout.CENTER);

        JButton startBtn = new JButton("Start Game");
        startBtn.addActionListener(event -> startGame());
        add(startBtn, BorderLayout.SOUTH);
    }

    private JButton createColorButton(GameColors color) {
        JButton btn = new JButton();
        btn.setBackground(color.getBaseColor().darker());
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setEnabled(false);
        btn.addActionListener(event -> handleButtonPress(color));
        return btn;
    }

    private void startGame() {
        stopSequenceTimer();
        gameLogic.resetGame();
        scoreLabel.setText("Score: 0");
        statusLabel.setText("Watch the sequence");
        playSequence();
    }

    private void handleButtonPress(GameColors color) {
        if (!isPlayerTurn) {
            return;
        }
        flashButton(color);
        boolean correct = gameLogic.checkInput(color);
        if (!correct) {
            gameOver();
            return;
        }
        if (gameLogic.isRoundFinished()) {
            isPlayerTurn = false;
            statusLabel.setText("Good! Next round...");
            Timer nextRoundTimer = new Timer(700, event -> {
                gameLogic.nextRound();
                playSequence();
            });
            nextRoundTimer.setRepeats(false);
            nextRoundTimer.start();
        }
    }

    private void playSequence() {
        isPlayerTurn = false;
        setButtonsEnabled(false);
        gameLogic.resetInputIndex();
        List<GameColors> seq = gameLogic.getSequence();
        statusLabel.setText("Round: " + seq.size());

        int[] index = {0};
        sequenceTimer = new Timer(STEP_MS, null);
        sequenceTimer.addActionListener((ActionEvent event) -> {
            if (index[0] >= seq.size()) {
                stopSequenceTimer();
                isPlayerTurn = true;
                setButtonsEnabled(true);
                statusLabel.setText("Your turn!");
                return;
            }
            flashButton(seq.get(index[0]));
            index[0]++;
        });
        sequenceTimer.setInitialDelay(400);
        sequenceTimer.start();
    }

    private void flashButton(GameColors color) {
        JButton btn = buttons.get(color);
        Color base = color.getBaseColor().darker();
        Color bright = color.getHighlightColor();
        btn.setBackground(bright);

        Timer offTimer = new Timer(FLASH_MS, event -> btn.setBackground(base));
        offTimer.setRepeats(false);
        offTimer.start();
    }

    private void gameOver() {
        isPlayerTurn = false;
        stopSequenceTimer();
        setButtonsEnabled(false);
        int score = gameLogic.getScore();
        scoreManager.addScore(score);

        StringBuilder sb = new StringBuilder();
        sb.append("Game Over! Final Score: ").append(score).append("\n\nTop High Scores:\n");
        int rank = 1;
        for (Integer s : scoreManager.getTopScores()) {
            sb.append(rank++).append(". ").append(s).append("\n");
        }

        JOptionPane.showMessageDialog(this, sb.toString(), "Game Over", JOptionPane.INFORMATION_MESSAGE);
        statusLabel.setText("Press Start to try again.");
    }

    private void setButtonsEnabled(boolean enabled) {
        for (JButton button : buttons.values()) {
            button.setEnabled(enabled);
        }
    }

    private void stopSequenceTimer() {
        if (sequenceTimer != null && sequenceTimer.isRunning()) {
            sequenceTimer.stop();
        }
    }
}
