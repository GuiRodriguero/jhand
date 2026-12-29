package com.gui.jhand.hand.replay;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionStreet;
import com.gui.jhand.action.ActionType;
import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.hand.HandResult;
import com.gui.jhand.hand.Position;
import com.gui.jhand.pokersession.SessionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record HandReplay(String handId, UUID sessionId, String sessionExternalId, SessionType sessionType, Instant time,
		BigDecimal blindValue, Integer maxSeats, Integer buttonSeat, List<Seat> seats, List<Street> streets,
		List<Result> results) {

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

	static HandReplay of(HandResult hand, List<Action> actions) {
		ReplayState state = ReplayState.of(actions, hand.getBlindValue());
		actions.forEach(state::accept);
		return state.toReplay(hand);
	}

}
