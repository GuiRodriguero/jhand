package com.gui.jhand.hand.replay.web;

import com.gui.jhand.hand.replay.HandReplayQuery;
import com.gui.jhand.user.CurrentUser;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/v1/hands")
class HandReplayRestService {

	private final HandReplayQuery query;

	private final CurrentUser currentUser;

	@GetMapping("/{handId}/replay")
	public ResponseEntity<HandReplayResponse> getReplay(@PathVariable String handId) {
		return ResponseEntity.ok(HandReplayResponse.of(query.getReplay(currentUser.getId(), handId)));
	}

}
