package com.gui.jhand.pokersession;

import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.gui.jhand.pokersession.TournamentPokerSessionSpecification.withCriteria;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class TournamentResultsQuery {

	private static final Sort BY_START_TIME = Sort.by("startTime", "sessionId");

	private final TournamentPokerSessionRepository repository;

	public TournamentResultsReport getReport(TournamentResultsCriteria criteria) {
		return TournamentResultsReport.of(repository.findAll(withCriteria(criteria), BY_START_TIME));
	}

}
