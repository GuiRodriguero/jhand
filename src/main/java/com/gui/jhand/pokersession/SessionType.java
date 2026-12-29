package com.gui.jhand.pokersession;

import lombok.AllArgsConstructor;

import java.util.Arrays;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

import static java.util.function.UnaryOperator.identity;

@AllArgsConstructor
public enum SessionType {

	CASH_GAME(Pattern.compile(".*\\$[0-9]+(?:\\.[0-9]+)?\\s*-\\s*\\$[0-9]+(?:\\.[0-9]+)?.*"), identity()),
	TOURNAMENT(Pattern.compile(".*\\s+T\\d+.*"), fileBaseName -> fileBaseName.replaceFirst("^HH\\d{8}\\s+", ""));

	private final Pattern pattern;

	private final UnaryOperator<String> externalIdOf;

	String toExternalId(String fileBaseName) {
		return externalIdOf.apply(fileBaseName);
	}

	public static SessionType fromFileName(String fileName) {
		return Arrays.stream(values())
			.filter(type -> type.pattern.matcher(fileName).matches())
			.findFirst()
			.orElseThrow(() -> new IllegalArgumentException("Invalid or empty file name: " + fileName));
	}

}
