package com.gui.jhand.hand.stats.web;

import com.gui.jhand.hand.stats.SessionHandStatsQuery;
import com.gui.jhand.user.CurrentUser;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/v1/sessions")
class SessionHandStatsRestService {

	private final SessionHandStatsQuery query;

	private final CurrentUser currentUser;

	@GetMapping("/{sessionId}/hand-stats")
	public ResponseEntity<SessionHandStatsResponse> getStats(@PathVariable UUID sessionId) {
		return ResponseEntity.ok(SessionHandStatsResponse.of(query.getStats(currentUser.getId(), sessionId)));
	}

}
