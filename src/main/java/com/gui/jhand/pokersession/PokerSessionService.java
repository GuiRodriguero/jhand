package com.gui.jhand.pokersession;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class PokerSessionService {

	private final PokerSessionRepository repository;

	public PokerSession save(PokerSession session) {
		SessionIdentity identity = session.getIdentity();
		repository.lockUntilTransactionEnds(identity.toString());

		PokerSession merged = repository
			.findByUserIdAndSiteAndExternalId(identity.userId(), identity.site(), identity.externalId())
			.map(session::mergeWith)
			.orElse(session);
		return repository.save(merged);
	}

}
