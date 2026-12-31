package com.gui.jhand.hand.stats;

import com.gui.jhand.core.poker.HandRank;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.hand.HandResult;
import com.gui.jhand.hand.HeroDecisions;
import com.gui.jhand.hand.Position;

import java.math.BigDecimal;
import java.time.Instant;

public record SessionHand(String handId, Instant time, PocketCards heroCards, Position position,
		BigDecimal startingStack, BigDecimal blindValue, boolean vpip, boolean pfr, boolean threeBetOpportunity,
		boolean threeBet, boolean flatCall, boolean facedThreeBet, boolean foldedToThreeBet, boolean stealOpportunity,
		boolean stealAttempt, boolean facedSteal, boolean foldedToSteal, boolean cbetOpportunity, boolean cbet,
		boolean facedCbet, boolean foldedToCbet, boolean facedRiverBet, boolean calledRiverBet, boolean sawFlop,
		boolean wentToShowdown, BigDecimal totalCollected, BigDecimal netProfit, BigDecimal netProfitInBb,
		HandRank handRank) implements HeroDecisions {

	static SessionHand of(HandResult hand) {
		return new SessionHand(hand.getHandId(), hand.getTime(), hand.getHeroCards(), hand.getPosition(),
				hand.getStartingStack(), hand.getBlindValue(), hand.isVpip(), hand.isPfr(),
				hand.isThreeBetOpportunity(), hand.isThreeBet(), hand.isFlatCall(), hand.isFacedThreeBet(),
				hand.isFoldedToThreeBet(), hand.isStealOpportunity(), hand.isStealAttempt(), hand.isFacedSteal(),
				hand.isFoldedToSteal(), hand.isCbetOpportunity(), hand.isCbet(), hand.isFacedCbet(),
				hand.isFoldedToCbet(), hand.isFacedRiverBet(), hand.isCalledRiverBet(), hand.isSawFlop(),
				hand.isWentToShowdown(), hand.getTotalCollected(), hand.getNetProfit(), hand.getNetProfitInBb(),
				hand.getHandRank());
	}

}
