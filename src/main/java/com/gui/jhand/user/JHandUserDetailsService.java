package com.gui.jhand.user;

import lombok.AllArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import static com.gui.jhand.user.EmailUtils.normalizeEmail;

@Service
@AllArgsConstructor
class JHandUserDetailsService implements UserDetailsService {

	private final JHandUserRepository repository;

	@Override
	public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
		return repository.findByEmail(normalizeEmail(username))
			.map(user -> new AuthenticatedUser(user.getId(), user.getEmail(), user.getPasswordHash()))
			.orElseThrow(() -> new UsernameNotFoundException("User not found"));
	}

}
