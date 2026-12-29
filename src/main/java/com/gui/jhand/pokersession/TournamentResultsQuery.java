package com.gui.jhand.pokersession;

import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.gui.jhand.pokersession.TournamentPokerSessionSpecification.withCriteria;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class TournamentResultsQuery {

	private static final Sort BY_START_TIME = Sort.by("startTime", "externalId");

	private final TournamentPokerSessionRepository repository;

	public TournamentResultsReport getReport(UUID userId, TournamentResultsCriteria criteria) {
		return TournamentResultsReport.of(repository.findAll(withCriteria(userId, criteria), BY_START_TIME));
	}

}
