package com.gui.jhand.pokersession.web;

import com.gui.jhand.pokersession.TournamentResultsCriteria;
import com.gui.jhand.pokersession.TournamentResultsQuery;
import com.gui.jhand.pokersession.TournamentResultsReport;
import com.gui.jhand.pokersession.TournamentResultsReport.Summary;
import com.gui.jhand.user.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TournamentResultsRestService.class)
@AutoConfigureMockMvc(addFilters = false)
class TournamentResultsRestServiceTest {

	private static final TournamentResultsReport REPORT = new TournamentResultsReport(
			new Summary(0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null, null, 0, null), List.of(),
			List.of());

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private TournamentResultsQuery query;

	@MockitoBean
	private CurrentUser currentUser;

	@BeforeEach
	void setUp() {
		when(currentUser.getId()).thenReturn(USER_ID);
	}

	@Test
	void should_get_the_real_money_results_of_every_tournament_by_default() throws Exception {
		TournamentResultsCriteria criteria = new TournamentResultsCriteria(true, null, null);
		when(query.getReport(USER_ID, criteria)).thenReturn(REPORT);

		mockMvc.perform(get("/v1/tournament-results"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.tournaments").value(0))
			.andExpect(jsonPath("$.byBuyIn").isEmpty());

		verify(query).getReport(USER_ID, criteria);
	}

	@Test
	void should_get_the_results_with_every_filter() throws Exception {
		TournamentResultsCriteria criteria = new TournamentResultsCriteria(false, Instant.parse("2026-11-01T03:00:00Z"),
				Instant.parse("2026-12-01T03:00:00Z"));
		when(query.getReport(USER_ID, criteria)).thenReturn(REPORT);

		mockMvc
			.perform(get("/v1/tournament-results").param("realMoney", "false")
				.param("from", "2026-11-01T03:00:00Z")
				.param("to", "2026-12-01T03:00:00Z"))
			.andExpect(status().isOk());

		verify(query).getReport(USER_ID, criteria);
	}

	@Test
	void should_return_bad_request_for_an_unparseable_date() throws Exception {
		mockMvc.perform(get("/v1/tournament-results").param("from", "tomorrow")).andExpect(status().isBadRequest());

		verifyNoInteractions(query);
	}

}
