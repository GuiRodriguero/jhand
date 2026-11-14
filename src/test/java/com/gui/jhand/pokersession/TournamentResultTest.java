package com.gui.jhand.pokersession;

import com.gui.jhand.core.utils.ChipsUtils;
import org.junit.jupiter.api.Test;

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

}
