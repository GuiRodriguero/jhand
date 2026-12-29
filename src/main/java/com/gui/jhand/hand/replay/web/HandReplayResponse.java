package com.gui.jhand.hand.replay.web;

import com.gui.jhand.hand.replay.HandReplay;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record HandReplayResponse(String handId, UUID sessionId, String sessionExternalId, String sessionType,
		Instant time, BigDecimal blindValue, Integer maxSeats, Integer buttonSeat, List<SeatResponse> seats,
		List<StreetResponse> streets, List<ResultResponse> results, HeroSummaryResponse heroSummary) {

	public record SeatResponse(int seat, String playerName, String position, BigDecimal startingStack,
			BigDecimal startingStackInBb, String cards, boolean hero, boolean dealtIn) {

		static SeatResponse of(HandReplay.Seat seat) {
			return new SeatResponse(seat.seat(), seat.playerName(), Objects.toString(seat.position(), null),
					seat.startingStack(), seat.startingStackInBb(), Objects.toString(seat.cards(), null), seat.hero(),
					seat.dealtIn());
		}

	}

	public record StreetResponse(String street, String newCards, String board, BigDecimal potAtStart,
			List<StepResponse> actions) {

		static StreetResponse of(HandReplay.Street street) {
			return new StreetResponse(street.street().name(), Objects.toString(street.newCards(), null),
					Objects.toString(street.board(), null), street.potAtStart(),
					street.actions().stream().map(StepResponse::of).toList());
		}

	}

	public record StepResponse(String playerName, String position, String type, BigDecimal amount,
			BigDecimal amountInBb, boolean allIn, BigDecimal potAfter, BigDecimal stackAfter) {

		static StepResponse of(HandReplay.Step step) {
			return new StepResponse(step.playerName(), Objects.toString(step.position(), null), step.type().name(),
					step.amount(), step.amountInBb(), step.allIn(), step.potAfter(), step.stackAfter());
		}

	}

	public record ResultResponse(String playerName, String position, BigDecimal collected, BigDecimal netProfit,
			BigDecimal netProfitInBb, String cards) {

		static ResultResponse of(HandReplay.Result result) {
			return new ResultResponse(result.playerName(), Objects.toString(result.position(), null),
					result.collected(), result.netProfit(), result.netProfitInBb(),
					Objects.toString(result.cards(), null));
		}

	}

	public record HeroSummaryResponse(String potType, BigDecimal totalPot, BigDecimal startingStack,
			BigDecimal totalInvested, String handRank, BigDecimal allInEquity, BigDecimal allInEvNetProfit,
			boolean vpip, boolean pfr, boolean threeBet, boolean foldedToThreeBet, boolean stealAttempt,
			boolean foldedToSteal, boolean wentToShowdown) {

		static HeroSummaryResponse of(HandReplay.HeroSummary summary) {
			return new HeroSummaryResponse(Objects.toString(summary.potType(), null), summary.totalPot(),
					summary.startingStack(), summary.totalInvested(), Objects.toString(summary.handRank(), null),
					summary.allInEquity(), summary.allInEvNetProfit(), summary.vpip(), summary.pfr(),
					summary.threeBet(), summary.foldedToThreeBet(), summary.stealAttempt(), summary.foldedToSteal(),
					summary.wentToShowdown());
		}

	}

	static HandReplayResponse of(HandReplay replay) {
		return new HandReplayResponse(replay.handId(), replay.sessionId(), replay.sessionExternalId(),
				Objects.toString(replay.sessionType(), null), replay.time(), replay.blindValue(), replay.maxSeats(),
				replay.buttonSeat(), replay.seats().stream().map(SeatResponse::of).toList(),
				replay.streets().stream().map(StreetResponse::of).toList(),
				replay.results().stream().map(ResultResponse::of).toList(),
				HeroSummaryResponse.of(replay.heroSummary()));
	}

}
