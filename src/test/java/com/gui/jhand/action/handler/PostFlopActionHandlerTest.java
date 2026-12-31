package com.gui.jhand.action.handler;

import com.gui.jhand.TestBase;
import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionType;
import com.gui.jhand.hand.HandState;
import com.gui.jhand.hand.HeroPostFlopDecisions;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.action.ActionStreet.*;
import static com.gui.jhand.action.ActionType.*;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;

class PostFlopActionHandlerTest extends TestBase {

	private static final String HERO = "GuiRodri2013";

	private PostFlopActionHandler handler;

	private HandState state;

	@Override
	public void init() {
		handler = new PostFlopActionHandler();
		state = new HandState(HERO);
		state.updateCurrentStreet(FLOP);
	}

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(ACTION_BET, ACTION_RAISE, ACTION_CALL, ACTION_CHECK,
				ACTION_FOLD);
	}

	@Test
	void should_ignore_actions_on_the_turn() {
		state.recordPreFlopRaise(HERO);
		state.updateCurrentStreet(TURN);

		play(HERO, ACTION_BET);

		assertThat(state.getHeroPostFlop()).isEqualTo(new HeroPostFlopDecisions());
		assertThat(state.getStreetBetting().getAggressions()).isZero();
	}

	@Test
	void should_cbet_as_the_pre_flop_aggressor_with_no_bet_yet() {
		state.recordPreFlopRaise(HERO);

		play("villain", ACTION_CHECK);
		play(HERO, ACTION_BET);

		assertThat(state.getHeroPostFlop().isCbetOpportunity()).isTrue();
		assertThat(state.getHeroPostFlop().isCbet()).isTrue();
		assertThat(state.getStreetBetting().getLastAggressor()).isEqualTo(HERO);
	}

	@Test
	void should_miss_the_cbet_when_checking_as_the_pre_flop_aggressor() {
		state.recordPreFlopRaise(HERO);

		play(HERO, ACTION_CHECK);

		assertThat(state.getHeroPostFlop().isCbetOpportunity()).isTrue();
		assertThat(state.getHeroPostFlop().isCbet()).isFalse();
	}

	@Test
	void should_not_have_a_cbet_opportunity_after_a_donk_bet() {
		state.recordPreFlopRaise(HERO);

		play("villain", ACTION_BET);
		play(HERO, ACTION_CALL);

		assertThat(state.getHeroPostFlop().isCbetOpportunity()).isFalse();
		assertThat(state.getHeroPostFlop().isFacedCbet()).isFalse();
	}

	@Test
	void should_not_have_a_cbet_opportunity_without_being_the_pre_flop_aggressor() {
		state.recordPreFlopRaise("villain");
		state.recordPreFlopRaise(HERO);
		state.recordPreFlopRaise("villain");

		play(HERO, ACTION_BET);

		assertThat(state.getHeroPostFlop().isCbetOpportunity()).isFalse();
	}

	@Test
	void should_fold_to_a_cbet_of_the_pre_flop_aggressor() {
		state.recordPreFlopRaise("villain");

		play(HERO, ACTION_CHECK);
		play("villain", ACTION_BET);
		play(HERO, ACTION_FOLD);

		assertThat(state.getHeroPostFlop().isFacedCbet()).isTrue();
		assertThat(state.getHeroPostFlop().isFoldedToCbet()).isTrue();
	}

	@Test
	void should_call_a_cbet_of_the_pre_flop_aggressor() {
		state.recordPreFlopRaise("villain");

		play("villain", ACTION_BET);
		play(HERO, ACTION_CALL);

		assertThat(state.getHeroPostFlop().isFacedCbet()).isTrue();
		assertThat(state.getHeroPostFlop().isFoldedToCbet()).isFalse();
	}

	@Test
	void should_face_a_raise_instead_of_a_cbet_when_someone_raised_it() {
		state.recordPreFlopRaise("villain1");

		play("villain1", ACTION_BET);
		play("villain2", ACTION_RAISE);
		play(HERO, ACTION_FOLD);

		assertThat(state.getHeroPostFlop().isFacedCbet()).isFalse();
		assertThat(state.getStreetBetting().getAggressions()).isEqualTo(2);
	}

	@Test
	void should_not_face_a_cbet_from_a_player_who_did_not_raise_last_pre_flop() {
		state.recordPreFlopRaise("villain1");

		play("villain2", ACTION_BET);
		play(HERO, ACTION_FOLD);

		assertThat(state.getHeroPostFlop().isFacedCbet()).isFalse();
	}

	@Test
	void should_call_the_first_river_bet() {
		state.updateCurrentStreet(RIVER);

		play("villain", ACTION_BET);
		play(HERO, ACTION_CALL);

		assertThat(state.getHeroPostFlop().isFacedRiverBet()).isTrue();
		assertThat(state.getHeroPostFlop().isCalledRiverBet()).isTrue();
	}

	@Test
	void should_face_a_river_bet_without_calling_when_raising_it() {
		state.updateCurrentStreet(RIVER);

		play("villain", ACTION_BET);
		play(HERO, ACTION_RAISE);

		assertThat(state.getHeroPostFlop().isFacedRiverBet()).isTrue();
		assertThat(state.getHeroPostFlop().isCalledRiverBet()).isFalse();
	}

	@Test
	void should_judge_only_the_first_river_bet_the_hero_faces() {
		state.updateCurrentStreet(RIVER);

		play("villain", ACTION_BET);
		play(HERO, ACTION_RAISE);
		play("villain", ACTION_RAISE);
		play(HERO, ACTION_CALL);

		assertThat(state.getHeroPostFlop().isCalledRiverBet()).isFalse();
	}

	@Test
	void should_not_face_a_river_bet_when_nobody_bet() {
		state.recordPreFlopRaise(HERO);
		state.updateCurrentStreet(RIVER);

		play(HERO, ACTION_BET);

		assertThat(state.getHeroPostFlop()).isEqualTo(new HeroPostFlopDecisions());
		assertThat(state.getStreetBetting().getLastAggressor()).isEqualTo(HERO);
	}

	private void play(String playerName, ActionType type) {
		handler.handle(Action.of(type, state.getCurrentStreet(), playerName, null, ZERO, null), state);
	}

}
