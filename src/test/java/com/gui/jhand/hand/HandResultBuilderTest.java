package com.gui.jhand.hand;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.handler.*;
import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.Card;
import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.equity.EquityCalculator;
import com.gui.jhand.equity.EquityResult;
import com.gui.jhand.parser.PokerStarsParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static com.gui.jhand.action.ActionStreet.SUMMARY;
import static com.gui.jhand.action.ActionType.HAND_RANK;
import static com.gui.jhand.core.poker.HandRank.*;
import static com.gui.jhand.core.poker.PocketCards.fromHandHistory;
import static com.gui.jhand.hand.HandTemplateLoader.*;
import static com.gui.jhand.hand.Position.*;
import static com.gui.jhand.pokersession.SessionType.CASH_GAME;
import static com.gui.jhand.pokersession.SessionType.TOURNAMENT;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(OutputCaptureExtension.class)
class HandResultBuilderTest {

	private HandResultBuilder builder;

	private EquityCalculator equityCalculator;

	private List<Action> actions;

	private PokerStarsParser parser;

	@BeforeEach
	void setUp() {
		parser = new PokerStarsParser();

		List<ActionHandler> handlers = List.of(new HeaderHandler(), new RaiseHandler(), new CollectedHandler(),
				new DealtToHeroHandler(), new UncalledBetHandler(), new PostAnteHandler(), new SeatSummaryHandler(),
				new SummaryPositionHandler(), new SummaryCardsHandler(), new InvestmentHandler(), new TimeHandler(),
				new BoardHandler(), new BigBlindLevelHandler(), new TotalPotHandler(), new SeatInfoHandler(),
				new FoldHandler(), new FlopHandler(), new ShowdownHandler(), new PreFlopActionHandler(),
				new PostFlopActionHandler(), new LastActionStreetHandler());

		equityCalculator = Mockito.mock(EquityCalculator.class);
		builder = new HandResultBuilder(new ActionHandlerRegistry(handlers), new HandRankResolver(),
				new AllInEvResolver(equityCalculator));
	}

	@Test
	void should_replace_the_result_by_the_all_in_ev_with_the_equity_when_the_money_went_in() {
		String hand = validWonWithShowdown();
		when(equityCalculator.calculate(fromHandHistory("Qd Jh"), fromHandHistory("6s 3h"), new Board(List.of())))
			.thenReturn(EquityResult.of(3, 1, 0));

		HandResult result = builder.build(parser.parse(hand), hand, TOURNAMENT, "GuiRodri2013");

		assertThat(result.getAllInEquity()).isEqualTo(new BigDecimal("0.7500"));
		assertThat(result.getAllInEvNetProfit()).isEqualTo(ChipsUtils.of("897.50"));
		assertThat(result.getAllInEvNetProfitInBb()).isEqualTo(ChipsUtils.of("1.12"));
		assertThat(result.getNetProfitInBb()).isEqualTo(ChipsUtils.of("1.90"));
	}

	@Test
	void should_ignore_text_descriptions_when_calculating_rank(CapturedOutput output) {
		String rawHand = validWonWithShowdown();
		List<Action> handActions = new ArrayList<>(parser.parse(rawHand));
		handActions.add(Action.of(HAND_RANK, SUMMARY, "GuiRodri2013", "a flush", ZERO, "private raw text"));
		handActions.add(Action.of(HAND_RANK, SUMMARY, "opponent", "a straight", ZERO, "opponent raw text"));
		handActions.add(Action.of(HAND_RANK, SUMMARY, "GuiRodri2013", "unknown description", ZERO, "unknown raw text"));
		HandResult result = builder.build(handActions, rawHand, TOURNAMENT, "GuiRodri2013");

		assertThat(result.getHandRank()).isEqualTo(PAIR);
		assertThat(output.getOut()).doesNotContain("Hand rank mismatch", "GuiRodri2013", "opponent", "private");
	}

	@Test
	void should_not_compare_or_fallback_when_rank_cannot_be_calculated() {
		String rawHand = validWonWithShowdown().replace("Board [Jc 6c 2c 8s As]", "Board [Jc 6c Xx 8s As]");
		List<Action> handActions = new ArrayList<>(parser.parse(rawHand));
		handActions.add(Action.of(HAND_RANK, SUMMARY, "GuiRodri2013", "a flush", ZERO, "raw"));

		assertThatThrownBy(() -> builder.build(handActions, rawHand, TOURNAMENT, "GuiRodri2013"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Unknown card symbol: X");
	}

	@Test
	void should_build_hand_result_with_showdown() {
		String hand = HandTemplateLoader.validWonWithShowdown();
		actions = parser.parse(hand);

		HandResult expected = HandResult.of(null, null, null, null, "259827261990", TOURNAMENT,
				Instant.ofEpochSecond(1771774381), fromHandHistory("Qd Jh"), UTG, PotType.SINGLE_RAISED,
				ChipsUtils.of(800.0), ChipsUtils.of(2184.0), true, true, true, true, false, false, false, false, false,
				false, false, false, false, false, false, false, false, false, false, ChipsUtils.of(970.0),
				ChipsUtils.of(2490.0), ChipsUtils.of(1520.0), ChipsUtils.of(1.90), null, ChipsUtils.of(1520.0),
				ChipsUtils.of(1.90), ChipsUtils.of(2490.0), PAIR,
				Board.of(Card.fromHandHistory("Jc"), Card.fromHandHistory("6c"), Card.fromHandHistory("2c"),
						Card.fromHandHistory("8s"), Card.fromHandHistory("As")),
				hand);

		assertThat(builder.build(actions, hand, TOURNAMENT, "GuiRodri2013")).isEqualTo(expected);
	}

	@Test
	void should_build_hand_result_with_showdown_lost() {
		String hand = HandTemplateLoader.validLostWithShowdown();
		actions = parser.parse(hand);

		HandResult expected = HandResult.of(null, null, null, null, "259827220105", TOURNAMENT,
				Instant.ofEpochSecond(1771774150), fromHandHistory("2h Ac"), MP, PotType.THREE_BET,
				ChipsUtils.of(600.0), ChipsUtils.of(4889.0), true, true, true, true, false, false, false, true, false,
				false, false, false, false, false, false, false, false, false, false, ChipsUtils.of(2555.0), ZERO,
				ChipsUtils.of(-2555.0), ChipsUtils.of(-4.26), null, ChipsUtils.of(-2555.0), ChipsUtils.of(-4.26),
				ChipsUtils.of(6210.0), PAIR, Board.of(Card.fromHandHistory("Qs"), Card.fromHandHistory("Jd"),
						Card.fromHandHistory("9c"), Card.fromHandHistory("6h"), Card.fromHandHistory("9h")),
				hand);

		assertThat(builder.build(actions, hand, TOURNAMENT, "GuiRodri2013")).isEqualTo(expected);
	}

	@Test
	void should_build_hand_result_without_showdown() {
		String hand = HandTemplateLoader.validWonWithoutShowdown();
		actions = parser.parse(hand);

		HandResult expected = HandResult.of(null, null, null, null, "259827317520", TOURNAMENT,
				Instant.ofEpochSecond(1771774682), fromHandHistory("3d 8c"), BB, PotType.LIMPED, ChipsUtils.of(1200.0),
				ChipsUtils.of(3508.0), false, false, true, false, false, false, false, false, false, false, false,
				false, false, false, false, false, false, false, false, ChipsUtils.of(1275.0), ChipsUtils.of(2550.0),
				ChipsUtils.of(1275.0), ChipsUtils.of(1.06), null, ChipsUtils.of(1275.0), ChipsUtils.of(1.06),
				ChipsUtils.of(2550.0), THREE_OF_A_KIND,
				Board.of(Card.fromHandHistory("8d"), Card.fromHandHistory("Qd"), Card.fromHandHistory("8h")), hand);

		assertThat(builder.build(actions, hand, TOURNAMENT, "GuiRodri2013")).isEqualTo(expected);
	}

	@Test
	void should_not_see_flop_nor_showdown_when_hero_folds_before_them() {
		String hand = heroAtMPWith8Players();

		HandResult result = builder.build(parser.parse(hand), hand, TOURNAMENT, "GuiRodri2013");

		assertThat(result.isSawFlop()).isFalse();
		assertThat(result.isWentToShowdown()).isFalse();
	}

	@Test
	void should_not_three_bet_when_folding_to_an_open_raise_out_of_the_blinds() {
		String hand = heroAtMPWith8Players();

		HandResult result = builder.build(parser.parse(hand), hand, TOURNAMENT, "GuiRodri2013");

		assertThat(result.isThreeBetOpportunity()).isTrue();
		assertThat(result.isThreeBet()).isFalse();
		assertThat(result.isFlatCall()).isFalse();
		assertThat(result.isFacedSteal()).isFalse();
	}

	@Test
	void should_miss_the_cbet_when_checking_the_flop_as_the_pre_flop_aggressor() {
		String hand = heroAtMP();

		HandResult result = builder.build(parser.parse(hand), hand, TOURNAMENT, "GuiRodri2013");

		assertThat(result.isCbetOpportunity()).isTrue();
		assertThat(result.isCbet()).isFalse();
		assertThat(result.isFacedCbet()).isFalse();
	}

	@Test
	void should_call_a_river_bet_and_win_the_pot() {
		String hand = villainMucksAtShowdown().replace("villain8: checks\n*** SHOW DOWN ***",
				"villain8: bets 100\nGuiRodri2013: calls 100\n*** SHOW DOWN ***");

		HandResult result = builder.build(parser.parse(hand), hand, TOURNAMENT, "GuiRodri2013");

		assertThat(result.isFacedRiverBet()).isTrue();
		assertThat(result.isCalledRiverBet()).isTrue();
	}

	@Test
	void should_attempt_a_steal_when_raising_first_in_from_the_small_blind() {
		String hand = heroAtSB();

		HandResult result = builder.build(parser.parse(hand), hand, TOURNAMENT, "GuiRodri2013");

		assertThat(result.isStealOpportunity()).isTrue();
		assertThat(result.isStealAttempt()).isTrue();
	}

	@Test
	void should_not_attempt_a_steal_when_folding_first_in_from_the_small_blind() {
		String hand = cashWithPlayerSittingOut();

		HandResult result = builder.build(parser.parse(hand), hand, CASH_GAME, "GuiRodri2013");

		assertThat(result.isStealOpportunity()).isTrue();
		assertThat(result.isStealAttempt()).isFalse();
	}

	@Test
	void should_face_a_steal_in_the_big_blind_against_the_button() {
		String hand = heroWinsTournament();

		HandResult result = builder.build(parser.parse(hand), hand, TOURNAMENT, "GuiRodri2013");

		assertThat(result.isFacedSteal()).isTrue();
		assertThat(result.isFoldedToSteal()).isFalse();
		assertThat(result.isThreeBetOpportunity()).isTrue();
		assertThat(result.isFlatCall()).isTrue();
	}

	@Test
	void should_build_a_walk_when_everyone_folds_to_the_big_blind() {
		String hand = heroAtBtn();

		HandResult result = builder.build(parser.parse(hand), hand, TOURNAMENT, "GuiRodri2013");

		assertThat(result.getPotType()).isEqualTo(PotType.WALK);
	}

	@Test
	void should_assign_hand_rank_without_board_cards() {
		String hand = validWonWithShowdown().replace("Board [Jc 6c 2c 8s As]", "");
		HandResult result = builder.build(parser.parse(hand), null, TOURNAMENT, "GuiRodri2013");
		assertThat(result.getHandRank()).isEqualTo(HIGH_CARD);
		assertThat(result.getBoard()).isNull();
	}

	@Test
	void should_throw_illegal_argument_exception_when_evaluating_a_card_that_does_not_exist() {
		String hand = validWonWithShowdown().replace("Board [Jc 6c 2c 8s As]", "Board [Jc 6c Xx 8s As]");
		assertThatThrownBy(() -> builder.build(parser.parse(hand), null, TOURNAMENT, "GuiRodri2013"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Unknown card symbol: X");
	}

	@Test
	void should_build_hand_result_with_side_pot() {
		String hand = HandTemplateLoader.validWithSidePot();
		actions = parser.parse(hand);

		HandResult expected = HandResult.of(null, null, null, null, "259859276702", TOURNAMENT,
				Instant.ofEpochSecond(1771975039), fromHandHistory("Ad Ac"), UTG, PotType.FOUR_BET_PLUS,
				ChipsUtils.of(20.0), ChipsUtils.of(1497.0), true, true, true, true, false, false, false, false, false,
				false, false, false, false, false, false, false, false, false, false, ChipsUtils.of(1494.0),
				ChipsUtils.of(2263.0), ChipsUtils.of(769.0), ChipsUtils.of(38.45), null, ChipsUtils.of(769.0),
				ChipsUtils.of(38.45), ChipsUtils.of(4487.0), PAIR,
				Board.of(Card.fromHandHistory("Td"), Card.fromHandHistory("7d"), Card.fromHandHistory("9d"),
						Card.fromHandHistory("2c"), Card.fromHandHistory("3h")),
				hand);

		assertThat(builder.build(actions, hand, TOURNAMENT, "GuiRodri2013")).isEqualTo(expected);
	}

	@Test
	void should_build_hand_result_with_side_pot_and_multiple_winners() {
		String hand = HandTemplateLoader.validWithSidePotAndMultipleWinners();
		actions = parser.parse(hand);

		HandResult expected = HandResult.of(null, null, null, null, "259859212603", TOURNAMENT,
				Instant.ofEpochSecond(1771974739), fromHandHistory("Jc Qc"), SB, PotType.SINGLE_RAISED,
				ChipsUtils.of(50.0), ChipsUtils.of(950.0), true, false, true, true, true, false, true, false, false,
				false, false, true, false, false, false, false, false, false, false, ChipsUtils.of(950.0),
				ChipsUtils.of(2850.0), ChipsUtils.of(1900.0), ChipsUtils.of(38.0), null, ChipsUtils.of(1900.0),
				ChipsUtils.of(38.0), ChipsUtils.of(3050.0), STRAIGHT,
				Board.of(Card.fromHandHistory("3d"), Card.fromHandHistory("2c"), Card.fromHandHistory("As"),
						Card.fromHandHistory("Kh"), Card.fromHandHistory("Th")),
				hand);

		assertThat(builder.build(actions, hand, TOURNAMENT, "GuiRodri2013")).isEqualTo(expected);
	}

	@Test
	void should_use_level_big_blind_when_big_blind_is_posted_short_all_in() {
		String rawHand = heroWithShortBigBlind();
		actions = parser.parse(rawHand);

		HandResult result = builder.build(actions, rawHand, TOURNAMENT, "GuiRodri2013");

		assertThat(result.getBlindValue()).isEqualTo(ChipsUtils.of(60.0));
		assertThat(result.getTotalInvested()).isEqualTo(ChipsUtils.of(25.0));
		assertThat(result.getTotalCollected()).isEqualTo(ChipsUtils.of(50.0));
		assertThat(result.getNetProfit()).isEqualTo(ChipsUtils.of(25.0));
		assertThat(result.getNetProfitInBb()).isEqualTo(ChipsUtils.of(0.42));
		assertThat(result.getTotalPot()).isEqualTo(ChipsUtils.of(50.0));
	}

	@Test
	void should_build_with_hero_starting_stack() {
		actions = parser.parse(heroAtSB());

		assertThat(builder.build(actions, null, TOURNAMENT, "GuiRodri2013").getStartingStack())
			.isEqualTo(ChipsUtils.of(1288.0));
	}

	@Test
	void should_build_with_given_session_type() {
		actions = parser.parse(heroAtBtn());

		assertThat(builder.build(actions, null, CASH_GAME, "GuiRodri2013").getSessionType()).isEqualTo(CASH_GAME);
	}

	@Test
	void should_build_with_btn_position() {
		actions = parser.parse(heroAtBtn());

		assertThat(builder.build(actions, null, TOURNAMENT, "GuiRodri2013").getPosition()).isEqualTo(BTN);
	}

	@Test
	void should_build_with_sb_position() {
		actions = parser.parse(heroAtSB());

		assertThat(builder.build(actions, null, TOURNAMENT, "GuiRodri2013").getPosition()).isEqualTo(SB);
	}

	@Test
	void should_build_with_bb_position() {
		actions = parser.parse(heroAtBB());

		assertThat(builder.build(actions, null, TOURNAMENT, "GuiRodri2013").getPosition()).isEqualTo(BB);
	}

	@Test
	void should_build_with_utg_position() {
		actions = parser.parse(heroAtUTG());

		assertThat(builder.build(actions, null, TOURNAMENT, "GuiRodri2013").getPosition()).isEqualTo(UTG);
	}

	@Test
	void should_build_with_mp_position() {
		actions = parser.parse(heroAtMP());

		assertThat(builder.build(actions, null, TOURNAMENT, "GuiRodri2013").getPosition()).isEqualTo(MP);
	}

	@Test
	void should_build_with_co_position() {
		actions = parser.parse(heroAtCO());

		assertThat(builder.build(actions, null, TOURNAMENT, "GuiRodri2013").getPosition()).isEqualTo(CO);
	}

}
