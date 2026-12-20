package com.gui.jhand.hand;

import lombok.NoArgsConstructor;

import static com.gui.jhand.hand.Position.*;
import static lombok.AccessLevel.PRIVATE;

@NoArgsConstructor(access = PRIVATE)
public class PositionUtils {

	public static Position resolvePosition(String summaryLine, int playerIndex, int btnIndex, int playerCount) {
		return getExplicitPosition(summaryLine).orElseGet(() -> {
			int distanceFromBtn = (playerIndex - btnIndex + playerCount) % playerCount;

			if (distanceFromBtn == 3) {
				return UTG;
			}

			if (distanceFromBtn == playerCount - 1) {
				return CO;
			}

			return MP;
		});
	}

}
