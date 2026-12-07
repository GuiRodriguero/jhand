package com.gui.jhand.hand;

import com.gui.jhand.core.poker.PocketCards;

import java.math.BigDecimal;
import java.time.Instant;

public record HandOutcome(String handId, Instant time, Position position, PotType potType, PocketCards heroCards,
		BigDecimal netProfitInBb, BigDecimal allInEvNetProfitInBb, boolean wentToShowdown) {
}
