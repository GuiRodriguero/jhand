package com.gui.jhand.user.web;

import com.gui.jhand.user.AppUser;

import java.util.UUID;

public record UserResponse(UUID id, String email) {

	static UserResponse of(AppUser user) {
		return new UserResponse(user.getId(), user.getEmail());
	}

}
