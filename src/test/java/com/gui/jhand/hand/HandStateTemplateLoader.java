package com.gui.jhand.hand;

import org.instancio.Instancio;

import static com.gui.jhand.action.ActionStreet.FLOP;
import static com.gui.jhand.action.ActionStreet.PRE_FLOP;
import static org.instancio.Select.field;

public class HandStateTemplateLoader {

	public static HandState validGui() {
		return Instancio.of(HandState.class).set(field(HandState::getHeroName), "GuiRodri2013").create();
	}

	public static HandState validHeroDifferentFromAction(String actionPlayerName) {
		return Instancio.of(HandState.class)
			.set(field(HandState::getHeroName), actionPlayerName.concat("different"))
			.create();
	}

	public static HandState validGuiPreFlop() {
		return Instancio.of(HandState.class)
			.set(field(HandState::getHeroName), "GuiRodri2013")
			.set(field(HandState::getCurrentStreet), PRE_FLOP)
			.create();
	}

	public static HandState validGuiPreFlopVpipFalse() {
		return Instancio.of(HandState.class)
			.set(field(HandState::getHeroName), "GuiRodri2013")
			.set(field(HandState::getCurrentStreet), PRE_FLOP)
			.set(field(HeroPreFlopDecisions::isVpip), false)
			.create();
	}

	public static HandState validGuiInHand() {
		return Instancio.of(HandState.class)
			.set(field(HandState::getHeroName), "GuiRodri2013")
			.set(field(HandState::isHeroFolded), false)
			.set(field(HandState::isSawFlop), false)
			.set(field(HandState::isWentToShowdown), false)
			.create();
	}

	public static HandState validGuiFolded() {
		return Instancio.of(HandState.class)
			.set(field(HandState::getHeroName), "GuiRodri2013")
			.set(field(HandState::isHeroFolded), true)
			.set(field(HandState::isSawFlop), false)
			.set(field(HandState::isWentToShowdown), false)
			.create();
	}

	public static HandState validGuiFlop() {
		return Instancio.of(HandState.class)
			.set(field(HandState::getHeroName), "GuiRodri2013")
			.set(field(HandState::getCurrentStreet), FLOP)
			.create();
	}

}
