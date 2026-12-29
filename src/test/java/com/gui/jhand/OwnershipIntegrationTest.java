package com.gui.jhand;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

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
		mockMvc.perform(get("/v1/hands/{handId}/replay", handId).session(mary)).andExpect(status().isNotFound());
	}

}
