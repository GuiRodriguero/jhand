package com.gui.jhand.user;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Getter
@Component
public class CurrentUser {

	private final UUID id;

	public CurrentUser(@Value("${jhand.default-user-id}") UUID id) {
		this.id = id;
	}

}
