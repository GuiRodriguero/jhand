package com.gui.jhand.user.web;

import com.gui.jhand.user.JHandUser;

import java.util.UUID;

public record UserResponse(UUID id, String email) {

	static UserResponse of(JHandUser user) {
		return new UserResponse(user.getId(), user.getEmail());
	}

}
