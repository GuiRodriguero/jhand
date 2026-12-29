package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.utils.ChipsUtils;
import org.junit.jupiter.api.Test;

import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;

class HeroChipsTest extends TestBase {

	private HeroChips chips;

	@Override
	public void init() {
		chips = new HeroChips();
	}

	@Test
	void should_start_with_the_stack() {
		chips.startWith(ChipsUtils.of(1500.0));

		assertThat(chips.getStartingStack()).isEqualTo(ChipsUtils.of(1500.0));
	}

	@Test
	void should_count_dead_money_only_in_the_total() {
		chips.postDeadMoney(ChipsUtils.of(10.0));

		assertThat(chips.getInvested()).isEqualTo(ChipsUtils.of(10.0));
		assertThat(chips.getStreetInvestment()).isEqualByComparingTo(ZERO);
	}

	@Test
	void should_put_chips_in_the_total_and_in_the_street() {
		chips.put(ChipsUtils.of(20.0));
		chips.put(ChipsUtils.of(40.0));

		assertThat(chips.getInvested()).isEqualTo(ChipsUtils.of(60.0));
		assertThat(chips.getStreetInvestment()).isEqualTo(ChipsUtils.of(60.0));
	}

	@Test
	void should_pay_only_the_increment_over_the_street_investment_when_raising() {
		chips.put(ChipsUtils.of(20.0));

		chips.raiseTo(ChipsUtils.of(100.0));

		assertThat(chips.getInvested()).isEqualTo(ChipsUtils.of(100.0));
		assertThat(chips.getStreetInvestment()).isEqualTo(ChipsUtils.of(100.0));
	}

	@Test
	void should_take_back_an_uncalled_bet_from_the_total() {
		chips.raiseTo(ChipsUtils.of(100.0));

		chips.takeBack(ChipsUtils.of(70.0));

		assertThat(chips.getInvested()).isEqualTo(ChipsUtils.of(30.0));
	}

	@Test
	void should_reset_only_the_street_investment_on_a_new_street() {
		chips.put(ChipsUtils.of(20.0));

		chips.newStreet();

		assertThat(chips.getInvested()).isEqualTo(ChipsUtils.of(20.0));
		assertThat(chips.getStreetInvestment()).isEqualByComparingTo(ZERO);
	}

	@Test
	void should_get_the_net_profit_from_collected_minus_invested() {
		chips.put(ChipsUtils.of(500.0));
		chips.collect(ChipsUtils.of(400.0));
		chips.collect(ChipsUtils.of(600.0));

		assertThat(chips.netProfit()).isEqualTo(ChipsUtils.of(500.0));
	}

}
