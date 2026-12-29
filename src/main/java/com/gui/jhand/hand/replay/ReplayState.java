package com.gui.jhand.hand.replay;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionStreet;
import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.Card;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.hand.HandResult;
import com.gui.jhand.hand.Position;
import com.gui.jhand.hand.SummarySeats;
import com.gui.jhand.hand.replay.HandReplay.Result;
import com.gui.jhand.hand.replay.HandReplay.Seat;
import com.gui.jhand.hand.replay.HandReplay.Step;
import com.gui.jhand.hand.replay.HandReplay.Street;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gui.jhand.action.ActionStreet.PRE_FLOP;
import static com.gui.jhand.core.utils.ChipsUtils.inBb;
import static java.math.BigDecimal.ZERO;
import static lombok.AccessLevel.PRIVATE;

@AllArgsConstructor(access = PRIVATE)
class ReplayState {

	private static final String ALL_IN = "and is all-in";

	private final SummarySeats summarySeats;

	private final BigDecimal blindValue;

	private final Map<String, Integer> seatNumbers = new HashMap<>();

	private final Map<String, BigDecimal> startingStacks = new HashMap<>();

	private final Map<String, BigDecimal> stacks = new HashMap<>();

	private final Map<String, BigDecimal> streetInvestment = new HashMap<>();

	private final Map<String, BigDecimal> collected = new HashMap<>();

	private final List<Street> streets = new ArrayList<>();

	private final List<Card> board = new ArrayList<>();

	private Integer maxSeats;

	private Integer buttonSeat;

	private String heroName;

	private PocketCards heroCards;

	private BigDecimal pot = ChipsUtils.of(0.0);

	private ActionStreet currentStreet = PRE_FLOP;

	private Board currentNewCards;

	private Board currentBoard;

	private BigDecimal currentPotAtStart = pot;

	private List<Step> currentSteps = new ArrayList<>();

	private ReplayState(SummarySeats summarySeats, BigDecimal blindValue) {
		this.summarySeats = summarySeats;
		this.blindValue = blindValue;
	}

	static ReplayState of(List<Action> actions, BigDecimal blindValue) {
		return new ReplayState(summarySeats(actions), blindValue);
	}

	void accept(Action action) {
		switch (action.getType()) {
			case TABLE_SIZE -> maxSeats = Integer.valueOf(action.getMainInformation());
			case BUTTON_SEAT -> buttonSeat = Integer.valueOf(action.getMainInformation());
			case SEAT_INFO -> seat(action);
			case DEALT_TO_HERO -> {
				heroName = action.getPlayerName();
				heroCards = PocketCards.fromHandHistory(action.getMainInformation());
			}
			case POST_ANTE -> invest(action, action.getAmount(), false);
			case POST_SMALL_BLIND, POST_BIG_BLIND, ACTION_CALL, ACTION_BET -> invest(action, action.getAmount(), true);
			case ACTION_RAISE -> invest(action, action.getAmount().subtract(streetInvestment(action)), true);
			case UNCALLED_BET_RETURNED -> invest(action, action.getAmount().negate(), true);
			case ACTION_FOLD, ACTION_CHECK -> addStep(action, ZERO);
			case FLOP_CARDS, TURN_CARDS, RIVER_CARDS -> newStreet(action);
			case COLLECTED_POT -> collected.merge(action.getPlayerName(), action.getAmount(), BigDecimal::add);
			default -> {
			}
		}
	}

	HandReplay toReplay(HandResult hand) {
		closeStreet();

		List<Seat> seats = seatNumbers.entrySet()
			.stream()
			.sorted(Map.Entry.comparingByValue())
			.map(Map.Entry::getKey)
			.map(this::toSeat)
			.toList();

		List<Result> results = seats.stream().filter(Seat::dealtIn).map(seat -> toResult(seat.playerName())).toList();

		return new HandReplay(hand.getHandId(), hand.getSession().getId(), hand.getSession().getExternalId(),
				hand.getSessionType(), hand.getTime(), blindValue, maxSeats, buttonSeat, seats, streets, results,
				HandReplay.HeroSummary.of(hand));
	}

	private void seat(Action action) {
		seatNumbers.put(action.getPlayerName(), Integer.valueOf(action.getMainInformation()));
		startingStacks.put(action.getPlayerName(), action.getAmount());
		stacks.put(action.getPlayerName(), action.getAmount());
	}

	private void invest(Action action, BigDecimal cost, boolean streetBet) {
		stacks.merge(action.getPlayerName(), cost.negate(), BigDecimal::add);
		pot = pot.add(cost);

		if (streetBet) {
			streetInvestment.merge(action.getPlayerName(), cost, BigDecimal::add);
		}

		addStep(action, action.getAmount());
	}

	private BigDecimal streetInvestment(Action action) {
		return streetInvestment.getOrDefault(action.getPlayerName(), ChipsUtils.of(0.0));
	}

	private void addStep(Action action, BigDecimal amount) {
		String player = action.getPlayerName();
		currentSteps.add(new Step(player, position(player), action.getType(), amount, inBb(amount, blindValue),
				action.getRawLine().endsWith(ALL_IN), pot, stacks.get(player)));
	}

	private void newStreet(Action action) {
		closeStreet();

		currentStreet = action.getStreet();
		currentNewCards = Board.fromString(action.getMainInformation());
		board.addAll(currentNewCards.cards());
		currentBoard = new Board(board);
		currentPotAtStart = pot;
		currentSteps = new ArrayList<>();
		streetInvestment.clear();
	}

	private void closeStreet() {
		streets.add(new Street(currentStreet, currentNewCards, currentBoard, currentPotAtStart, currentSteps));
	}

	private Seat toSeat(String player) {
		BigDecimal startingStack = startingStacks.get(player);
		return new Seat(seatNumbers.get(player), player, position(player), startingStack,
				inBb(startingStack, blindValue), cards(player), player.equals(heroName),
				summarySeats.positionOf(player).isPresent());
	}

	private Result toResult(String player) {
		BigDecimal won = collected.getOrDefault(player, ChipsUtils.of(0.0));
		BigDecimal netProfit = stacks.get(player).add(won).subtract(startingStacks.get(player));
		return new Result(player, position(player), won, netProfit, inBb(netProfit, blindValue), cards(player));
	}

	private Position position(String player) {
		return summarySeats.positionOf(player).orElse(null);
	}

	private PocketCards cards(String player) {
		return player.equals(heroName) ? heroCards : summarySeats.cardsOf(player).orElse(null);
	}

	private static SummarySeats summarySeats(List<Action> actions) {
		SummarySeats seats = new SummarySeats();
		for (Action action : actions) {
			String player = action.getPlayerName();
			switch (action.getType()) {
				case SEAT_HAND_RESULT -> seats.add(player);
				case SUMMARY_POSITION -> seats.setPosition(player, Position.valueOf(action.getMainInformation()));
				case SUMMARY_CARDS -> seats.setCards(player, PocketCards.fromHandHistory(action.getMainInformation()));
				default -> {
				}
			}
		}
		return seats;
	}

}
