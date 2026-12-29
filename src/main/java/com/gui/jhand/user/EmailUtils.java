package com.gui.jhand.user;

import lombok.NoArgsConstructor;

import static java.util.Locale.ROOT;
import static lombok.AccessLevel.PRIVATE;

@NoArgsConstructor(access = PRIVATE)
class EmailUtils {

	static String normalizeEmail(String email) {
		return email.trim().toLowerCase(ROOT);
	}

}
