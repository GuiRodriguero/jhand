package com.gui.jhand.action.handler;

import com.gui.jhand.TestBase;
import com.gui.jhand.action.ActionTemplateLoader;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.hand.HandState;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.action.ActionType.SUMMARY_CARDS;
import static org.assertj.core.api.Assertions.assertThat;

class SummaryCardsHandlerTest extends TestBase {

	private SummaryCardsHandler handler;

	private HandState state;

	@Override
	public void init() {
		handler = new SummaryCardsHandler();
		state = new HandState("GuiRodri2013");
	}

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(SUMMARY_CARDS);
	}

	@Test
	void should_set_the_cards_of_the_player() {
		handler.handle(ActionTemplateLoader.validGuiSummaryCards(), state);

		assertThat(state.getSummarySeats().cardsOf("GuiRodri2013")).contains(PocketCards.fromHandHistory("Ah Qc"));
	}

}
