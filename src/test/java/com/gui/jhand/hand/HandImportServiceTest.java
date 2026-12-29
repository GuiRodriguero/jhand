package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.exception.BusinessException;
import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.pokersession.*;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mock;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.gui.jhand.hand.HandResultTemplateLoader.handWithNetProfitAt;
import static com.gui.jhand.core.poker.PokerSite.POKERSTARS;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.HERO_NAME;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.identity;
import static com.gui.jhand.pokersession.SessionType.TOURNAMENT;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class HandImportServiceTest extends TestBase {

	private static final String FILE_NAME = "HH20260224 T3978149677 No Limit Hold'em $0.90 + $0.10.txt";

	private static final String SESSION_ID = "T3978149677 No Limit Hold'em $0.90 + $0.10";

	@Mock
	private HandResultBuilder builder;

	@Mock
	private HandResultRepository repository;

	@Mock
	private PokerSessionService pokerSessionService;

	private HandImportService service;

	private String rawHands;

	@Override
	public void init() {
		service = new HandImportService(builder, repository, pokerSessionService);
		rawHands = HandTemplateLoader.heroAtBtn().concat("\n\n\n").concat(HandTemplateLoader.heroAtSB());
	}

	private void givenStoredSession(PokerSession session, long handCount, HandResult firstHand, HandResult lastHand) {
		when(pokerSessionService.save(any())).thenReturn(session);
		when(repository.countBySessionId(session.getId())).thenReturn(handCount);
		when(repository.findFirstBySessionIdOrderByTimeAsc(session.getId())).thenReturn(Optional.of(firstHand));
		when(repository.findFirstBySessionIdOrderByTimeDesc(session.getId())).thenReturn(Optional.of(lastHand));
	}

	@Test
	void should_save_all_hand_results_from_file() {
		Instant firstHandTime = Instant.ofEpochSecond(1771774381);
		HandResult winningHand = handWithNetProfitAt("150.25", firstHandTime.plusSeconds(60));
		HandResult losingHand = handWithNetProfitAt("-50.10", firstHandTime);
		when(builder.build(anyList(), anyString(), any(), anyString())).thenReturn(winningHand, losingHand);
		PokerSession session = valid(TournamentPokerSession.class);
		UUID storedId = UUID.randomUUID();
		HandResult storedHand = winningHand.toBuilder().id(storedId).build();
		List<String> handIds = List.of(winningHand.getHandId(), losingHand.getHandId());
		when(repository.findAllByUserIdAndSiteAndHandIdIn(session.getUserId(), session.getSite(), handIds))
			.thenReturn(List.of(storedHand));
		givenStoredSession(session, 2, losingHand, winningHand);

		assertThatCode(() -> service.saveAllHandResultsFromFile(USER_ID, rawHands, FILE_NAME))
			.doesNotThrowAnyException();

		InOrder inOrder = inOrder(builder, repository, pokerSessionService);
		inOrder.verify(builder)
			.build(anyList(), eq(HandTemplateLoader.heroAtBtn().trim()), eq(TOURNAMENT), eq("GuiRodri2013"));
		inOrder.verify(builder)
			.build(anyList(), eq(HandTemplateLoader.heroAtSB().trim()), eq(TOURNAMENT), eq("GuiRodri2013"));
		inOrder.verify(pokerSessionService)
			.save(argThat(saved -> saved.getUserId().equals(USER_ID) && saved.getSite() == POKERSTARS
					&& saved.getHeroName().equals(HERO_NAME) && saved.getExternalId().equals(SESSION_ID)));
		inOrder.verify(repository).findAllByUserIdAndSiteAndHandIdIn(session.getUserId(), session.getSite(), handIds);
		inOrder.verify(repository)
			.saveAll(List.of(winningHand.storedIn(session, storedId), losingHand.storedIn(session, null)));
		inOrder.verify(repository).countBySessionId(session.getId());
		inOrder.verify(repository).findFirstBySessionIdOrderByTimeAsc(session.getId());
		inOrder.verify(repository).findFirstBySessionIdOrderByTimeDesc(session.getId());
		inOrder.verify(pokerSessionService)
			.save(argThat(saved -> saved instanceof TournamentPokerSession && saved.getHandCount() == 2
					&& firstHandTime.equals(saved.getStartTime())
					&& firstHandTime.plusSeconds(60).equals(saved.getEndTime())));
		inOrder.verifyNoMoreInteractions();
	}

	@Test
	void should_save_tournament_session_with_prize_minus_buy_in() {
		Instant handTime = Instant.ofEpochSecond(1771774381);
		HandResult hand = handWithNetProfitAt("100.00", handTime);
		when(builder.build(anyList(), anyString(), any(), anyString())).thenReturn(hand);
		givenStoredSession(valid(TournamentPokerSession.class), 1, hand, hand);

		service.saveAllHandResultsFromFile(USER_ID, HandTemplateLoader.heroWinsTournament(), FILE_NAME);

		verify(pokerSessionService).save(TournamentPokerSession.of(identity(SESSION_ID), 1, handTime, handTime,
				new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(5.67), 1, true)));
	}

	@Test
	void should_save_cash_session_with_the_sum_of_hands_net_profit() {
		String cashFileName = "HH20260222 Ljuba IV - $0.01-$0.02 - USD No Limit Hold'em.txt";
		String cashSessionId = "HH20260222 Ljuba IV - $0.01-$0.02 - USD No Limit Hold'em";
		Instant firstHandTime = Instant.ofEpochSecond(1771774381);
		HandResult lastHand = handWithNetProfitAt("0.05", firstHandTime.plusSeconds(60));
		HandResult firstHand = handWithNetProfitAt("-0.02", firstHandTime);
		when(builder.build(anyList(), anyString(), any(), anyString())).thenReturn(lastHand, firstHand);
		givenStoredSession(valid(CashPokerSession.class), 2, firstHand, lastHand);

		service.saveAllHandResultsFromFile(USER_ID, rawHands, cashFileName);

		verify(pokerSessionService).save(CashPokerSession.of(identity(cashSessionId), 2, firstHandTime,
				firstHandTime.plusSeconds(60), ChipsUtils.of("0.03"), ChipsUtils.of("0.02")));
	}

	@Test
	void should_store_raw_hand_without_byte_order_mark() {
		when(pokerSessionService.save(any())).thenReturn(valid(TournamentPokerSession.class));
		when(builder.build(anyList(), anyString(), any(), anyString()))
			.thenReturn(handWithNetProfitAt("0.00", Instant.ofEpochSecond(1771774381)));

		service.saveAllHandResultsFromFile(USER_ID, "﻿" + HandTemplateLoader.heroAtBtn(), FILE_NAME);

		verify(builder).build(anyList(), eq(HandTemplateLoader.heroAtBtn().trim()), eq(TOURNAMENT), eq("GuiRodri2013"));
	}

	@Test
	void should_fail_when_the_player_name_is_not_found() {
		String withoutHero = HandTemplateLoader.heroAtBtn().replaceAll("Dealt to .*\\R", "");

		assertThatThrownBy(() -> service.saveAllHandResultsFromFile(USER_ID, withoutHero, FILE_NAME))
			.isInstanceOf(BusinessException.class)
			.hasMessage("Could not find the user's player name in the analysed game %s".formatted(FILE_NAME));

		verifyNoInteractions(builder, repository, pokerSessionService);
	}

	@Test
	void should_do_nothing_if_no_hands_in_file() {
		rawHands = "";

		assertThatCode(() -> service.saveAllHandResultsFromFile(USER_ID, rawHands, FILE_NAME))
			.doesNotThrowAnyException();

		verifyNoInteractions(builder, repository, pokerSessionService);
	}

	@Test
	void should_fail_before_parsing_when_file_name_has_no_session_type() {
		assertThatThrownBy(() -> service.saveAllHandResultsFromFile(USER_ID, rawHands, "My Session.txt"))
			.isInstanceOf(IllegalArgumentException.class);

		verifyNoInteractions(builder, repository, pokerSessionService);
	}

}
