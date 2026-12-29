package com.gui.jhand;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OwnershipIntegrationTest extends IntegrationTestBase {

	@Test
	void should_hide_a_session_and_its_hands_from_another_user() throws Exception {
		MockHttpSession john = registerAndLogin("john@jhand.com");
		MockHttpSession mary = registerAndLogin("mary@jhand.com");
		importFile(john, TOURNAMENT_FILE);
		String sessionId = read(john, "/v1/sessions?type=TOURNAMENT", "$.content[0].sessionId");
		String handId = read(john, "/v1/hands?sessionType=TOURNAMENT", "$.content[0].handId");

		mockMvc.perform(get("/v1/sessions/{sessionId}", sessionId).session(john)).andExpect(status().isOk());
		mockMvc.perform(get("/v1/hands/{handId}/replay", handId).session(john)).andExpect(status().isOk());

		mockMvc.perform(get("/v1/sessions/{sessionId}", sessionId).session(mary)).andExpect(status().isNotFound());
		mockMvc.perform(get("/v1/sessions/{sessionId}/hand-stats", sessionId).session(mary))
			.andExpect(status().isNotFound());
		mockMvc.perform(get("/v1/hands/{handId}/replay", handId).session(mary)).andExpect(status().isNotFound());
	}

	@Test
	void should_leave_the_lists_and_reports_of_another_user_empty() throws Exception {
		MockHttpSession john = registerAndLogin("john@jhand.com");
		MockHttpSession mary = registerAndLogin("mary@jhand.com");
		importFile(john, TOURNAMENT_FILE);

		assertThat(this.<Integer>read(mary, "/v1/sessions", "$.totalElements")).isZero();
		assertThat(this.<Integer>read(mary, "/v1/hands", "$.totalElements")).isZero();
		assertThat(this.<List<?>>read(mary, "/v1/player-accounts", "$")).isEmpty();
		assertThat(this.<Integer>read(mary, "/v1/results", "$.hands")).isZero();
		assertThat(this.<Integer>read(mary, "/v1/tournament-results", "$.tournaments")).isZero();
	}

	@Test
	void should_keep_a_separate_copy_for_each_user_who_imports_the_same_file() throws Exception {
		MockHttpSession john = registerAndLogin("john@jhand.com");
		MockHttpSession mary = registerAndLogin("mary@jhand.com");
		importFile(john, TOURNAMENT_FILE);
		int johnHands = read(john, "/v1/hands", "$.totalElements");

		importFile(mary, TOURNAMENT_FILE);

		String johnSessionId = read(john, "/v1/sessions", "$.content[0].sessionId");
		String marySessionId = read(mary, "/v1/sessions", "$.content[0].sessionId");
		assertThat(marySessionId).isNotEqualTo(johnSessionId);
		assertThat(this.<Integer>read(john, "/v1/hands", "$.totalElements")).isEqualTo(johnHands);
		assertThat(this.<Integer>read(mary, "/v1/hands", "$.totalElements")).isEqualTo(johnHands);
	}

}
