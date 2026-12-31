package com.gui.jhand.hand;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionStreet;
import com.gui.jhand.core.exception.BusinessException;
import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.Card;
import com.gui.jhand.core.poker.PocketCards;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static com.gui.jhand.action.ActionStreet.PRE_FLOP;
import static com.gui.jhand.action.ActionStreet.RIVER;
import static java.math.BigDecimal.ZERO;
import static java.math.RoundingMode.HALF_UP;

@Data
public class HandState {

	private final String heroName;

	private String handId;

	private Instant time;

	private PocketCards heroCards;

	private BigDecimal blindValue = ZERO;

	private boolean heroFolded;

	private boolean sawFlop;

	private boolean wentToShowdown;

	private BigDecimal totalPot = ZERO;

	private ActionStreet currentStreet = PRE_FLOP;

	private ActionStreet lastActionStreet = PRE_FLOP;

	private Board board;

	private final HeroChips heroChips = new HeroChips();

	private final PreFlopContext preFlopContext = new PreFlopContext();

	private final HeroPreFlopDecisions heroPreFlop = new HeroPreFlopDecisions();

	private final SummarySeats summarySeats = new SummarySeats();

	private final StreetBetting streetBetting = new StreetBetting();

	private final HeroPostFlopDecisions heroPostFlop = new HeroPostFlopDecisions();

	public HandState(String heroName) {
		this.heroName = heroName;
	}

	public void updateCurrentStreet(ActionStreet street) {
		this.currentStreet = street;
		this.heroChips.newStreet();
		this.streetBetting.newStreet();
	}

	public void setHeroStartingStack(BigDecimal stack) {
		this.heroChips.startWith(stack);
	}

	public void heroPostsAnte(BigDecimal amount) {
		this.heroChips.postDeadMoney(amount);
	}

	public void heroPuts(BigDecimal amount) {
		this.heroChips.put(amount);
	}

	public void heroRaisesTo(BigDecimal amount) {
		this.heroChips.raiseTo(amount);
	}

	public void heroTakesBackUncalledBet(BigDecimal amount) {
		this.heroChips.takeBack(amount);
	}

	public void heroCollects(BigDecimal amount) {
		this.heroChips.collect(amount);
	}

	public void recordPreFlopRaise(String playerName) {
		this.preFlopContext.recordRaise(playerName);
	}

	public void recordPreFlopCall() {
		this.preFlopContext.recordCall();
	}

	public void heroPutsVoluntarilyPreFlop() {
		this.heroPreFlop.putVoluntarily();
	}

	public void heroRaisesPreFlop() {
		this.heroPreFlop.raise();
	}

	public void heroActsFirstInPot(boolean raised) {
		this.heroPreFlop.actFirstInPot(raised);
	}

	public void heroFacesOneRaise(boolean raised, boolean called) {
		this.heroPreFlop.faceOneRaise(raised, called);
	}

	public void heroFacesLoneOpenRaise(boolean folded) {
		this.heroPreFlop.faceLoneOpenRaise(folded);
	}

	public void heroFacesThreeBet(boolean folded) {
		this.heroPreFlop.faceThreeBet(folded);
	}

	public void recordStreetAggression(String playerName) {
		this.streetBetting.recordAggression(playerName);
	}

	public void heroHasCbetOpportunity(boolean bet) {
		this.heroPostFlop.haveCbetOpportunity(bet);
	}

	public void heroFacesCbet(boolean folded) {
		this.heroPostFlop.faceCbet(folded);
	}

	public void heroFacesRiverBet(boolean called) {
		this.heroPostFlop.faceRiverBet(called);
	}

	public void addSummarySeat(String playerName) {
		this.summarySeats.add(playerName);
	}

	public void setSummaryPosition(String playerName, Position position) {
		this.summarySeats.setPosition(playerName, position);
	}

	public void setSummaryCards(String playerName, PocketCards cards) {
		this.summarySeats.setCards(playerName, cards);
	}

	public boolean isPreFlopAggressor(String playerName) {
		return playerName.equals(this.preFlopContext.getLastRaiser());
	}

	public boolean isHeroInHand() {
		return this.heroCards != null && !this.heroFolded;
	}

	public boolean isHero(Action action) {
		return this.heroName.equals(action.getPlayerName());
	}

	public Optional<Position> positionOf(String playerName) {
		return this.summarySeats.positionOf(playerName);
	}

	public Position getHeroPosition() {
		return positionOf(this.heroName).orElseThrow(
				() -> new BusinessException("Hand %s has no summary line for the hero".formatted(this.handId)));
	}

	public PotType getPotType() {
		return this.preFlopContext.potType();
	}

	public boolean isStealOpportunity() {
		return this.heroPreFlop.isFirstInPot() && getHeroPosition().isStealPosition();
	}

	public boolean isStealAttempt() {
		return isStealOpportunity() && this.heroPreFlop.isOpenRaised();
	}

	public boolean isFacedSteal() {
		return this.heroPreFlop.isFacedLoneOpenRaise() && getHeroPosition().isBlind()
				&& positionOf(this.preFlopContext.getOpener()).filter(Position::isStealPosition).isPresent();
	}

	public boolean isFoldedToSteal() {
		return isFacedSteal() && this.heroPreFlop.isFoldedToLoneOpenRaise();
	}

	public Optional<AllInShowdown> getAllInShowdown() {
		if (!this.wentToShowdown || this.lastActionStreet.compareTo(RIVER) >= 0) {
			return Optional.empty();
		}

		List<PocketCards> opponentsCards = this.summarySeats.cardsShownByOpponentsOf(this.heroName);

		if (opponentsCards.size() != 1) {
			return Optional.empty();
		}
		return Optional.of(new AllInShowdown(this.heroCards, opponentsCards.getFirst(), boardAtLastAction()));
	}

	public BigDecimal getNetProfit() {
		return this.heroChips.netProfit();
	}

	public BigDecimal getNetProfitInBb() {
		return inBb(getNetProfit());
	}

	public BigDecimal getAllInEvNetProfit(BigDecimal heroEquity) {
		if (heroEquity == null) {
			return getNetProfit();
		}
		return heroEquity.multiply(this.totalPot).subtract(this.heroChips.getInvested()).setScale(2, HALF_UP);
	}

	public BigDecimal inBb(BigDecimal amount) {
		if (this.blindValue == null || this.blindValue.signum() <= 0) {
			throw new BusinessException(
					"Hand %s has no valid big blind value: %s".formatted(this.handId, this.blindValue));
		}
		return amount.divide(this.blindValue, 2, HALF_UP);
	}

	private Board boardAtLastAction() {
		int cards = switch (this.lastActionStreet) {
			case FLOP -> 3;
			case TURN -> 4;
			default -> 0;
		};
		List<Card> board = this.board == null ? List.of() : this.board.cards();
		return new Board(board.subList(0, Math.min(cards, board.size())));
	}

}