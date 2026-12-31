package com.gui.jhand.hand.stats.web;

import com.gui.jhand.TestBase;
import com.gui.jhand.hand.HandResultCriteria;
import com.gui.jhand.hand.stats.HeroStats;
import com.gui.jhand.hand.stats.ResultsReport;
import com.gui.jhand.hand.stats.ResultsReportQuery;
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
import java.time.ZoneId;
import java.util.List;

import static com.gui.jhand.core.poker.PokerSite.POKERSTARS;
import static com.gui.jhand.hand.Position.BTN;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static com.gui.jhand.pokersession.SessionType.TOURNAMENT;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ResultsRestService.class)
@AutoConfigureMockMvc(addFilters = false)
class ResultsRestServiceTest {

	private static final ResultsReport REPORT = new ResultsReport(0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
			BigDecimal.ZERO, null, null, TestBase.valid(HeroStats.class), List.of(), List.of(), List.of(), List.of(),
			List.of(), List.of(), List.of());

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ResultsReportQuery query;

	@MockitoBean
	private CurrentUser currentUser;

	@BeforeEach
	void setUp() {
		when(currentUser.getId()).thenReturn(USER_ID);
	}

	@Test
	void should_get_the_report_with_every_filter() throws Exception {
		HandResultCriteria criteria = new HandResultCriteria(TOURNAMENT, Instant.parse("2026-11-01T03:00:00Z"),
				Instant.parse("2026-12-01T03:00:00Z"), BTN, POKERSTARS);
		ZoneId zone = ZoneId.of("America/Sao_Paulo");
		when(query.getReport(USER_ID, criteria, zone)).thenReturn(REPORT);

		mockMvc
			.perform(get("/v1/results").param("sessionType", "TOURNAMENT")
				.param("from", "2026-11-01T03:00:00Z")
				.param("to", "2026-12-01T03:00:00Z")
				.param("position", "BTN")
				.param("site", "POKERSTARS")
				.param("zone", "America/Sao_Paulo"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.hands").value(0))
			.andExpect(jsonPath("$.stats.vpipPercentage").exists())
			.andExpect(jsonPath("$.points").isEmpty());

		verify(query).getReport(USER_ID, criteria, zone);
	}

	@Test
	void should_get_the_report_of_every_hand_in_utc_by_default() throws Exception {
		HandResultCriteria criteria = new HandResultCriteria(null, null, null, null, null);
		ZoneId utc = ZoneId.of("UTC");
		when(query.getReport(USER_ID, criteria, utc)).thenReturn(REPORT);

		mockMvc.perform(get("/v1/results")).andExpect(status().isOk());

		verify(query).getReport(USER_ID, criteria, utc);
	}

	@Test
	void should_return_bad_request_for_an_unknown_zone() throws Exception {
		mockMvc.perform(get("/v1/results").param("zone", "Mars/Olympus")).andExpect(status().isBadRequest());

		verifyNoInteractions(query);
	}

	@Test
	void should_return_bad_request_for_an_unparseable_date() throws Exception {
		mockMvc.perform(get("/v1/results").param("from", "yesterday")).andExpect(status().isBadRequest());

		verifyNoInteractions(query);
	}

}
