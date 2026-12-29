package com.gui.jhand.user.web;

import com.gui.jhand.user.CurrentUser;
import com.gui.jhand.user.JHandUser;
import com.gui.jhand.user.UserRegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static com.gui.jhand.TestBase.valid;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthRestService.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthRestServiceTest {

	private static final String BODY = """
			{"email": "hero@jhand.com", "password": "correct horse battery"}""";

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserRegistrationService registrationService;

	@MockitoBean
	private CurrentUser currentUser;

	@Test
	void should_get_the_current_user() throws Exception {
		when(currentUser.getId()).thenReturn(USER_ID);
		when(currentUser.getEmail()).thenReturn("hero@jhand.com");

		mockMvc.perform(get("/v1/auth/me"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(USER_ID.toString()))
			.andExpect(jsonPath("$.email").value("hero@jhand.com"));
	}

	@Test
	void should_register_without_exposing_the_password_hash() throws Exception {
		JHandUser user = valid(JHandUser.class);
		when(registrationService.register("hero@jhand.com", "correct horse battery")).thenReturn(user);

		mockMvc.perform(post("/v1/auth/register").contentType(APPLICATION_JSON).content(BODY))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(user.getId().toString()))
			.andExpect(jsonPath("$.email").value(user.getEmail()))
			.andExpect(result -> assertThat(result.getResponse().getContentAsString())
				.doesNotContain(user.getPasswordHash()));
	}

	@Test
	void should_return_bad_request_when_registration_is_invalid() throws Exception {
		when(registrationService.register("hero@jhand.com", "correct horse battery"))
			.thenThrow(new IllegalArgumentException("Invalid email"));

		mockMvc.perform(post("/v1/auth/register").contentType(APPLICATION_JSON).content(BODY))
			.andExpect(status().isBadRequest());
	}

}
