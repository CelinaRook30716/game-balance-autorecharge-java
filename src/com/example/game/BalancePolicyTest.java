package com.example.game;

import java.math.BigDecimal;

public final class BalancePolicyTest {
    public static void main(String[] args) {
        BalancePolicy policy = new BalancePolicy(new BigDecimal("2.00"), new BigDecimal("10.00"));
        GameBackendService service = new GameBackendService(policy);
        GameModels.PlayerAsset asset = new GameModels.PlayerAsset("p", "a", "shield");
        GameModels.LiveEvent event = new GameModels.LiveEvent("e", "p", "asset.created");
        require(service.accept(asset, event, new BigDecimal("1.50")) == BalancePolicy.Decision.RECHARGE, "low balance must recharge");
        require(policy.decide(new BigDecimal("2.00")) == BalancePolicy.Decision.CONTINUE, "floor is safe");
        require(service.accept(asset, event, new BigDecimal("3.00")) == BalancePolicy.Decision.CONTINUE, "funded event continues");
        require(service.moderationSize() == 1, "accepted asset enters moderation");
        System.out.println("BalancePolicyTest passed");
    }
    private static void require(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
}
