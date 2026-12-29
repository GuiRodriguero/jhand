package com.gui.jhand.user.web;

public record RegisterRequest(String email, String password) {

	@Override
	public String toString() {
		return "RegisterRequest[email=%s, password=***]".formatted(email);
	}

}
