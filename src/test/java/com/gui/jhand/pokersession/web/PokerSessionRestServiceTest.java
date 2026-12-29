package com.gui.jhand.pokersession.web;

import com.gui.jhand.core.exception.ResourceNotFoundException;
import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.pokersession.CashPokerSession;
import com.gui.jhand.pokersession.PokerSessionFilter;
import com.gui.jhand.pokersession.PokerSessionQuery;
import com.gui.jhand.pokersession.TournamentPokerSession;
import com.gui.jhand.user.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static com.gui.jhand.TestBase.valid;
import static com.gui.jhand.core.poker.PokerSite.POKERSTARS;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.identity;
import static com.gui.jhand.pokersession.SessionType.CASH_GAME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.data.domain.Sort.Direction.DESC;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PokerSessionRestService.class)
@AutoConfigureMockMvc(addFilters = false)
class PokerSessionRestServiceTest {

	private static final UUID SESSION_ID = UUID.fromString("00000000-0000-0000-0000-00000000000a");

	private static final PokerSessionFilter NO_FILTER = new PokerSessionFilter(null, null);

	private static final PokerSessionFilter CASH_FILTER = new PokerSessionFilter(CASH_GAME, POKERSTARS);

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private PokerSessionQuery query;

	@MockitoBean
	private CurrentUser currentUser;

	@BeforeEach
	void setUp() {
		when(currentUser.getId()).thenReturn(USER_ID);
	}

	@Test
	void should_get_sessions() throws Exception {
		TournamentPokerSession session = valid(TournamentPokerSession.class);
		when(query.findAllSessions(eq(USER_ID), eq(NO_FILTER), any(Pageable.class)))
			.thenReturn(new PageImpl<>(List.of(session)));

		mockMvc.perform(get("/v1/sessions"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content[0].sessionId").value(session.getId().toString()))
			.andExpect(jsonPath("$.content[0].type").value(session.getType().name()))
			.andExpect(jsonPath("$.content[0].handCount").value(session.getHandCount()))
			.andExpect(jsonPath("$.content[0].startTime").exists())
			.andExpect(jsonPath("$.content[0].buyIn").exists())
			.andExpect(jsonPath("$.content[0].prize").exists())
			.andExpect(jsonPath("$.content[0].finishPosition").value(session.getFinishPosition()))
			.andExpect(jsonPath("$.content[0].realMoney").value(session.getRealMoney()))
			.andExpect(jsonPath("$.content[0].outcome").value(session.getOutcome().name()))
			.andExpect(result -> assertThat(result.getResponse().getContentAsString()).doesNotContain("bigBlind"));

		verify(query).findAllSessions(eq(USER_ID), eq(NO_FILTER), argThat(pageable -> pageable.getPageSize() == 20
				&& pageable.getSort().getOrderFor("startTime").getDirection() == DESC));
	}

	@Test
	void should_get_sessions_filtered_by_type_and_site() throws Exception {
		CashPokerSession session = CashPokerSession.of(identity("My Cash"), 42, null, null, ChipsUtils.of(1.25),
				ChipsUtils.of(0.02));
		when(query.findAllSessions(eq(USER_ID), eq(CASH_FILTER), any(Pageable.class)))
			.thenReturn(new PageImpl<>(List.of(session)));

		mockMvc.perform(get("/v1/sessions").param("type", CASH_GAME.name()).param("site", "POKERSTARS"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content[0].bigBlind").value(0.02))
			.andExpect(result -> assertThat(result.getResponse().getContentAsString()).doesNotContain("buyIn", "prize",
					"finishPosition", "realMoney", "outcome"));

		verify(query).findAllSessions(eq(USER_ID), eq(CASH_FILTER), any(Pageable.class));
	}

	@Test
	void should_get_session_by_id() throws Exception {
		TournamentPokerSession session = valid(TournamentPokerSession.class);
		when(query.findById(USER_ID, SESSION_ID)).thenReturn(session);

		mockMvc.perform(get("/v1/sessions/{sessionId}", SESSION_ID))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.externalId").value(session.getExternalId()))
			.andExpect(jsonPath("$.sessionId").value(session.getId().toString()))
			.andExpect(jsonPath("$.type").value(session.getType().name()))
			.andExpect(jsonPath("$.handCount").value(session.getHandCount()))
			.andExpect(jsonPath("$.startTime").exists())
			.andExpect(jsonPath("$.endTime").exists())
			.andExpect(jsonPath("$.finishPosition").value(session.getFinishPosition()));

		verify(query).findById(USER_ID, SESSION_ID);
	}

	@Test
	void should_return_not_found_when_session_does_not_exist() throws Exception {
		when(query.findById(USER_ID, SESSION_ID))
			.thenThrow(new ResourceNotFoundException("Session %s not found".formatted(SESSION_ID)));

		mockMvc.perform(get("/v1/sessions/{sessionId}", SESSION_ID))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.detail").value("Session %s not found".formatted(SESSION_ID)));
	}

	@Test
	void should_return_bad_request_when_session_id_is_not_a_uuid() throws Exception {
		mockMvc.perform(get("/v1/sessions/{sessionId}", "My Session")).andExpect(status().isBadRequest());

		verifyNoInteractions(query);
	}

	@Test
	void should_return_bad_request_when_type_is_invalid() throws Exception {
		mockMvc.perform(get("/v1/sessions").param("type", "INVALID")).andExpect(status().isBadRequest());

		verifyNoInteractions(query);
	}

}
