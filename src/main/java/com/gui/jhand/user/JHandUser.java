package com.gui.jhand.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

import static lombok.AccessLevel.PROTECTED;
import static org.hibernate.annotations.UuidGenerator.Style.VERSION_7;

@Entity
@Getter
@NoArgsConstructor(access = PROTECTED)
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_jhand_user_email", columnNames = "email"))
public class JHandUser {

	@Id
	@UuidGenerator(style = VERSION_7)
	private UUID id;

	@Column(nullable = false)
	private String email;

	@Column(nullable = false)
	private String passwordHash;

	private JHandUser(String email, String passwordHash) {
		this.email = email;
		this.passwordHash = passwordHash;
	}

	static JHandUser of(String email, String passwordHash) {
		return new JHandUser(email, passwordHash);
	}

}
