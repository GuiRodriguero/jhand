package com.gui.jhand.hand.stats;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.hand.HandOutcome;
import com.gui.jhand.hand.HandResultCriteria;
import com.gui.jhand.hand.HandResultQuery;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.instancio.Select.field;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ResultsReportQueryTest extends TestBase {

	@Mock
	private HandResultQuery handResultQuery;

	private ResultsReportQuery query;

	@Override
	public void init() {
		query = new ResultsReportQuery(handResultQuery);
	}

	@Test
	void should_build_the_report_from_the_outcomes_of_the_matching_hands() {
		HandResultCriteria criteria = valid(HandResultCriteria.class);
		List<HandOutcome> hands = List.of(handWith("As Kd"), handWith("Qh Qd"));
		ZoneId zone = ZoneOffset.UTC;
		when(handResultQuery.findAllOutcomes(USER_ID, criteria)).thenReturn(hands);

		assertThat(query.getReport(USER_ID, criteria, zone)).isEqualTo(ResultsReport.of(hands, zone));

		verify(handResultQuery).findAllOutcomes(USER_ID, criteria);
	}

	private static HandOutcome handWith(String heroCards) {
		return Instancio.of(HandOutcome.class)
			.set(field(HandOutcome::heroCards), PocketCards.fromHandHistory(heroCards))
			.create();
	}

}
