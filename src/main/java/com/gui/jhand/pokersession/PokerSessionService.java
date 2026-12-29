package com.gui.jhand.pokersession;

import com.gui.jhand.core.exception.BusinessException;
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
		repository.lockUntilTransactionEnds(identity.userId() + ":" + identity.site());

		repository.findFirstByUserIdAndSiteAndHeroNameNot(identity.userId(), identity.site(), identity.heroName())
			.ifPresent(other -> {
				throw new BusinessException("%s is not your %s account: your account there is %s"
					.formatted(identity.heroName(), identity.site(), other.getHeroName()));
			});

		PokerSession merged = repository
			.findByUserIdAndSiteAndExternalId(identity.userId(), identity.site(), identity.externalId())
			.map(session::mergeWith)
			.orElse(session);
		return repository.save(merged);
	}

}
