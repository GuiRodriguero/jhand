package com.gui.jhand.user.web;

import com.gui.jhand.user.CurrentUser;
import com.gui.jhand.user.UserRegistrationService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@AllArgsConstructor
@RequestMapping("/v1/auth")
class AuthRestService {

	private final UserRegistrationService registrationService;

	private final CurrentUser currentUser;

	@GetMapping("/me")
	public ResponseEntity<UserResponse> me() {
		return ResponseEntity.ok(new UserResponse(currentUser.getId(), currentUser.getEmail()));
	}

	@PostMapping("/register")
	public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
		return ResponseEntity.status(CREATED)
			.body(UserResponse.of(registrationService.register(request.email(), request.password())));
	}

}
