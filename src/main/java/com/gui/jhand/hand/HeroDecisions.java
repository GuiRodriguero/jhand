package com.gui.jhand.hand;

import java.math.BigDecimal;

public interface HeroDecisions {

	boolean vpip();

	boolean pfr();

	boolean threeBetOpportunity();

	boolean threeBet();

	boolean flatCall();

	boolean facedThreeBet();

	boolean foldedToThreeBet();

	boolean stealOpportunity();

	boolean stealAttempt();

	boolean facedSteal();

	boolean foldedToSteal();

	boolean cbetOpportunity();

	boolean cbet();

	boolean facedCbet();

	boolean foldedToCbet();

	boolean facedRiverBet();

	boolean calledRiverBet();

	boolean sawFlop();

	boolean wentToShowdown();

	BigDecimal totalCollected();

	default boolean wonPot() {
		return totalCollected().signum() > 0;
	}

}
