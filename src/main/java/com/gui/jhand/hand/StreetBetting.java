package com.gui.jhand.hand;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@EqualsAndHashCode
public class StreetBetting {

	private int aggressions;

	private String lastAggressor;

	void recordAggression(String playerName) {
		this.aggressions++;
		this.lastAggressor = playerName;
	}

	void newStreet() {
		this.aggressions = 0;
		this.lastAggressor = null;
	}

}
