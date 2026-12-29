package com.gui.jhand.user;

import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import static com.gui.jhand.user.EmailUtils.normalizeEmail;

@Service
@AllArgsConstructor
class AppUserDetailsService implements UserDetailsService {

	private final AppUserRepository repository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return repository.findByEmail(normalizeEmail(username))
			.map(user -> User.withUsername(user.getEmail()).password(user.getPasswordHash()).build())
			.orElseThrow(() -> new UsernameNotFoundException("User not found"));
	}

}
