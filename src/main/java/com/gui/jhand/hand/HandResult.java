package com.gui.jhand.hand;

import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.HandRank;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.core.poker.PokerSite;
import com.gui.jhand.pokersession.PokerSession;
import com.gui.jhand.pokersession.SessionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static jakarta.persistence.EnumType.STRING;
import static jakarta.persistence.FetchType.LAZY;
import static lombok.AccessLevel.PACKAGE;
import static lombok.AccessLevel.PRIVATE;
import static org.hibernate.annotations.UuidGenerator.Style.VERSION_7;

@Entity
@Getter
@Builder(toBuilder = true)
@EqualsAndHashCode
@NoArgsConstructor(access = PRIVATE)
@AllArgsConstructor(staticName = "of", access = PACKAGE)
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_hand_result_user_id_site_hand_id",
		columnNames = { "userId", "site", "handId" }),
		indexes = { @Index(name = "idx_hand_result_user_id_time", columnList = "userId, time"),
				@Index(name = "idx_hand_result_session_id_time", columnList = "session_id, time") })
public class HandResult {

	@Id
	@UuidGenerator(style = VERSION_7)
	private UUID id;

	@Column(nullable = false)
	private UUID userId;

	@ManyToOne(fetch = LAZY, optional = false)
	@JoinColumn(name = "session_id")
	private PokerSession session;

	@Enumerated(value = STRING)
	@Column(nullable = false)
	private PokerSite site;

	@Column(nullable = false)
	private String handId;

	@Enumerated(value = STRING)
	private SessionType sessionType;

	private Instant time;

	@Convert(converter = PocketCardsConverter.class)
	private PocketCards heroCards;

	@Enumerated(value = STRING)
	private Position position;

	@Enumerated(value = STRING)
	private PotType potType;

	@Column(precision = 12, scale = 2)
	private BigDecimal blindValue;

	@Column(precision = 12, scale = 2)
	private BigDecimal startingStack;

	private boolean vpip;

	private boolean pfr;

	private boolean sawFlop;

	private boolean wentToShowdown;

	private boolean threeBetOpportunity;

	private boolean threeBet;

	private boolean flatCall;

	private boolean facedThreeBet;

	private boolean foldedToThreeBet;

	private boolean stealOpportunity;

	private boolean stealAttempt;

	private boolean facedSteal;

	private boolean foldedToSteal;

	private boolean cbetOpportunity;

	private boolean cbet;

	private boolean facedCbet;

	private boolean foldedToCbet;

	private boolean facedRiverBet;

	private boolean calledRiverBet;

	@Column(precision = 12, scale = 2)
	private BigDecimal totalInvested;

	@Column(precision = 12, scale = 2)
	private BigDecimal totalCollected;

	@Column(precision = 12, scale = 2)
	private BigDecimal netProfit;

	@Column(precision = 12, scale = 2)
	private BigDecimal netProfitInBb;

	@Column(precision = 5, scale = 4)
	private BigDecimal allInEquity;

	@Column(precision = 12, scale = 2)
	private BigDecimal allInEvNetProfit;

	@Column(precision = 12, scale = 2)
	private BigDecimal allInEvNetProfitInBb;

	@Column(precision = 12, scale = 2)
	private BigDecimal totalPot;

	@Enumerated(value = STRING)
	private HandRank handRank;

	@Convert(converter = BoardConverter.class)
	private Board board;

	@Column(columnDefinition = "text")
	private String rawHand;

	HandResult storedIn(PokerSession session, UUID id) {
		return toBuilder().id(id).userId(session.getUserId()).site(session.getSite()).session(session).build();
	}

}
