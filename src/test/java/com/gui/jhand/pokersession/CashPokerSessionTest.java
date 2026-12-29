package com.gui.jhand.pokersession;

import com.gui.jhand.core.utils.ChipsUtils;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static com.gui.jhand.TestBase.valid;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.identity;
import static com.gui.jhand.pokersession.SessionType.CASH_GAME;
import static org.assertj.core.api.Assertions.assertThat;

class CashPokerSessionTest {

	@Test
	void should_instantiate() {
		Instant startTime = Instant.ofEpochSecond(1771774381);

		Instant endTime = startTime.plusSeconds(3600);

		CashPokerSession session = CashPokerSession.of(identity("My Cash"), 42, startTime, endTime, ChipsUtils.of(1.25),
				ChipsUtils.of(0.02));

		assertThat(session.getIdentity()).isEqualTo(identity("My Cash"));
		assertThat(session.getType()).isEqualTo(CASH_GAME);
		assertThat(session.getHandCount()).isEqualTo(42);
		assertThat(session.getStartTime()).isEqualTo(startTime);
		assertThat(session.getEndTime()).isEqualTo(endTime);
		assertThat(session.getNetProfit()).isEqualTo(ChipsUtils.of(1.25));
		assertThat(session.getBigBlind()).isEqualTo(ChipsUtils.of(0.02));
	}

	@Test
	void should_replace_the_previous_session_keeping_its_id_when_merging() {
		CashPokerSession session = valid(CashPokerSession.class);
		CashPokerSession previous = valid(CashPokerSession.class);

		assertThat(session.mergeWith(previous)).isSameAs(session);
		assertThat(session.getId()).isEqualTo(previous.getId());
	}

}
