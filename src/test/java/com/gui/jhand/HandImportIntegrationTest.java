package com.gui.jhand;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class HandImportIntegrationTest extends IntegrationTestBase {

	private static final String[] TOURNAMENT_RESULT = { "prize", "finishPosition", "netProfit", "outcome" };

	private static final String OTHER_TOURNAMENT_FILE = "HH20260224 T3978140632 No Limit Hold'em 21K + 3,750.txt";

	@Test
	void should_keep_the_ids_when_a_file_is_imported_again() throws Exception {
		MockHttpSession john = registerAndLogin("john@jhand.com");
		importFile(john, TOURNAMENT_FILE);
		String sessionId = read(john, "/v1/sessions", "$.content[0].sessionId");
		int hands = read(john, "/v1/hands", "$.totalElements");

		importFile(john, TOURNAMENT_FILE);

		assertThat(this.<Integer>read(john, "/v1/sessions", "$.totalElements")).isOne();
		assertThat(this.<String>read(john, "/v1/sessions", "$.content[0].sessionId")).isEqualTo(sessionId);
		assertThat(this.<Integer>read(john, "/v1/hands", "$.totalElements")).isEqualTo(hands);
	}

	@Test
	void should_merge_the_files_of_one_tournament_imported_in_parallel() throws Exception {
		MockHttpSession john = registerAndLogin("john@jhand.com");
		MockHttpSession mary = registerAndLogin("mary@jhand.com");
		String[] hands = sample(TOURNAMENT_FILE).replace("\uFEFF", "").trim().split("(\\r?\\n){2,}");
		int half = hands.length / 2;
		String firstDay = String.join("\n\n", Arrays.copyOfRange(hands, 0, half));
		String secondDay = String.join("\n\n", Arrays.copyOfRange(hands, half, hands.length));
		importFile(mary, TOURNAMENT_FILE);

		importFiles(john, file(TOURNAMENT_FILE, firstDay),
				file(TOURNAMENT_FILE.replace("HH20260219", "HH20260220"), secondDay))
			.andExpect(status().isNoContent());

		assertThat(this.<Integer>read(john, "/v1/sessions", "$.totalElements")).isOne();
		assertThat(this.<Integer>read(john, "/v1/sessions", "$.content[0].handCount")).isEqualTo(hands.length);
		Map<String, Object> johnSession = read(john, "/v1/sessions", "$.content[0]");
		Map<String, Object> marySession = read(mary, "/v1/sessions", "$.content[0]");
		assertThat(johnSession).extractingByKeys(TOURNAMENT_RESULT)
			.containsExactly(Arrays.stream(TOURNAMENT_RESULT).map(marySession::get).toArray());
	}

	@Test
	void should_refuse_a_second_nickname_on_the_same_site() throws Exception {
		MockHttpSession john = registerAndLogin("john@jhand.com");
		importFile(john, TOURNAMENT_FILE);

		importFiles(john,
				file(OTHER_TOURNAMENT_FILE, sample(OTHER_TOURNAMENT_FILE).replace("GuiRodri2013", "OtherNick")))
			.andExpect(status().isUnprocessableContent())
			.andExpect(jsonPath("$.detail")
				.value("OtherNick is not your POKERSTARS account: your account there is GuiRodri2013"));

		assertThat(this.<List<String>>read(john, "/v1/player-accounts", "$[*].heroName"))
			.containsExactly("GuiRodri2013");
		assertThat(this.<Integer>read(john, "/v1/sessions", "$.totalElements")).isOne();
	}

}
