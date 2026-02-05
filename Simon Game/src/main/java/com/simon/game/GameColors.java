package com.simon.game;

import java.awt.Color;

public enum GameColors {
    RED(Color.RED, Color.PINK),
    GREEN(Color.GREEN, new Color(0x66BB6A)),
    BLUE(Color.BLUE, new Color(0x64B5F6)),
    YELLOW(Color.YELLOW, new Color(0xFFEE58));

    private final Color baseColor;
    private final Color highlightColor;

    GameColors(Color baseColor, Color highlightColor) {
        this.baseColor = baseColor;
        this.highlightColor = highlightColor;
    }

    public Color getBaseColor() {
        return baseColor;
    }

    public Color getHighlightColor() {
        return highlightColor;
    }
}
