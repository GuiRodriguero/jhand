package com.gui.jhand.user;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserRegistrationServiceTest extends TestBase {

	private static final String PASSWORD = "correct horse battery";

	@Mock
	private JHandUserRepository repository;

	@Mock
	private PasswordEncoder passwordEncoder;

	private UserRegistrationService service;

	@Override
	public void init() {
		service = new UserRegistrationService(repository, passwordEncoder);
	}

	@Test
	void should_save_the_user_with_normalized_email_and_hashed_password() {
		when(passwordEncoder.encode(PASSWORD)).thenReturn("hash");
		when(repository.save(any(JHandUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

		JHandUser user = service.register(" Hero@JHand.com ", PASSWORD);

		assertThat(user.getEmail()).isEqualTo("hero@jhand.com");
		assertThat(user.getPasswordHash()).isEqualTo("hash");
	}

	@Test
	void should_reject_an_email_already_registered() {
		when(repository.existsByEmail("hero@jhand.com")).thenReturn(true);

		assertThatThrownBy(() -> service.register("hero@jhand.com", PASSWORD)).isInstanceOf(BusinessException.class);

		verify(repository, never()).save(any());
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "hero", "hero@jhand", "he ro@jhand.com" })
	void should_reject_an_invalid_email(String email) {
		assertThatThrownBy(() -> service.register(email, PASSWORD)).isInstanceOf(IllegalArgumentException.class);

		verifyNoInteractions(repository, passwordEncoder);
	}

	@Test
	void should_reject_a_short_password() {
		assertThatThrownBy(() -> service.register("hero@jhand.com", "12345678901"))
			.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void should_reject_a_password_longer_than_bcrypt_supports() {
		assertThatThrownBy(() -> service.register("hero@jhand.com", "a".repeat(73)))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Password is too long");
	}

}
