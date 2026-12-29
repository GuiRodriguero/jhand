package com.gui.jhand.pokersession;

import lombok.NoArgsConstructor;

import static lombok.AccessLevel.PRIVATE;

@NoArgsConstructor(access = PRIVATE)
public class PokerSessionUtils {

	public static String normalizeExternalId(String fileName, SessionType type) {
		return type.toExternalId(fileName.replaceFirst("\\.txt$", ""));
	}

}
