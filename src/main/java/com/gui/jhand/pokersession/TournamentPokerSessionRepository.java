package com.gui.jhand.pokersession;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface TournamentPokerSessionRepository
		extends JpaRepository<TournamentPokerSession, String>, JpaSpecificationExecutor<TournamentPokerSession> {

}
