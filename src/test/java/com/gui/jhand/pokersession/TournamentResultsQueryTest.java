package com.gui.jhand.pokersession;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.utils.ChipsUtils;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.List;

import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.identity;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TournamentResultsQueryTest extends TestBase {

	@Mock
	private TournamentPokerSessionRepository repository;

	private TournamentResultsQuery query;

	@Override
	public void init() {
		query = new TournamentResultsQuery(repository);
	}

	@Test
	void should_build_the_report_from_the_matching_tournaments_ordered_by_start_time() {
		Instant start = Instant.parse("2026-11-04T20:00:00Z");
		List<TournamentPokerSession> tournaments = List.of(TournamentPokerSession.of(identity("T1"), 50, start,
				start.plusSeconds(3600), new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(3.70), 2, true)));
		when(repository.findAll(any(Specification.class), any(Sort.class))).thenReturn(tournaments);

		assertThat(query.getReport(USER_ID, new TournamentResultsCriteria(true, null, null)))
			.isEqualTo(TournamentResultsReport.of(tournaments));

		verify(repository).findAll(any(Specification.class), any(Sort.class));
	}

}
