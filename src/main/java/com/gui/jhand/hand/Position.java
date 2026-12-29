package com.gui.jhand.hand;

public enum Position {

	BTN, SB, BB, CO, MP, UTG;

	public boolean isStealPosition() {
		return this == CO || this == BTN || this == SB;
	}

	public boolean isBlind() {
		return this == SB || this == BB;
	}

}
