package com.gui.jhand.hand;

import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.HandRank;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.pokersession.SessionType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

import static jakarta.persistence.EnumType.STRING;
import static lombok.AccessLevel.PACKAGE;
import static lombok.AccessLevel.PRIVATE;

@Entity
@Getter
@Builder
@EqualsAndHashCode
@NoArgsConstructor(access = PRIVATE)
@AllArgsConstructor(staticName = "of", access = PACKAGE)
@Table(indexes = @Index(name = "idx_hand_result_session_id", columnList = "sessionId"))
public class HandResult {

	@Id
	private String handId;

	private String sessionId;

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

	private boolean facedThreeBet;

	private boolean foldedToThreeBet;

	private boolean stealOpportunity;

	private boolean stealAttempt;

	private boolean facedSteal;

	private boolean foldedToSteal;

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

}
