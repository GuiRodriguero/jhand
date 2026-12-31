package com.gui.jhand.hand;

import com.gui.jhand.core.poker.PocketCards;

import java.math.BigDecimal;
import java.time.Instant;

public record HandOutcome(String handId, Instant time, Position position, PotType potType, PocketCards heroCards,
		BigDecimal startingStack, BigDecimal blindValue, BigDecimal netProfitInBb, BigDecimal allInEvNetProfitInBb,
		BigDecimal totalCollected, boolean vpip, boolean pfr, boolean threeBetOpportunity, boolean threeBet,
		boolean flatCall, boolean facedThreeBet, boolean foldedToThreeBet, boolean stealOpportunity,
		boolean stealAttempt, boolean facedSteal, boolean foldedToSteal, boolean cbetOpportunity, boolean cbet,
		boolean facedCbet, boolean foldedToCbet, boolean facedRiverBet, boolean calledRiverBet, boolean sawFlop,
		boolean wentToShowdown) implements HeroDecisions {
}
