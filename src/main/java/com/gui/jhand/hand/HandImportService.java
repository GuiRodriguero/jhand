package com.gui.jhand.hand;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class HandImportService {

	private final HandHistoryAnalyzer analyzer;

	private final AnalyzedSessionService analyzedSessionService;

	public void saveAllHandResultsFromFile(UUID userId, String fileContent, String fileName) {
		analyzer.analyze(userId, fileContent, fileName).ifPresent(analyzedSessionService::save);
	}

}
