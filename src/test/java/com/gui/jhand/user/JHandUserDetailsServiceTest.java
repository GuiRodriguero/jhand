package com.gui.jhand.user;

import com.gui.jhand.TestBase;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

class JHandUserDetailsServiceTest extends TestBase {

	@Mock
	private JHandUserRepository repository;

	private JHandUserDetailsService service;

	@Override
	public void init() {
		service = new JHandUserDetailsService(repository);
	}

	@Test
	void should_load_the_user_by_normalized_email() {
		when(repository.findByEmail("hero@jhand.com")).thenReturn(Optional.of(JHandUser.of("hero@jhand.com", "hash")));

		UserDetails user = service.loadUserByUsername(" Hero@JHand.com ");

		assertThat(user.getUsername()).isEqualTo("hero@jhand.com");
		assertThat(user.getPassword()).isEqualTo("hash");
	}

	@Test
	void should_throw_when_the_email_is_not_registered() {
		when(repository.findByEmail("hero@jhand.com")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.loadUserByUsername("hero@jhand.com"))
			.isInstanceOf(UsernameNotFoundException.class);
	}

}
