package com.gui.jhand.user.web;

import com.gui.jhand.user.AppUser;
import com.gui.jhand.user.UserRegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static com.gui.jhand.TestBase.valid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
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

	@Test
	void should_register_without_exposing_the_password_hash() throws Exception {
		AppUser user = valid(AppUser.class);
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
