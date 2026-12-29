package com.gui.jhand.hand;

import com.gui.jhand.action.Action;
import com.gui.jhand.core.exception.BusinessException;
import com.gui.jhand.parser.PokerStarsParser;
import com.gui.jhand.pokersession.SessionIdentity;
import com.gui.jhand.pokersession.SessionType;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

import static com.gui.jhand.action.ActionType.DEALT_TO_HERO;
import static com.gui.jhand.pokersession.PokerSessionUtils.normalizeExternalId;
import static com.gui.jhand.pokersession.SessionType.fromFileName;

@Component
@AllArgsConstructor
class HandHistoryAnalyzer {

	private final HandResultBuilder builder;

	private final PokerStarsParser parser = new PokerStarsParser();

	Optional<AnalyzedSession> analyze(UUID userId, String fileContent, String fileName) {
		SessionType sessionType = fromFileName(fileName);
		List<String> rawHands = splitHands(fileContent);
		if (rawHands.isEmpty()) {
			return Optional.empty();
		}

		List<List<Action>> parsedHands = rawHands.stream().map(parser::parse).toList();
		String heroName = heroOf(parsedHands, fileName);
		SessionIdentity identity = new SessionIdentity(userId, parser.getSite(),
				normalizeExternalId(fileName, sessionType), heroName);
		SessionCollector sessionCollector = SessionCollector.of(sessionType, heroName);

		List<HandResult> hands = new ArrayList<>();
		for (int i = 0; i < rawHands.size(); i++) {
			List<Action> actions = parsedHands.get(i);
			HandResult result = builder.build(actions, rawHands.get(i), sessionType, heroName);
			hands.add(result);
			sessionCollector.accept(actions, result);
		}

		return Optional.of(new AnalyzedSession(identity, sessionCollector, hands));
	}

	private static String heroOf(List<List<Action>> hands, String fileName) {
		return hands.stream()
			.flatMap(List::stream)
			.filter(action -> action.getType() == DEALT_TO_HERO)
			.map(Action::getPlayerName)
			.findFirst()
			.orElseThrow(() -> new BusinessException(
					"Could not find the user's player name in the analysed game %s".formatted(fileName)));
	}

	static List<String> splitHands(String fileContent) {
		return Arrays.stream(fileContent.replace("\uFEFF", "").split("(\\r?\\n){2,}"))
			.map(String::trim)
			.filter(rawHand -> !rawHand.isEmpty())
			.toList();
	}

}
