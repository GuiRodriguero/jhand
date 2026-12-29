package com.gui.jhand.pokersession;

import com.gui.jhand.TestBase;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.pokersession.PokerSessionUtils.normalizeExternalId;
import static com.gui.jhand.pokersession.SessionType.CASH_GAME;
import static com.gui.jhand.pokersession.SessionType.TOURNAMENT;
import static org.assertj.core.api.Assertions.assertThat;

class PokerSessionUtilsTest extends TestBase {

	@Override
	public void init() {

	}

	@Test
	void should_keep_the_file_name_without_extension_as_cash_external_id() {
		assertThat(normalizeExternalId("HH20260222 Ljuba IV - $0.01-$0.02 - USD No Limit Hold'em.txt", CASH_GAME))
			.isEqualTo("HH20260222 Ljuba IV - $0.01-$0.02 - USD No Limit Hold'em");
	}

	@Test
	void should_drop_the_file_date_from_tournament_external_id() {
		assertThat(normalizeExternalId("HH20261117 T4047955690 No Limit Hold'em $0.45 + $0.05.txt", TOURNAMENT))
			.isEqualTo("T4047955690 No Limit Hold'em $0.45 + $0.05");
	}

}
