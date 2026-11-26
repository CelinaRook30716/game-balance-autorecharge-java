package com.example.game;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.example.game.GameModels.LiveEvent;
import com.example.game.GameModels.ModerationItem;
import com.example.game.GameModels.ModerationQueue;
import com.example.game.GameModels.PlayerAsset;

public final class GameBackendService {
    private final BalancePolicy policy;
    private final ModerationQueue moderation = new ModerationQueue();
    private final List<PlayerAsset> assets = new ArrayList<>();
    private final List<LiveEvent> events = new ArrayList<>();

    public GameBackendService(BalancePolicy policy) { this.policy = policy; }

    public BalancePolicy.Decision accept(PlayerAsset asset, LiveEvent event, BigDecimal balance) {
        BalancePolicy.Decision decision = policy.decide(balance);
        if (decision == BalancePolicy.Decision.CONTINUE) {
            assets.add(asset);
            events.add(event);
            moderation.add(new ModerationItem(asset.assetId(), "player-generated content"));
        }
        return decision;
    }

    public int moderationSize() { return moderation.size(); }
}
