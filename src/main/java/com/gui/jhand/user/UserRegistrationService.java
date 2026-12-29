package com.gui.jhand.user;

import com.gui.jhand.core.exception.BusinessException;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;

import static com.gui.jhand.user.EmailUtils.normalizeEmail;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.springframework.util.StringUtils.hasText;

@Service
@AllArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class UserRegistrationService {

	private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");

	private static final int MIN_PASSWORD_LENGTH = 12;

	private static final int MAX_BCRYPT_BYTES = 72;

	private final JHandUserRepository repository;

	private final PasswordEncoder passwordEncoder;

	public JHandUser register(String email, String password) {
		if (!hasText(email) || !EMAIL.matcher(email.trim()).matches()) {
			throw new IllegalArgumentException("Invalid email");
		}
		if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
			throw new IllegalArgumentException(
					"Password must have at least %d characters".formatted(MIN_PASSWORD_LENGTH));
		}
		if (password.getBytes(UTF_8).length > MAX_BCRYPT_BYTES) {
			throw new IllegalArgumentException("Password is too long");
		}

		String normalizedEmail = normalizeEmail(email);
		if (repository.existsByEmail(normalizedEmail)) {
			throw new BusinessException("Email already registered");
		}

		return repository.save(JHandUser.of(normalizedEmail, passwordEncoder.encode(password)));
	}

}
