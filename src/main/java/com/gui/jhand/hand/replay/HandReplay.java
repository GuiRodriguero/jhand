package com.gui.jhand.hand.replay;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionStreet;
import com.gui.jhand.action.ActionType;
import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.HandRank;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.hand.HandResult;
import com.gui.jhand.hand.Position;
import com.gui.jhand.hand.PotType;
import com.gui.jhand.pokersession.SessionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record HandReplay(String handId, UUID sessionId, String sessionExternalId, SessionType sessionType, Instant time,
		BigDecimal blindValue, Integer maxSeats, Integer buttonSeat, List<Seat> seats, List<Street> streets,
		List<Result> results, HeroSummary heroSummary) {

	public HandReplay {
		seats = List.copyOf(seats);
		streets = List.copyOf(streets);
		results = List.copyOf(results);
	}

	public record Seat(int seat, String playerName, Position position, BigDecimal startingStack,
			BigDecimal startingStackInBb, PocketCards cards, boolean hero, boolean dealtIn) {

	}

	public record Street(ActionStreet street, Board newCards, Board board, BigDecimal potAtStart, List<Step> actions) {

		public Street {
			actions = List.copyOf(actions);
		}

	}

	public record Step(String playerName, Position position, ActionType type, BigDecimal amount, BigDecimal amountInBb,
			boolean allIn, BigDecimal potAfter, BigDecimal stackAfter) {

	}

	public record Result(String playerName, Position position, BigDecimal collected, BigDecimal netProfit,
			BigDecimal netProfitInBb, PocketCards cards) {

	}

	public record HeroSummary(PotType potType, BigDecimal totalPot, BigDecimal startingStack, BigDecimal totalInvested,
			HandRank handRank, BigDecimal allInEquity, BigDecimal allInEvNetProfit, boolean vpip, boolean pfr,
			boolean threeBet, boolean foldedToThreeBet, boolean stealAttempt, boolean foldedToSteal,
			boolean wentToShowdown) {

		static HeroSummary of(HandResult hand) {
			return new HeroSummary(hand.getPotType(), hand.getTotalPot(), hand.getStartingStack(),
					hand.getTotalInvested(), hand.getHandRank(), hand.getAllInEquity(), hand.getAllInEvNetProfit(),
					hand.isVpip(), hand.isPfr(), hand.isThreeBet(), hand.isFoldedToThreeBet(), hand.isStealAttempt(),
					hand.isFoldedToSteal(), hand.isWentToShowdown());
		}

	}

	static HandReplay of(HandResult hand, List<Action> actions) {
		ReplayState state = ReplayState.of(actions, hand.getBlindValue());
		actions.forEach(state::accept);
		return state.toReplay(hand);
	}

}
