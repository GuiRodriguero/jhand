package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.pokersession.CashPokerSession;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static com.gui.jhand.hand.HandResultTemplateLoader.handWithNetProfitAt;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.identity;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;

class CashSessionCollectorTest extends TestBase {

	private static final Instant START_TIME = Instant.ofEpochSecond(1771774381);

	private static final Instant END_TIME = START_TIME.plusSeconds(60);

	private CashSessionCollector collector;

	@Override
	public void init() {
		collector = new CashSessionCollector();
	}

	@Test
	void should_build_cash_session_with_the_sum_of_hands_net_profit() {
		collector.accept(List.of(), handWithNetProfitAt("150.25", START_TIME));
		collector.accept(List.of(), handWithNetProfitAt("-50.10", START_TIME.plusSeconds(60)));

		assertThat(collector.toSession(identity("My Cash"), 2, START_TIME, END_TIME)).isEqualTo(CashPokerSession
			.of(identity("My Cash"), 2, START_TIME, END_TIME, ChipsUtils.of("100.15"), ChipsUtils.of("0.02")));
	}

	@Test
	void should_build_cash_session_with_zero_net_profit_and_no_big_blind_without_hands() {
		CashPokerSession session = (CashPokerSession) collector.toSession(identity("My Cash"), 0, null, null);

		assertThat(session.getNetProfit()).isEqualTo(ZERO);
		assertThat(session.getBigBlind()).isNull();
	}

}
