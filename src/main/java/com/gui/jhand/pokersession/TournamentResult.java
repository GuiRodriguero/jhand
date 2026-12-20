package com.gui.jhand.pokersession;

import java.math.BigDecimal;

public record TournamentResult(BigDecimal buyIn, BigDecimal prize, Integer finishPosition, boolean realMoney) {

	public static final int UNKNOWN_FINISH_POSITION = 0;

	public BigDecimal netProfit() {
		return prize.subtract(buyIn);
	}

	TournamentResult mergeWith(TournamentResult previous) {
		TournamentResult finish = hasFinish() || !previous.hasFinish() ? this : previous;
		return new TournamentResult(buyIn, finish.prize, finish.finishPosition, realMoney || previous.realMoney);
	}

	private boolean hasFinish() {
		return finishPosition != UNKNOWN_FINISH_POSITION || prize.signum() > 0;
	}

}
