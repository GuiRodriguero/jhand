package com.gui.jhand.hand;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@EqualsAndHashCode
public class PreFlopContext {

	private int raiseCount;

	private String opener;

	private String lastRaiser;

	private boolean potOpened;

	private boolean openRaiseIntoUnopenedPot;

	private int callsSinceLastRaise;

	void recordRaise(String playerName) {
		if (this.raiseCount == 0) {
			this.opener = playerName;
			this.openRaiseIntoUnopenedPot = !this.potOpened;
		}
		this.raiseCount++;
		this.lastRaiser = playerName;
		this.callsSinceLastRaise = 0;
		this.potOpened = true;
	}

	void recordCall() {
		this.callsSinceLastRaise++;
		this.potOpened = true;
	}

	PotType potType() {
		return PotType.of(this.raiseCount, this.potOpened);
	}

}
