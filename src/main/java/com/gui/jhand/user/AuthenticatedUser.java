package com.gui.jhand.user;

import lombok.Getter;
import org.springframework.security.core.userdetails.User;

import java.util.List;
import java.util.UUID;

@Getter
class AuthenticatedUser extends User {

	private final UUID id;

	AuthenticatedUser(UUID id, String email, String passwordHash) {
		super(email, passwordHash, List.of());
		this.id = id;
	}

}
