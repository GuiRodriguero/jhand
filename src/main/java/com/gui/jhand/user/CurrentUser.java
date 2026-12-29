package com.gui.jhand.user;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CurrentUser {

	public UUID getId() {
		return authenticatedUser().getId();
	}

	public String getEmail() {
		return authenticatedUser().getUsername();
	}

	private static AuthenticatedUser authenticatedUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return (AuthenticatedUser) authentication.getPrincipal();
	}

}
