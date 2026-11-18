package com.gui.jhand.hand;

import com.gui.jhand.action.ActionStreet;
import com.gui.jhand.core.exception.BusinessException;
import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.PocketCards;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static com.gui.jhand.action.ActionStreet.PRE_FLOP;
import static com.gui.jhand.hand.PositionUtils.resolvePosition;
import static java.math.BigDecimal.ZERO;
import static java.math.RoundingMode.HALF_UP;

@Data
public class HandState {

	private final String heroName;

	private String handId;

	private final String sessionId;

	private Instant time;

	private PocketCards heroCards;

	private BigDecimal blindValue = ZERO;

	private BigDecimal startingStack;

	private boolean vpip;

	private boolean pfr;

	private boolean heroFolded;

	private boolean sawFlop;

	private boolean wentToShowdown;

	private int preFlopRaiseCount;

	private String preFlopOpener;

	private boolean preFlopPotOpened;

	private boolean openRaiseIntoUnopenedPot;

	private int preFlopCallsSinceLastRaise;

	private boolean heroFirstInPot;

	private boolean heroOpenRaised;

	private boolean threeBetOpportunity;

	private boolean threeBet;

	private boolean facedThreeBet;

	private boolean foldedToThreeBet;

	private boolean heroFacedLoneOpenRaise;

	private boolean heroFoldedToLoneOpenRaise;

	private BigDecimal totalInvested = ZERO;

	private BigDecimal currentStreetInvestment = ZERO;

	private BigDecimal totalCollected = ZERO;

	private BigDecimal totalPot = ZERO;

	private int btnIndex = -1;

	private Map<String, String> summaryLines = new LinkedHashMap<>();

	private ActionStreet currentStreet = PRE_FLOP;

	private Board board;

	public HandState(String heroName, String sessionId) {
		this.heroName = heroName;
		this.sessionId = sessionId;
	}

	public void updateCurrentStreet(ActionStreet street) {
		this.setCurrentStreet(street);
		this.currentStreetInvestment = ZERO;
	}

	public void addTotalInvested(BigDecimal amount) {
		this.totalInvested = this.totalInvested.add(amount);
	}

	public void addCurrentStreetInvestment(BigDecimal amount) {
		this.currentStreetInvestment = this.currentStreetInvestment.add(amount);
	}

	public void addTotalCollected(BigDecimal amount) {
		this.totalCollected = this.totalCollected.add(amount);
	}

	public void subtractTotalInvested(BigDecimal amount) {
		this.totalInvested = this.totalInvested.subtract(amount);
	}

	public void addSummaryLine(String playerName, String summaryLine) {
		this.summaryLines.put(playerName, summaryLine);
	}

	public boolean isHeroInHand() {
		return this.heroCards != null && !this.heroFolded;
	}

	public Optional<Position> positionOf(String playerName) {
		List<String> players = new ArrayList<>(this.summaryLines.keySet());
		int index = players.indexOf(playerName);
		if (index < 0) {
			return Optional.empty();
		}
		return Optional.of(resolvePosition(this.summaryLines.get(playerName), index, this.btnIndex, players.size()));
	}

	public Position getHeroPosition() {
		return positionOf(this.heroName).orElseThrow(
				() -> new BusinessException("Hand %s has no summary line for the hero".formatted(this.handId)));
	}

	public PotType getPotType() {
		return PotType.of(this.preFlopRaiseCount, this.preFlopPotOpened);
	}

	public boolean isStealOpportunity() {
		return this.heroFirstInPot && getHeroPosition().isStealPosition();
	}

	public boolean isStealAttempt() {
		return isStealOpportunity() && this.heroOpenRaised;
	}

	public boolean isFacedSteal() {
		return this.heroFacedLoneOpenRaise && getHeroPosition().isBlind()
				&& positionOf(this.preFlopOpener).filter(Position::isStealPosition).isPresent();
	}

	public boolean isFoldedToSteal() {
		return isFacedSteal() && this.heroFoldedToLoneOpenRaise;
	}

	public BigDecimal getNetProfit() {
		return this.totalCollected.subtract(this.totalInvested);
	}

	public BigDecimal getNetProfitInBb() {
		if (this.blindValue == null || this.blindValue.signum() <= 0) {
			throw new BusinessException(
					"Hand %s has no valid big blind value: %s".formatted(this.handId, this.blindValue));
		}
		return getNetProfit().divide(this.blindValue, 2, HALF_UP);
	}

}