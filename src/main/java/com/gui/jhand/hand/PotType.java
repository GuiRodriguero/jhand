package com.gui.jhand.hand;

public enum PotType {

	WALK, LIMPED, SINGLE_RAISED, THREE_BET, FOUR_BET_PLUS;

	public static PotType of(int preFlopRaiseCount, boolean preFlopPotOpened) {
		return switch (preFlopRaiseCount) {
			case 0 -> preFlopPotOpened ? LIMPED : WALK;
			case 1 -> SINGLE_RAISED;
			case 2 -> THREE_BET;
			default -> FOUR_BET_PLUS;
		};
	}

}
