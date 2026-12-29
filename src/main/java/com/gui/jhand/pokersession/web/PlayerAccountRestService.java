package com.gui.jhand.pokersession.web;

import com.gui.jhand.pokersession.PokerSessionQuery;
import com.gui.jhand.user.CurrentUser;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/v1/player-accounts")
class PlayerAccountRestService {

	private final PokerSessionQuery query;

	private final CurrentUser currentUser;

	@GetMapping
	public ResponseEntity<List<PlayerAccountResponse>> findAll() {
		return ResponseEntity
			.ok(query.findAllAccounts(currentUser.getId()).stream().map(PlayerAccountResponse::of).toList());
	}

}
