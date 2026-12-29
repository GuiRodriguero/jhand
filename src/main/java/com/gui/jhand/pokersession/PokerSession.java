package com.gui.jhand.pokersession;

import com.gui.jhand.core.poker.PokerSite;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static jakarta.persistence.DiscriminatorType.STRING;
import static jakarta.persistence.InheritanceType.SINGLE_TABLE;
import static lombok.AccessLevel.PROTECTED;
import static org.hibernate.annotations.UuidGenerator.Style.VERSION_7;

@Table(uniqueConstraints = @UniqueConstraint(name = "uk_poker_session_user_id_site_external_id",
		columnNames = { "userId", "site", "externalId" }))
@Entity
@Getter
@EqualsAndHashCode
@Inheritance(strategy = SINGLE_TABLE)
@NoArgsConstructor(access = PROTECTED)
@DiscriminatorColumn(name = "type", discriminatorType = STRING)
public abstract class PokerSession {

	@Id
	@UuidGenerator(style = VERSION_7)
	private UUID id;

	@Column(nullable = false)
	private UUID userId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private PokerSite site;

	@Column(nullable = false)
	private String externalId;

	@Column(nullable = false)
	private String heroName;

	@Enumerated(EnumType.STRING)
	@Column(insertable = false, updatable = false)
	private SessionType type;

	private Integer handCount;

	private Instant startTime;

	private Instant endTime;

	@Column(precision = 12, scale = 2)
	private BigDecimal netProfit;

	protected PokerSession(SessionIdentity identity, SessionType type, Integer handCount, Instant startTime,
			Instant endTime, BigDecimal netProfit) {
		this.userId = identity.userId();
		this.site = identity.site();
		this.externalId = identity.externalId();
		this.heroName = identity.heroName();
		this.type = type;
		this.handCount = handCount;
		this.startTime = startTime;
		this.endTime = endTime;
		this.netProfit = netProfit;
	}

	protected abstract PokerSession mergeResultWith(PokerSession previous);

	PokerSession mergeWith(PokerSession previous) {
		PokerSession merged = mergeResultWith(previous);
		merged.id = previous.id;
		return merged;
	}

	protected SessionIdentity getIdentity() {
		return new SessionIdentity(userId, site, externalId, heroName);
	}

}
