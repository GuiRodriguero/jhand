package com.gui.jhand.pokersession.web;

import com.gui.jhand.pokersession.PokerSessionQuery;
import com.gui.jhand.pokersession.PokerSessionFilter;
import com.gui.jhand.user.CurrentUser;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static org.springframework.data.domain.Sort.Direction.DESC;

@RestController
@AllArgsConstructor
@RequestMapping("/v1/sessions")
class PokerSessionRestService {

	private final PokerSessionQuery query;

	private final CurrentUser currentUser;

	@GetMapping
	public ResponseEntity<Page<PokerSessionResponse>> findAll(@ModelAttribute PokerSessionFilter filter,
			@PageableDefault(size = 20, sort = "startTime", direction = DESC) Pageable pageable) {
		return ResponseEntity
			.ok(query.findAllSessions(currentUser.getId(), filter, pageable).map(PokerSessionResponse::of));
	}

	@GetMapping("/{sessionId}")
	public ResponseEntity<PokerSessionResponse> findById(@PathVariable UUID sessionId) {
		return ResponseEntity.ok(PokerSessionResponse.of(query.findById(currentUser.getId(), sessionId)));
	}

}
