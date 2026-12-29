package com.gui.jhand.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface JHandUserRepository extends JpaRepository<JHandUser, UUID> {

	Optional<JHandUser> findByEmail(String email);

	boolean existsByEmail(String email);

}
