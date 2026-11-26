package com.example.game;

import java.math.BigDecimal;

public final class BalancePolicy {
    public enum Decision { RECHARGE, CONTINUE }
    private final BigDecimal floor;
    private final BigDecimal rechargeAmount;

    public BalancePolicy(BigDecimal floor, BigDecimal rechargeAmount) {
        this.floor = floor;
        this.rechargeAmount = rechargeAmount;
    }

    public Decision decide(BigDecimal balance) {
        return balance.compareTo(floor) < 0 ? Decision.RECHARGE : Decision.CONTINUE;
    }

    public BigDecimal floor() { return floor; }
    public BigDecimal rechargeAmount() { return rechargeAmount; }
}
