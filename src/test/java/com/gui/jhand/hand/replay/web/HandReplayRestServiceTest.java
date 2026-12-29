package com.gui.jhand.hand.replay.web;

import com.gui.jhand.core.exception.ResourceNotFoundException;
import com.gui.jhand.hand.replay.HandReplay;
import com.gui.jhand.hand.replay.HandReplayQuery;
import com.gui.jhand.user.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static com.gui.jhand.TestBase.valid;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HandReplayRestService.class)
@AutoConfigureMockMvc(addFilters = false)
class HandReplayRestServiceTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private HandReplayQuery query;

	@MockitoBean
	private CurrentUser currentUser;

	@BeforeEach
	void setUp() {
		when(currentUser.getId()).thenReturn(USER_ID);
	}

	@Test
	void should_get_hand_replay() throws Exception {
		HandReplay replay = valid(HandReplay.class);
		when(query.getReplay(USER_ID, replay.handId())).thenReturn(replay);

		mockMvc.perform(get("/v1/hands/{handId}/replay", replay.handId()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.handId").value(replay.handId()))
			.andExpect(jsonPath("$.seats.length()").value(replay.seats().size()))
			.andExpect(jsonPath("$.seats[0].playerName").value(replay.seats().getFirst().playerName()))
			.andExpect(jsonPath("$.streets[0].street").value(replay.streets().getFirst().street().name()))
			.andExpect(jsonPath("$.streets[0].actions[0].type")
				.value(replay.streets().getFirst().actions().getFirst().type().name()))
			.andExpect(jsonPath("$.results[0].playerName").value(replay.results().getFirst().playerName()));

		verify(query).getReplay(USER_ID, replay.handId());
	}

	@Test
	void should_return_not_found_when_hand_does_not_exist() throws Exception {
		when(query.getReplay(USER_ID, "Unknown")).thenThrow(new ResourceNotFoundException("Hand Unknown not found"));

		mockMvc.perform(get("/v1/hands/{handId}/replay", "Unknown"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.detail").value("Hand Unknown not found"));
	}

}
