package com.gui.jhand.hand;

import com.gui.jhand.action.Action;
import com.gui.jhand.parser.PokerStarsParser;
import com.gui.jhand.pokersession.PokerSessionService;
import com.gui.jhand.pokersession.SessionType;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static com.gui.jhand.pokersession.PokerSessionUtils.normalizeSessionId;
import static com.gui.jhand.pokersession.SessionType.fromFileName;

@Service
@AllArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class HandImportService {

	private final HandResultBuilder builder;

	private final HandResultRepository repository;

	private final PokerSessionService pokerSessionService;

	private final PokerStarsParser parser = new PokerStarsParser();

	public void saveAllHandResultsFromFile(String fileContent, String fileName, String heroName) {
		SessionType sessionType = fromFileName(fileName);
		String sessionId = normalizeSessionId(fileName, sessionType);
		SessionCollector sessionCollector = SessionCollector.of(sessionType, heroName);
		List<HandResult> processedHands = new ArrayList<>();

		for (String rawHand : splitHands(fileContent)) {
			List<Action> actions = parser.parse(rawHand);
			HandResult result = builder.build(actions, rawHand, sessionId, sessionType, heroName);

			processedHands.add(result);
			sessionCollector.accept(actions, result);
		}

		if (!processedHands.isEmpty()) {
			repository.saveAll(processedHands);
			pokerSessionService
				.save(sessionCollector.toSession(sessionId, Math.toIntExact(repository.countBySessionId(sessionId)),
						handTime(repository.findFirstBySessionIdOrderByTimeAsc(sessionId)),
						handTime(repository.findFirstBySessionIdOrderByTimeDesc(sessionId))));
		}
	}

	private static Instant handTime(Optional<HandResult> hand) {
		return hand.map(HandResult::getTime).orElse(null);
	}

	static List<String> splitHands(String fileContent) {
		return Arrays.stream(fileContent.replace("\uFEFF", "").split("(\\r?\\n){2,}"))
			.map(String::trim)
			.filter(rawHand -> !rawHand.isEmpty())
			.toList();
	}

}
