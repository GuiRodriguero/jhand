package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.List;
import java.util.Optional;

import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.identity;
import static org.mockito.Mockito.*;

class HandImportServiceTest extends TestBase {

	@Mock
	private HandHistoryAnalyzer analyzer;

	@Mock
	private AnalyzedSessionService analyzedSessionService;

	private HandImportService service;

	@Override
	public void init() {
		service = new HandImportService(analyzer, analyzedSessionService);
	}

	@Test
	void should_save_the_analyzed_session() {
		AnalyzedSession analyzed = new AnalyzedSession(identity("session"), new CashSessionCollector(),
				List.of(valid(HandResult.class)));
		when(analyzer.analyze(USER_ID, "content", "file.txt")).thenReturn(Optional.of(analyzed));

		service.saveAllHandResultsFromFile(USER_ID, "content", "file.txt");

		verify(analyzedSessionService).save(analyzed);
	}

	@Test
	void should_save_nothing_when_the_file_has_no_hands() {
		when(analyzer.analyze(USER_ID, "", "file.txt")).thenReturn(Optional.empty());

		service.saveAllHandResultsFromFile(USER_ID, "", "file.txt");

		verifyNoInteractions(analyzedSessionService);
	}

}
