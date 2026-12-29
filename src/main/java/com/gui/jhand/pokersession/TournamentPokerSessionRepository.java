package com.gui.jhand.pokersession;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

interface TournamentPokerSessionRepository
		extends JpaRepository<TournamentPokerSession, UUID>, JpaSpecificationExecutor<TournamentPokerSession> {

}
