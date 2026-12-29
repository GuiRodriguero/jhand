package com.gui.jhand;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Import(PostgresTestConfiguration.class)
@SpringBootTest(properties = "poker.monte-carlo.iterations=1000")
public abstract class IntegrationTestBase {

	protected static final String PASSWORD = "this is a strong password";

	protected static final String TOURNAMENT_FILE = "HH20260219 T3976713284 No Limit Hold'em $0.92 + $0.08.txt";

	protected static final String CASH_FILE = "HH20260222 Ljuba IV - $0.01-$0.02 - USD No Limit Hold'em.txt";

	@Autowired
	protected MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@BeforeEach
	void cleanDatabase() {
		jdbcTemplate.execute("truncate table hand_result, poker_session, jhand_user");
	}

	protected MockHttpSession registerAndLogin(String email) throws Exception {
		mockMvc.perform(post("/v1/auth/register").with(csrf()).contentType(APPLICATION_JSON).content("""
				{"email": "%s", "password": "%s"}""".formatted(email, PASSWORD))).andExpect(status().isCreated());

		return (MockHttpSession) mockMvc
			.perform(formLogin("/v1/auth/login").userParameter("email").user(email).password(PASSWORD))
			.andExpect(status().isNoContent())
			.andReturn()
			.getRequest()
			.getSession(false);
	}

	protected void importFile(MockHttpSession session, String fileName) throws Exception {
		byte[] content = new ClassPathResource("GuiRodri2013/" + fileName).getContentAsByteArray();
		mockMvc
			.perform(multipart("/v1/hands/import/batch")
				.file(new MockMultipartFile("files", fileName, "text/plain", content))
				.session(session)
				.with(csrf()))
			.andExpect(status().isNoContent());
	}

	protected <T> T read(MockHttpSession session, String url, String jsonPath) throws Exception {
		String body = mockMvc.perform(get(url).session(session))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();
		return JsonPath.read(body, jsonPath);
	}

}
