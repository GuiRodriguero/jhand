package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.equity.EquityCalculator;
import com.gui.jhand.equity.EquityResult;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AllInEvResolverTest extends TestBase {

	@Mock
	private EquityCalculator equityCalculator;

	private AllInEvResolver resolver;

	private HandState state;

	@Override
	public void init() {
		resolver = new AllInEvResolver(equityCalculator);
		state = new HandState("hero");
		state.setHeroCards(PocketCards.fromHandHistory("As Ad"));
		state.setBoard(Board.fromString("2c 7d 9h Ks 3s"));
		state.addSummarySeat("hero");
		state.setSummaryCards("hero", PocketCards.fromHandHistory("As Ad"));
		state.addSummarySeat("villain");
		state.setSummaryCards("villain", PocketCards.fromHandHistory("Kh Kd"));
	}

	@Test
	void should_get_the_hero_equity_at_the_all_in_rounded_to_four_decimals() {
		state.setWentToShowdown(true);
		when(equityCalculator.calculate(PocketCards.fromHandHistory("As Ad"), PocketCards.fromHandHistory("Kh Kd"),
				new Board(List.of())))
			.thenReturn(EquityResult.of(2, 1, 0));

		assertThat(resolver.heroEquity(state)).contains(new BigDecimal("0.6667"));
	}

	@Test
	void should_not_calculate_any_equity_without_all_in() {
		state.setWentToShowdown(false);

		assertThat(resolver.heroEquity(state)).isEmpty();

		verifyNoInteractions(equityCalculator);
	}

}
