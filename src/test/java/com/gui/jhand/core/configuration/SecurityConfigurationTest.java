package com.gui.jhand.core.configuration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SecurityConfigurationTest.ProbeRestService.class)
@Import({ SecurityConfiguration.class, SecurityConfigurationTest.ProbeRestService.class })
class SecurityConfigurationTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserDetailsService userDetailsService;

	@Test
	void should_reject_an_anonymous_request_to_a_protected_route() throws Exception {
		mockMvc.perform(get("/v1/probe")).andExpect(status().isUnauthorized());
	}

	@RestController
	@RequestMapping("/v1/probe")
	static class ProbeRestService {

		@GetMapping
		ResponseEntity<Void> read() {
			return ResponseEntity.ok().build();
		}

		@PostMapping
		ResponseEntity<Void> write() {
			return ResponseEntity.ok().build();
		}

	}

}
