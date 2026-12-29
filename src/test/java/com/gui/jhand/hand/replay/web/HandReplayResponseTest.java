package com.gui.jhand.hand.replay.web;

import com.gui.jhand.hand.replay.HandReplay;
import com.gui.jhand.hand.replay.web.HandReplayResponse.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.gui.jhand.TestBase.valid;
import static org.assertj.core.api.Assertions.assertThat;

class HandReplayResponseTest {

	@Test
	void should_instantiate() {
		HandReplay replay = valid(HandReplay.class);

		HandReplayResponse response = HandReplayResponse.of(replay);

		assertThat(response)
			.isEqualTo(new HandReplayResponse(replay.handId(), replay.sessionId(), replay.sessionExternalId(),
					replay.sessionType().name(), replay.time(), replay.blindValue(), replay.maxSeats(),
					replay.buttonSeat(), replay.seats().stream().map(HandReplayResponseTest::seat).toList(),
					replay.streets().stream().map(HandReplayResponseTest::street).toList(),
					replay.results().stream().map(HandReplayResponseTest::result).toList(),
					heroSummary(replay.heroSummary())));
	}

	private static HeroSummaryResponse heroSummary(HandReplay.HeroSummary summary) {
		return new HeroSummaryResponse(summary.potType().name(), summary.totalPot(), summary.startingStack(),
				summary.totalInvested(), summary.handRank().name(), summary.allInEquity(), summary.allInEvNetProfit(),
				summary.vpip(), summary.pfr(), summary.threeBet(), summary.foldedToThreeBet(), summary.stealAttempt(),
				summary.foldedToSteal(), summary.wentToShowdown());
	}

	private static SeatResponse seat(HandReplay.Seat seat) {
		return new SeatResponse(seat.seat(), seat.playerName(), seat.position().name(), seat.startingStack(),
				seat.startingStackInBb(), seat.cards().toString(), seat.hero(), seat.dealtIn());
	}

	private static StreetResponse street(HandReplay.Street street) {
		List<StepResponse> steps = street.actions()
			.stream()
			.map(step -> new StepResponse(step.playerName(), step.position().name(), step.type().name(), step.amount(),
					step.amountInBb(), step.allIn(), step.potAfter(), step.stackAfter()))
			.toList();
		return new StreetResponse(street.street().name(), street.newCards().toString(), street.board().toString(),
				street.potAtStart(), steps);
	}

	private static ResultResponse result(HandReplay.Result result) {
		return new ResultResponse(result.playerName(), result.position().name(), result.collected(), result.netProfit(),
				result.netProfitInBb(), result.cards().toString());
	}

}
