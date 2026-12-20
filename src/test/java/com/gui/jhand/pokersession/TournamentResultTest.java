package com.gui.jhand.pokersession;

import com.gui.jhand.core.utils.ChipsUtils;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.pokersession.TournamentResult.UNKNOWN_FINISH_POSITION;
import static org.assertj.core.api.Assertions.assertThat;

class TournamentResultTest {

	@Test
	void should_compute_net_profit_as_prize_minus_buy_in() {
		TournamentResult result = new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(5.67), 1, true);

		assertThat(result.netProfit()).isEqualTo(ChipsUtils.of(5.17));
	}

	@Test
	void should_lose_the_buy_in_when_finished_out_of_the_money() {
		TournamentResult result = new TournamentResult(ChipsUtils.of(1.0), ChipsUtils.of(0.0), 236, true);

		assertThat(result.netProfit()).isEqualTo(ChipsUtils.of(-1.0));
	}

	@Test
	void should_keep_its_own_finish_when_merging() {
		TournamentResult result = new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(0), 236, false);
		TournamentResult previous = new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(0), UNKNOWN_FINISH_POSITION,
				true);

		assertThat(result.mergeWith(previous))
			.isEqualTo(new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(0), 236, true));
	}

	@Test
	void should_take_the_previous_finish_when_merging_a_result_without_finish() {
		TournamentResult result = new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(0), UNKNOWN_FINISH_POSITION,
				true);
		TournamentResult previous = new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(5.67), 1, true);

		assertThat(result.mergeWith(previous)).isEqualTo(previous);
	}

	@Test
	void should_stay_without_finish_when_no_result_has_one() {
		TournamentResult result = new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(0), UNKNOWN_FINISH_POSITION,
				true);

		assertThat(result.mergeWith(result)).isEqualTo(result);
	}

}
