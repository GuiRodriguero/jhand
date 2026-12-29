package com.gui.jhand.pokersession;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

import static com.gui.jhand.pokersession.SessionType.TOURNAMENT;
import static lombok.AccessLevel.PROTECTED;

@Entity
@Getter
@DiscriminatorValue("TOURNAMENT")
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = PROTECTED)
public class TournamentPokerSession extends PokerSession {

	@Column(precision = 12, scale = 2)
	private BigDecimal buyIn;

	@Column(precision = 12, scale = 2)
	private BigDecimal prize;

	private Integer finishPosition;

	private Boolean realMoney;

	private TournamentPokerSession(SessionIdentity identity, Integer handCount, Instant startTime, Instant endTime,
			TournamentResult result) {
		super(identity, TOURNAMENT, handCount, startTime, endTime, result.netProfit());
		this.buyIn = result.buyIn();
		this.prize = result.prize();
		this.finishPosition = result.finishPosition();
		this.realMoney = result.realMoney();
	}

	public static TournamentPokerSession of(SessionIdentity identity, Integer handCount, Instant startTime,
			Instant endTime, TournamentResult result) {
		return new TournamentPokerSession(identity, handCount, startTime, endTime, result);
	}

	public TournamentOutcome getOutcome() {
		return TournamentOutcome.of(prize, finishPosition);
	}

	@Override
	protected PokerSession mergeResultWith(PokerSession previous) {
		if (!(previous instanceof TournamentPokerSession previousTournament)) {
			return this;
		}
		return of(getIdentity(), getHandCount(), getStartTime(), getEndTime(),
				toResult().mergeWith(previousTournament.toResult()));
	}

	private TournamentResult toResult() {
		return new TournamentResult(buyIn, prize, finishPosition, realMoney);
	}

}
