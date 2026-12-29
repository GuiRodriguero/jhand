package com.gui.jhand.core.configuration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SecurityConfigurationTest.ProbeRestService.class)
@Import({ SecurityConfiguration.class, SecurityConfigurationTest.ProbeRestService.class })
class SecurityConfigurationTest {

	private static final String EMAIL = "john@jhand.com";

	private static final String PASSWORD = "correct horse battery";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@MockitoBean
	private UserDetailsService userDetailsService;

	@Test
	void should_reject_an_anonymous_request_to_a_protected_route() throws Exception {
		mockMvc.perform(get("/v1/probe")).andExpect(status().isUnauthorized());
	}

	@Test
	void should_accept_a_logged_in_request_to_a_protected_route() throws Exception {
		mockMvc.perform(get("/v1/probe").with(user(EMAIL))).andExpect(status().isOk());
	}

	@Test
	void should_forbid_a_logged_in_post_without_csrf_token() throws Exception {
		mockMvc.perform(post("/v1/probe").with(user(EMAIL))).andExpect(status().isForbidden());
	}

	@Test
	void should_forbid_an_anonymous_post_without_csrf_token() throws Exception {
		mockMvc.perform(post("/v1/probe")).andExpect(status().isForbidden());
	}

	@Test
	void should_accept_a_logged_in_post_with_csrf_token() throws Exception {
		mockMvc.perform(post("/v1/probe").with(user(EMAIL)).with(csrf())).andExpect(status().isOk());
	}

	@Test
	void should_let_an_anonymous_user_register() throws Exception {
		mockMvc.perform(post("/v1/auth/register").with(csrf())).andExpect(status().isOk());
	}

	@Test
	void should_login_with_the_right_password() throws Exception {
		givenRegisteredUser();

		mockMvc.perform(formLogin("/v1/auth/login").userParameter("email").user(EMAIL).password(PASSWORD))
			.andExpect(status().isNoContent());
	}

	@Test
	void should_refuse_a_login_with_a_wrong_password() throws Exception {
		givenRegisteredUser();

		mockMvc.perform(formLogin("/v1/auth/login").userParameter("email").user(EMAIL).password("wrong password"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void should_refuse_a_login_with_an_unknown_email() throws Exception {
		when(userDetailsService.loadUserByUsername(EMAIL)).thenThrow(new UsernameNotFoundException("User not found"));

		mockMvc.perform(formLogin("/v1/auth/login").userParameter("email").user(EMAIL).password(PASSWORD))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void should_logout_by_invalidating_the_session_and_clearing_the_cookies() throws Exception {
		givenRegisteredUser();
		MockHttpSession session = (MockHttpSession) mockMvc
			.perform(formLogin("/v1/auth/login").userParameter("email").user(EMAIL).password(PASSWORD))
			.andReturn()
			.getRequest()
			.getSession(false);

		mockMvc.perform(post("/v1/auth/logout").session(session).with(csrf()))
			.andExpect(status().isNoContent())
			.andExpect(cookie().maxAge("JSESSIONID", 0))
			.andExpect(cookie().maxAge("XSRF-TOKEN", 0));

		assertThat(session.isInvalid()).isTrue();
	}

	private void givenRegisteredUser() {
		when(userDetailsService.loadUserByUsername(EMAIL))
			.thenReturn(User.withUsername(EMAIL).password(passwordEncoder.encode(PASSWORD)).build());
	}

	@RestController
	static class ProbeRestService {

		@GetMapping("/v1/probe")
		ResponseEntity<Void> read() {
			return ResponseEntity.ok().build();
		}

		@PostMapping("/v1/probe")
		ResponseEntity<Void> write() {
			return ResponseEntity.ok().build();
		}

		@PostMapping("/v1/auth/register")
		ResponseEntity<Void> register() {
			return ResponseEntity.ok().build();
		}

	}

}
