package com.example.game;

import java.util.ArrayDeque;
import java.util.Deque;

public final class GameModels {
    private GameModels() {}

    public record PlayerAsset(String playerId, String assetId, String payload) {}
    public record LiveEvent(String eventId, String playerId, String kind) {}
    public record ModerationItem(String assetId, String reason) {}

    public static final class ModerationQueue {
        private final Deque<ModerationItem> items = new ArrayDeque<>();
        public void add(ModerationItem item) { items.addLast(item); }
        public int size() { return items.size(); }
    }
}
