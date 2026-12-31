package com.gui.jhand.hand.stats;

import com.gui.jhand.hand.HeroDecisions;

public enum VsRaiseDecision {

	FOLD, FLAT, THREE_BET;

	static VsRaiseDecision of(HeroDecisions hand) {
		if (hand.threeBet()) {
			return THREE_BET;
		}
		return hand.flatCall() ? FLAT : FOLD;
	}

}
