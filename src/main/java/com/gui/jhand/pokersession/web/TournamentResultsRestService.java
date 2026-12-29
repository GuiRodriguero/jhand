package com.gui.jhand.pokersession.web;

import com.gui.jhand.pokersession.TournamentResultsCriteria;
import com.gui.jhand.pokersession.TournamentResultsQuery;
import com.gui.jhand.user.CurrentUser;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@AllArgsConstructor
@RequestMapping("/v1/tournament-results")
class TournamentResultsRestService {

	private final TournamentResultsQuery query;

	private final CurrentUser currentUser;

	@GetMapping
	public ResponseEntity<TournamentResultsResponse> getReport(@RequestParam(defaultValue = "true") boolean realMoney,
			@RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to) {
		return ResponseEntity.ok(TournamentResultsResponse
			.of(query.getReport(currentUser.getId(), new TournamentResultsCriteria(realMoney, from, to))));
	}

}
