package com.gui.jhand.user;

import com.gui.jhand.TestBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;

class CurrentUserTest extends TestBase {

	private CurrentUser currentUser;

	@Override
	public void init() {
		currentUser = new CurrentUser();
	}

	@AfterEach
	void clearContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void should_read_the_authenticated_user() {
		AuthenticatedUser user = new AuthenticatedUser(USER_ID, "hero@jhand.com", "hash");
		SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(user, null));

		assertThat(currentUser.getId()).isEqualTo(USER_ID);
		assertThat(currentUser.getEmail()).isEqualTo("hero@jhand.com");
	}

}
