package com.gui.jhand.hand;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@EqualsAndHashCode
public class HeroPostFlopDecisions {

	private boolean cbetOpportunity;

	private boolean cbet;

	private boolean facedCbet;

	private boolean foldedToCbet;

	private boolean facedRiverBet;

	private boolean calledRiverBet;

	void haveCbetOpportunity(boolean bet) {
		this.cbetOpportunity = true;
		this.cbet = bet;
	}

	void faceCbet(boolean folded) {
		this.facedCbet = true;
		this.foldedToCbet = folded;
	}

	void faceRiverBet(boolean called) {
		this.facedRiverBet = true;
		this.calledRiverBet = called;
	}

}
