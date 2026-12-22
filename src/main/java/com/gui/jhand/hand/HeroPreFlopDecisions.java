package com.gui.jhand.hand;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@EqualsAndHashCode
public class HeroPreFlopDecisions {

	private boolean vpip;

	private boolean pfr;

	private boolean firstInPot;

	private boolean openRaised;

	private boolean threeBetOpportunity;

	private boolean threeBet;

	private boolean flatCall;

	private boolean facedThreeBet;

	private boolean foldedToThreeBet;

	private boolean facedLoneOpenRaise;

	private boolean foldedToLoneOpenRaise;

	void putVoluntarily() {
		this.vpip = true;
	}

	void raise() {
		this.vpip = true;
		this.pfr = true;
	}

	void actFirstInPot(boolean raised) {
		this.firstInPot = true;
		this.openRaised = raised;
	}

	void faceOneRaise(boolean raised, boolean called) {
		this.threeBetOpportunity = true;
		this.threeBet = raised;
		this.flatCall = called;
	}

	void faceLoneOpenRaise(boolean folded) {
		this.facedLoneOpenRaise = true;
		this.foldedToLoneOpenRaise = folded;
	}

	void faceThreeBet(boolean folded) {
		this.facedThreeBet = true;
		this.foldedToThreeBet = folded;
	}

}
