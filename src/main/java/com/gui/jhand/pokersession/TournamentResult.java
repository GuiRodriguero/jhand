package com.gui.jhand.pokersession;

import java.math.BigDecimal;

public record TournamentResult(BigDecimal buyIn, BigDecimal prize, Integer finishPosition, boolean realMoney) {

	public static final int UNKNOWN_FINISH_POSITION = 0;

	public BigDecimal netProfit() {
		return prize.subtract(buyIn);
	}

}
