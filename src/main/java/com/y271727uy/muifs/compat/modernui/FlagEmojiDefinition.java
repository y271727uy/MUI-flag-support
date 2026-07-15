package com.y271727uy.muifs.compat.modernui;

public record FlagEmojiDefinition(String id, int[] codePoints, String fileName) {
    public static FlagEmojiDefinition of(String id, int[] codePoints) {
        return new FlagEmojiDefinition(id, codePoints, id + ".png");
    }

    public FlagEmojiDefinition {
        codePoints = codePoints.clone();
    }

    public String sequence() {
        return new String(codePoints, 0, codePoints.length);
    }

    public String cachePath() {
        return "emoji/" + fileName;
    }
}
