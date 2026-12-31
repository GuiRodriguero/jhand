# AGENTS.md — jhand

> Guidance for AI agents (and human contributors) working on **jhand**, a Java poker hand-history analyser.
> Read this file **before** writing or changing any code. Follow the conventions described here so that
> generated code is consistent with the existing codebase.

---

## 1. What this project is

`jhand` (**J**ava **hand** analyser) is a Spring Boot backend that **imports PokerStars hand-history text files**,
**parses** each hand, computes **hero-centric poker statistics**, **evaluates hand strength** with its own
lookup-table evaluator, and **persists** the result so it can be queried through paginated REST APIs.

The typical flow is:

1. A client uploads one or more `.txt` hand-history files (`POST /v1/hands/import/batch`).
2. Each file becomes a **poker session** (`externalId` = file name without `.txt`; for a tournament, also without
   the `HHyyyymmdd ` date prefix, so the files of one tournament that crosses midnight —
   `HH20261116 T4047955690 …` and `HH20261117 T4047955690 …` — are **one** session).
3. Each file is split into individual hands and parsed line-by-line into `Action`s.
4. For every hand a `HandResult` is built (hero cards, position, VPIP/PFR, invested/collected, net profit,
   made hand rank, board) and stored in PostgreSQL.
5. A `PokerSession` is stored with its type (cash game / tournament) and its result: the **sum of the hands' net
   profit** for a cash game, **prize − buy-in** for a tournament (see "Tournament session result").
6. The client lists/filters stored hands (`GET /v1/hands`) and sessions (`GET /v1/sessions`).

**Ownership:** every session and hand belongs to a user (`userId`), and every read and write is scoped to it. Players of
the same hand each import their own copy into their own account (their files differ: only their own cards are dealt
face up), so hands are **never shared** between users. Authentication is Spring Security with e-mail/password
and a server-side session (`core.configuration.SecurityConfiguration`): every route requires login except
`POST /v1/auth/register`; `POST /v1/auth/login` (form fields `email`, `password`) answers 204 + the `JSESSIONID` cookie, or
401; `POST /v1/auth/logout` → 204. No permission or bad CSRF token → 403. `user.CurrentUser` reads the logged user from the `SecurityContextHolder`; use it only in authenticated routes.
CSRF is on (`csrf.spa()`): every POST, login and register included, needs the
`X-XSRF-TOKEN` header with the value of the `XSRF-TOKEN` cookie, which any GET issues. Without it the `CsrfFilter` answers 403; on a real server an
anonymous client gets 401 instead, because the error dispatch to `/error` also requires login (MockMvc does not
dispatch errors, so the tests see 403). Logout clears that cookie, so a GET must come before the next login. The **hero** (the tracked
player) is **read from each file** (`HandHistoryAnalyzer.heroOf`): the only player with a `Dealt to <nick> [cards]` line
(`DEALT_TO_HERO`; the first one of the file gives the nick). No such line → `BusinessException` (422). A user may play on several
sites, with **one nickname per site**: each `(site, heroName)` is a **player account** (`GET /v1/player-accounts`, computed
from the sessions, no table of its own). A file of another nickname on a site where the user already has an account →
`BusinessException` (422), checked by `PokerSessionService.save` (`findFirstByUserIdAndSiteAndHeroNameNot`). Several
accounts on one site are not supported yet.

Ids are internal UUIDs (v7). The natural keys are unique **per user and site**: `(userId, site, externalId)` for a
session, `(userId, site, handId)` for a hand (`handId` = the site's hand number; `site` = `core.poker.PokerSite`,
set by the parser that read the file, `PokerStarsParser.getSite()`). Re-importing a file overwrites its hands and its session
and keeps their UUIDs. A session's `handCount`,
`startTime` and `endTime` are read back from **all** its stored hands after each import, and
`PokerSessionService.save` merges the new session with the stored one (`PokerSession.mergeWith`): a cash session is
replaced; a tournament keeps the finish line of whichever file has it (`TournamentResult.mergeWith`). So the files
of one tournament can be imported in any order, together or apart, and re-imported, without counting anything twice.

An **equity calculator** (heads-up, exact hand vs exact hand, all streets) lives in the `equity` package and is
exposed through `POST /v1/equity`. Villain **ranges** are not supported yet.

A **hand replay** (`hand.replay`, `GET /v1/hands/{handId}/replay`) rebuilds one hand for every player, street by
street (stacks, pot, cards), from the stored `rawHand`, to step through it visually.

---

## 2. Tech stack & tooling

| Concern            | Choice                                                                 |
|--------------------|-----------------------------------------------------------------------|
| Language           | **Java 25** (`<java.version>25</java.version>`)                        |
| Framework          | **Spring Boot 4.1.0** (`spring-boot-starter-parent`)                   |
| Web                | `spring-boot-starter-webmvc` (Spring MVC, servlet stack — **not** WebFlux) |
| Persistence        | `spring-boot-starter-data-jpa` + **PostgreSQL** (Hibernate)           |
| Boilerplate        | **Lombok** (annotation processor configured in `maven-compiler-plugin`) |
| Logging            | SLF4J via Lombok `@Slf4j`                                              |
| Build              | Maven (`./mvnw`)                                                       |
| Code formatting    | **`spring-javaformat-maven-plugin`** (runs in the `validate` phase)    |
| Tests              | JUnit 5, **AssertJ**, Mockito, **Instancio**, Spring MVC Test (`MockMvc`), Spring Security Test, Testcontainers |
| CI                 | GitHub Actions (`.github/workflows/pull-request.yml`) runs `./mvnw clean install` on PRs |

### Build & run commands

```bash
# Build + run all tests (formatting is validated automatically in the `validate` phase)
./mvnw clean verify

# Run only the tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=HandResultBuilderTest

# Apply the Spring code format (fixes formatting instead of only validating)
./mvnw spring-javaformat:apply

# Run the application
./mvnw spring-boot:run
```

> **Important:** `spring-javaformat` runs during `validate`. A build **fails** if code is not formatted.
> Always keep new/changed code formatted (run `spring-javaformat:apply` if unsure).

### Infrastructure

- A PostgreSQL instance is required to **run** the app (see `docker-compose.yaml`). The test suite needs **Docker**:
  the integration tests (`IntegrationTestBase`) start their own `postgres:16-alpine` with Testcontainers
  (`PostgresTestConfiguration`, `@ServiceConnection`); everything else is unit tests and `@WebMvcTest` slices. Default datasource in `application.yml`:
  `jdbc:postgresql://localhost:5432/JHand`, user/pass `postgres/postgres`.
- `spring.jpa.hibernate.ddl-auto: update` — schema is auto-managed by Hibernate (no migration tool yet).
  `update` **adds** columns but never alters/drops them: changing a column type, renaming an enum constant
  stored as `STRING`, or adding a primitive `boolean` column to a table with data requires manual SQL or a
  re-import.
- File uploads are configured for large multipart payloads (100 MB) both in Spring and Tomcat.
- CORS is open only to the frontend dev server at `http://localhost:5173` (`WebConfiguration`; `.cors(...)` in the
  `SecurityFilterChain` makes it run before the authentication, so preflights and 401s carry the CORS headers).
- `poker.monte-carlo.iterations` (default `100000`) configures the pre-flop equity Monte Carlo.

---

## 3. Poker / business domain (glossary)

Agents must understand the poker vocabulary to reason about the code correctly.

### Core poker entities (`com.gui.jhand.core.poker`)

- **Card** — an immutable `record Card(Rank rank, Suit suit)`. Parsed from hand-history notation like `As`
  (Ace of spades) via `Card.fromHandHistory(...)`; renders back to the same 2-char notation via `toString()`.
- **Rank** — enum `TWO..ACE` with a display `symbol` (`2..T,J,Q,K,A`) and a numeric `value` (**0..12**, i.e.
  `TWO = 0`, `ACE = 12`; the value is used as an index by the evaluator). Lookup via `Rank.fromSymbol(...)`.
- **Suit** — enum `CLUBS, DIAMONDS, HEARTS, SPADES` with single-char symbols (`c,d,h,s`) and a bit `value`
  (`1, 2, 4, 8`) used by the evaluator's card encoding.
- **PocketCards** — the hero's hole cards (`record PocketCards(List<Card> cards)`). Cards are **sorted by rank
  descending, then suit descending** (`s`, `h`, `d`, `c` — `Suit.value`) in the compact constructor, so
  `equals`/`toString` are canonical whatever the history's order (`Qd Qh` → `Qh Qd`). To group hands by *class*
  (`AKs`, all `QQ` combos), use `StartingHand`, not `PocketCards`. Built from history or DB strings
  (`fromHandHistory` / `fromDb`).
- **StartingHand** — the class of a starting hand, one of the **169** (`record StartingHand(Rank high, Rank low,
  boolean suited)`): `StartingHand.of(pocketCards)` (exactly 2 cards, else `IllegalArgumentException`), `toString`
  `AKs` / `AKo` / `QQ`. `StartingHand.grid()` = the 13×13 grid in row-major order, ranks descending: pairs on the
  diagonal, suited above it (`AKs` row A), offsuit below (`AKo` row K) — the order of the heatmap.
- **Board** — the community cards (`record Board(List<Card> cards)`). The compact constructor makes a
  defensive, **unmodifiable** copy (`List.copyOf`), so `equals`/`hashCode` are the record defaults. Build with
  `Board.fromString("As Kd 7c")` or `Board.of(card1, card2, ...)`.
- **HandRank** — the made-hand category: `HIGH_CARD, PAIR, TWO_PAIR, THREE_OF_A_KIND, STRAIGHT, FLUSH,
  FULL_HOUSE, FOUR_OF_A_KIND, STRAIGHT_FLUSH, ROYAL_FLUSH`. Produced from an evaluator score with
  `HandRank.fromScore(int)`. (`HandRank.fromRawHand(String)` parses the PokerStars summary text; it is
  currently unused in production code.)

### Poker gameplay concepts

- **Hero** — the tracked player, read from the file's `Dealt to` lines (`heroName`). **All statistics are computed only
  for the hero**; every hero-specific `ActionHandler` filters actions with
  `state.isHero(action)`.
- **Street** (`ActionStreet`) — the phases of a hand: `PRE_FLOP, FLOP, TURN, RIVER, SHOWDOWN, SUMMARY`.
- **Position** (`Position` in `com.gui.jhand.hand`) — the hero's seat relative to the button:
  `BTN, SB, BB, CO, MP, UTG`. Blinds/button positions are read by the parser from the summary line; other
  positions are inferred from the distance to the button. This inference is **only accurate for 6-max**.
  Each summary line yields `SEAT_HAND_RESULT` (the player, in seat order), `SUMMARY_POSITION` (`BTN`/`SB`/`BB`, only
  when the line says it) and `SUMMARY_CARDS` (only when the cards were shown or mucked). `SummarySeats` keeps them and
  works for any player: the indexes are the order of the summary seats. `HandState.positionOf(player)` resolves any
  player's position with it (`getHeroPosition()` for the hero; no hero summary line → `BusinessException`).
- **Table line** — `Table '3976713284 1' 3-max Seat #1 is the button` yields `TABLE_INFO` (table name),
  `TABLE_SIZE` (`3`) and `BUTTON_SEAT` (`1`), the numbers in `mainInformation`. The samples have 3/4/6/8/9-max
  tables. No hero handler consumes `TABLE_SIZE`/`BUTTON_SEAT`/`ACTION_CHECK`: they feed the hand replay
  (`ReplayState`). `CARDS_MUCKED` (`X: mucks hand`) is parsed but unused: it has no cards, the replay reads them from
  the summary `Seat N: X mucked [..]`.
- **Players not dealt in** — a seat `is sitting out` / `out of hand` still yields `SEAT_INFO`, but the player has
  **no summary line**, so the summary indexes (positions) only count the players dealt in. Lines that change no
  pot/stack are not parsed on purpose: `doesn't show hand`, disconnections/time-outs, joins/leaves, bounties.
- **Session** (`PokerSession` in `com.gui.jhand.pokersession`) — one imported file. `SessionType`
  (`CASH_GAME`, `TOURNAMENT`) is inferred from the file name (cash names contain stakes like `$0.01-$0.02`,
  tournament names contain `T<number>`). A name matching neither makes the import fail with
  `IllegalArgumentException` (→ HTTP 400).
- **Cash game vs. Tournament** — both are PokerStars hand-history formats that this app parses. The header
  line distinguishes them (e.g. a tournament header contains `Tournament #...` and blind *Levels*, while a
  cash game header contains stake info such as `$0.01/$0.02`). See the sample files under
  `src/test/resources/GuiRodri2013/`. The parser handles both; downstream logic is format-agnostic and works
  off parsed `Action`s. ⚠️ Amounts are **dollars** in cash games and **tournament chips** in tournaments, and
  are stored in the same columns — never aggregate money across sessions of different types.
- **Tournament session result** — a tournament's hands are in chips, but its session `netProfit` is
  **prize − buy-in**, in the buy-in currency. Both come from the history, as `Action`s:
  - The buy-in comes from the header (`Tournament #…, $0.45+$0.05 USD` / play money `21250+3750` / bounty
    `10625+10625+3750`) as `TOURNAMENT_BUY_IN`, the sum of all its parts (prize pool + bounty + rake). Absent
    means freeroll (0).
  - The finish line comes as `TOURNAMENT_FINISH` (`X wins the tournament [and receives $5.67] - congratulations!`,
    `X finished the tournament [in 2nd place] [and received $3.70.]`), with the placement and the prize.
  - `TournamentSessionCollector` (in `hand`) folds them per file into a `TournamentResult`, from which
    `TournamentPokerSession.of(...)` derives the result.
  - `realMoney` = the buy-in or the prize has `$`; play-money results are shown without `$`.
  - `netProfit` is always `prize − buyIn`; `prize` and `finishPosition` are never `null`. No hero finish line (a
    tournament still running, or a truncated export) → `prize` **0** (so `netProfit` is **−buy-in**; a freeroll gives
    0). A placement that cannot be read (no finish line, or `finished the tournament` without `in Nth place`) →
    `finishPosition` **0** = `TournamentResult.UNKNOWN_FINISH_POSITION` (a real placement is always ≥ 1; the client
    shows it as unknown).
  - **Outcome** (`TournamentOutcome.of(prize, finishPosition)`, exposed as `TournamentPokerSession.getOutcome()`,
    no column): `WINNER` (`finishPosition` 1), `IN_THE_MONEY` (ITM: `prize` > 0), `OUT_OF_THE_MONEY` (`prize` 0,
    including a tournament without finish line). Use it instead of re-deriving from prize/placement.
  - Re-entries and bounties won are not accounted for yet.
  - ⚠️ **Spin & Go** (3-max, random prize multiplier): the history only says `X wins the tournament -
    congratulations!`, **without the amount** (it is only in PokerStars' tournament summary file, which is not
    imported). A Spin & Go win is stored as `WINNER` with `prize` 0 (so `netProfit` −buy-in): it counts as a win and
    as ITM, but its money is missing from the profit/ROI.
- **Ante / Small Blind / Big Blind** — forced bets posted before the deal; tracked as hero investment.
  The big blind **of the level** is stored as `blindValue`; it is read from the hand header (`Level II (30/60)` /
  `($0.01/$0.02 USD)`, `BIG_BLIND_LEVEL` action → `BigBlindLevelHandler`), **not** from the posted BB, which can
  be a partial all-in.
- **Equity** — the share of the pot a hand wins on average against a known opponent hand, given the known
  board (`EquityResult`: hero/villain equity, tie probability, scenario counts).

### Hero statistics (computed per hand into `HandResult`)

- **VPIP** (*Voluntarily Put money In Pot*) — `true` if the hero voluntarily called or raised pre-flop
  (blinds/antes do **not** count). Set by `InvestmentHandler` / `RaiseHandler`.
- **PFR** (*Pre-Flop Raise*) — `true` if the hero raised pre-flop. Set by `RaiseHandler`.
- **sawFlop / wentToShowdown** — `true` if the hero was still in the hand (`HandState.isHeroInHand()`: dealt cards
  and no `ACTION_FOLD`, `FoldHandler`) when the flop was dealt (`FLOP_CARDS`, `FlopHandler`) / at `*** SHOW DOWN ***`
  (`SHOWDOWN_HEADER`, `ShowdownHandler`). An all-in pre-flop that runs out counts as both. Persisted per hand; the
  session percentages are computed on read (`SessionHandStats`), "won" meaning `totalCollected > 0` (a split pot
  counts as won):
  - **WTSD** (*Went To ShowDown*) = showdowns / flops seen;
  - **W$SD** (*Won $ at ShowDown*) = showdowns won / showdowns;
  - **WWSF** (*Won When Saw Flop*) = pots won after seeing the flop / flops seen.
  A percentage whose denominator is 0 (no flop / no showdown in the session) is `null`, not 0.
- **Pre-flop context** — `PreFlopActionHandler` watches the pre-flop `ACTION_CALL`/`ACTION_RAISE`/`ACTION_FOLD` of
  **every** player (raise count, opener, limps, calls since the last raise), and judges each hero decision against
  the context **before** that decision updates it. Blinds and antes never open the pot. Per hand (persisted):
  - **threeBetOpportunity / threeBet / flatCall** — the hero acted facing exactly one raise / and re-raised / and
    called.
  - **facedThreeBet / foldedToThreeBet** — the hero made the first raise and acted facing exactly the second one /
    and folded (facing a 4-bet after a cold 3-bet is not counted).
  - **stealOpportunity / stealAttempt** — the hero acted first in an unopened pot (no limp, no raise) from CO, BTN
    or SB (`Position.isStealPosition()`) / and raised.
  - **facedSteal / foldedToSteal** — the hero, in SB or BB (`Position.isBlind()`), faced a single raise made into an
    unopened pot from CO/BTN/SB, with no caller in between / and folded.
  The steal flags need positions, known only after the summary: the handler records the position-free facts
  (`HeroPreFlopDecisions.firstInPot`, `facedLoneOpenRaise`, ...) and `HandState.isStealOpportunity()` / `isStealAttempt()` /
  `isFacedSteal()` / `isFoldedToSteal()` combine them with the positions when the `HandResult` is built. Session percentages: 3-Bet = `threeBet / threeBetOpportunity`, Flat = `flatCall / threeBetOpportunity`, Fold to 3-Bet,
  Steal = `stealAttempt / stealOpportunity`, Fold to Steal; `null` without opportunity, like WTSD.
- **Post-flop decisions** — `PostFlopActionHandler` watches the `ACTION_BET`/`ACTION_RAISE`/`ACTION_CALL`/`ACTION_CHECK`/
  `ACTION_FOLD` of every player on the **flop** and the **river**, keeping the street's aggressions (`StreetBetting`:
  bets + raises and the last aggressor, reset on every street). The pre-flop aggressor is the **last** pre-flop raiser
  (`PreFlopContext.lastRaiser`). Each hero decision is judged before it updates the street. Per hand (persisted, in
  `HeroPostFlopDecisions`):
  - **cbetOpportunity / cbet** — the hero is the pre-flop aggressor and acted on the flop with no bet yet (a donk bet
    removes the opportunity) / and bet.
  - **facedCbet / foldedToCbet** — the hero acted facing the flop's only bet, made by the pre-flop aggressor (a raise in
    between means the hero faces a raise, not a c-bet) / and folded.
  - **facedRiverBet / calledRiverBet** — the first time the hero acted on the river facing a bet or raise / and called.
  Percentages: C-Bet = `cbet / cbetOpportunity`, Fold to C-Bet, River call = `calledRiverBet / facedRiverBet`, River
  call won = pots won / river calls (`totalCollected > 0`).
  All the percentages are computed by `HeroStats.of(List<? extends HeroDecisions>)`: `HeroDecisions` is the read
  contract (one accessor per flag + `totalCollected`, `wonPot()`) implemented by `SessionHand` (session stats) and the
  `HandOutcome` projection (results report).
- **potType** (`PotType`, persisted) — the pot of the **whole hand** by its pre-flop action among all players, from
  the same context (`HandState.getPotType()` = `PotType.of(raiseCount, potOpened)` of `PreFlopContext`): `WALK` (nobody
  entered: everyone folded to the BB), `LIMPED` (calls, no raise), `SINGLE_RAISED` (1 raise), `THREE_BET` (2),
  `FOUR_BET_PLUS` (3+). It does not depend on what the hero did: a hero who folds to a 3-bet is in a `THREE_BET` pot.
- **totalInvested** — sum of chips the hero put in the pot (raises count only the incremental cost over the
  current street investment; uncalled bets returned to the hero are subtracted via `UncalledBetHandler`).
- **totalCollected** — chips the hero won from pots (`CollectedHandler`).
- **netProfit** — `totalCollected - totalInvested` (computed in `HandState.getNetProfit()`).
- **netProfitInBb** — `netProfit / blindValue` (scale 2, `HALF_UP`). It is the unit comparable across cash games
  and tournaments. A `null`, zero or negative `blindValue` is impossible in a real poker game, so
  `HandState.getNetProfitInBb()` throws `BusinessException` (→ HTTP 422).
- **All-in EV** (`allInEquity`, `allInEvNetProfit`, `allInEvNetProfitInBb`, computed **on import** and persisted:
  pre-flop equity is a Monte Carlo, too costly to recompute on read) — the result "without luck". A hand is
  adjusted when the hero went to showdown and the **last betting action of any player** (`LastActionStreetHandler`,
  `HandState.lastActionStreet`, default `PRE_FLOP`) was **before the river**: in No-Limit that only happens when the
  money is in, so the rest of the board was run out. `HandState.getAllInShowdown()` gives the spot: hero cards, the
  only opponent's cards (summary `showed [..]` / `mucked [..]`) and the board **dealt when the money went in** (0, 3
  or 4 cards of the final board). `AllInEvResolver` asks `EquityCalculator` the hero's equity (wins + half the ties:
  the hero's share of the pot), stored as `allInEquity` (4 decimals); then
  `allInEvNetProfit = allInEquity × totalPot − totalInvested`. Every other hand keeps `allInEquity` `null` and
  `allInEvNetProfit = netProfit`. Limits: **heads-up only** — a multiway all-in (2+ opponents at showdown, side pots)
  is not adjusted (the calculator is one hand vs one hand); the pot is taken before rake (cash EV slightly
  optimistic); the pre-flop equity is a Monte Carlo estimate, so a re-import can move it in the 3rd decimal.
- **totalPot** — the `Total pot` of the summary (before rake, side pots included), `TotalPotHandler`.
- **startingStack** — the hero's stack at the start of the hand, read from the seat line
  (`Seat 1: Hero (1500 in chips)` / `($2.24 in chips)`, `SEAT_INFO` → `SeatInfoHandler`).
- **handRank** — computed by `HandRankResolver` with the **hero's pocket cards + the final board**, using the
  `evaluator`. Pre-flop-only hands are classified as `PAIR` or `HIGH_CARD`. It is **always set** — including
  when the hero folded (it then means "what the hero would have made").
- **board** — community cards (may be `null` if the hand ended pre-flop).
- **rawHand** — the original PokerStars text of the hand (`text` column), as produced by
  `HandHistoryAnalyzer.splitHands`: the **only** place that cleans the file — it removes the file's byte order mark
  `U+FEFF` once (`trim()` does not), splits the hands on blank lines and trims each one. The same string is parsed
  and stored. The parser knows nothing about the BOM; it only `strip()`s each line (PokerStars lines end with a
  space, e.g. `checks `). It is the source the hand replay re-parses on read; it is not exposed in the hand list
  (`HandResultSummaryResponse`).

---

## 4. Architecture & package layout

Root package: `com.gui.jhand`. Code is **organised by domain/feature**, not by technical layer.

```
com.gui.jhand
├── JhandApplication            # Spring Boot entry point
│
├── core                        # cross-cutting, domain-agnostic building blocks
│   ├── poker                   # pure poker value objects (Card, Rank, Suit, Board, PocketCards, StartingHand,
│   │                           #   HandRank, PokerSite)
│   ├── utils                   # ChipsUtils (money/BigDecimal helpers)
│   ├── exception               # BusinessException (violated poker/business rule), ResourceNotFoundException
│   ├── web                     # GlobalExceptionHandler (@RestControllerAdvice, ProblemDetail)
│   └── configuration           # WebConfiguration (CORS, MVC)
│
├── user                        # JHandUser (table jhand_user), registration, JHandUserDetailsService (JHandUser → AuthenticatedUser),
│                               #   CurrentUser (id/email of the logged user), web.AuthRestService (/v1/auth/register, /me)
│
├── action                      # the "Action" domain: a single parsed event in a hand
│   ├── Action, ActionType, ActionStreet
│   └── handler                 # Strategy handlers that fold Actions into HandState
│       ├── ActionHandler (interface) + ActionHandlerRegistry
│       └── *Handler (one per concern: Header, Time, BigBlindLevel, PostAnte, Investment, Raise,
│                       DealtToHero, Board, Collected, UncalledBet, TotalPot, SeatInfo, SeatSummary,
│                       Fold, Flop, Showdown, PreFlopAction (every player's pre-flop context),
│                       PostFlopAction (c-bet, fold to c-bet, river call),
│                       LastActionStreet (street of the last betting action of any player))
│
├── parser                      # turns raw hand-history text into a List<Action>
│   ├── PokerStarsParser, ParserContext
│   ├── ParsingRule, ActionMapper (functional), PokerStarsParsingRuleFactory
│
├── evaluator                   # 5/6/7-card hand evaluator (Cactus Kev + Senzee perfect hash)
│   ├── HandEvaluator           # public entry point: eval(Card[]) -> HandEvaluationResult; hot loops: encode(cards) once,
│   │                           #   then score(int[]) per scenario
│   ├── HandEvaluationResult    # record(score, handRank); lower score = stronger hand
│   └── HandEvaluatorTables, HandEvaluatorUtils, SenzeeHash  # package-private internals
│
├── equity                      # heads-up equity calculator
│   ├── web                     # EquityRestService (POST /v1/equity), EquityRequest, EquityResponse
│   ├── EquityCalculator        # @Service; picks a strategy by board length
│   ├── EquityCalculationStrategy (sealed) + PreFlop/Flop/Turn/River*EquityCalculation
│   ├── ShowdownEvaluator       # one per calculation: encodes the known cards once, evaluates each runout (not thread-safe)
│   ├── Deck, EquityCounter, EquityEvaluationWinner, EquityResult
│
├── hand                        # the "HandResult" aggregate (the analysed hand)
│   ├── HandResult              # JPA @Entity (persisted aggregate)
│   ├── HandState               # mutable accumulator used while building a HandResult; owns the aggregates
│   │                           #   below and is the only one that changes them:
│   ├── HeroChips               #   hero's starting stack, invested, street investment, collected
│   ├── PreFlopContext          #   pre-flop action of every player (raises, opener, last raiser, limps, calls since last raise)
│   ├── HeroPreFlopDecisions    #   hero's VPIP/PFR, 3-bet, flat call and steal facts
│   ├── SummarySeats            #   players of the summary in order, positionOf (explicit or inferred), cardsOf
│   ├── StreetBetting           #   aggressions (bets + raises) and last aggressor of the current street
│   ├── HeroPostFlopDecisions   #   hero's c-bet, fold to c-bet and river call facts
│   ├── HandResultBuilder       # orchestrates handlers to build a HandResult
│   ├── HandRankResolver        # hero cards + board -> HandRank (uses evaluator)
│   ├── AllInEvResolver         # HandState.getAllInShowdown() -> hero equity (uses equity.EquityCalculator)
│   ├── AllInShowdown           # record: hero cards, villain cards, board when the money went in
│   ├── SessionCollector        # folds a file's hands into its PokerSession; one impl per SessionType:
│   │                           #   CashSessionCollector, TournamentSessionCollector
│   ├── HandImportService       # import use case (write side): analyzes the file, then saves the result
│   ├── HandHistoryAnalyzer     # file text -> AnalyzedSession (split, parse, hero, build); no transaction, no database
│   ├── AnalyzedSession         # record: session identity, collector, built hands
│   ├── AnalyzedSessionService  # saves an AnalyzedSession in one transaction
│   ├── HandResultQuery         # read use case (Page<HandResult>; findAllBySessionId, ordered by time;
│   │                           #   findByHandId → ResourceNotFoundException)
│   ├── HandResultFilter        # query criteria record (bound from request params)
│   ├── HandResultCriteria      # filters of the cross-session reports (sessionType, from, to, position)
│   ├── HandOutcome             # projection record (handId, time, position, potType, heroCards, startingStack,
│   │                           #   blindValue, netProfitInBb, allInEvNetProfitInBb, totalCollected + every hero
│   │                           #   decision flag), implements HeroDecisions:
│   │                           #   HandResultQuery.findAllOutcomes selects only these columns, never rawHand
│   ├── HandResultRepository    # Spring Data JPA repository
│   ├── HandResultSpecification # dynamic query predicates
│   ├── HeroDecisions           # read contract of the hero's decision flags (SessionHand, HandOutcome)
│   ├── Position, PotType
│   ├── BoardConverter, PocketCardsConverter  # JPA AttributeConverters
│   ├── web                     # REST layer for this domain
│   │   ├── HandImportRestService, HandResultRestService  # @RestController(s)
│   │   └── HandResultSummaryResponse (response record)
│   │
│   ├── stats                   # hero statistics of one session, computed on read from its hands
│   │   ├── SessionHandStatsQuery   # read use case: HandResultQuery.findAllBySessionId → SessionHandStats
│   │   ├── HeroStats               # record: every hero percentage (VPIP ... River call won); of(List<? extends HeroDecisions>)
│   │   ├── StackDepth, VsRaiseDecision  # results report keys: starting stack in bb (<12, 12-25, 25-40, 40+) and
│   │   │                           #   the decision facing one raise (FOLD, FLAT, THREE_BET)
│   │   ├── SessionHandStats        # record: chart points (cumulative profit, stack), HeroStats, bb/100,
│   │   │                           #   best/worst hand (in bb), result by position; of(List<SessionHand>)
│   │   ├── SessionHand             # read DTO of HandResult (the fields the stats need); of(HandResult)
│   │   ├── ResultsReportQuery      # read use case: HandResultQuery.findAllOutcomes(criteria) → ResultsReport
│   │   ├── ResultsReport           # record: win/loss in bb (total, with/without showdown), bb/100, sampled chart
│   │   │                           #   points, breakdown by position, pot type, month, stack depth and
│   │   │                           #   decision vs one raise (per stack depth), HeroStats, heatmap of the 169 starting
│   │   │                           #   hands; of(List<HandOutcome>, ZoneId)
│   │   └── web
│   │       ├── SessionHandStatsRestService  # GET /v1/sessions/{sessionId}/hand-stats (here, not in
│   │       │                                #   pokersession, because it reads hands)
│   │       ├── SessionHandStatsResponse     # response record
│   │       ├── HeroStatsResponse            # response record shared by both endpoints
│   │       ├── ResultsRestService           # GET /v1/results (every session, filtered)
│   │       └── ResultsReportResponse        # response record
│   │
│   └── replay                  # visual replay of one hand (every player), rebuilt on read from rawHand
│       ├── HandReplayQuery     # read use case: HandResultQuery.findByHandId → PokerStarsParser.parse(rawHand)
│       │                       #   → HandReplay.of(hand, actions)
│       ├── HandReplay          # record: header, seats, streets (actions with pot/stack after), results,
│       │                       #   heroSummary (stored HandResult fields: pot type, all-in EV, decisions...)
│       ├── ReplayState         # mutable accumulator folding the Actions of all players (like HandState)
│       └── web
│           ├── HandReplayRestService  # GET /v1/hands/{handId}/replay
│           └── HandReplayResponse     # response record
│
└── pokersession                # the "PokerSession" aggregate (one imported file)
    ├── SessionIdentity         # record: userId, site, externalId, heroName (what the session factories receive)
    ├── PokerSession            # abstract JPA @Entity (id, userId, externalId, heroName, type, handCount, startTime, endTime,
    │                           #   netProfit); SINGLE_TABLE inheritance, discriminator = the `type` column.
    │                           #   startTime/endTime = time of the first/last hand of the file
    ├── CashPokerSession        # netProfit = sum of the hands (dollars); + bigBlind (of the first hand)
    ├── TournamentPokerSession  # netProfit = prize - buyIn; + buyIn, prize, finishPosition, realMoney; getOutcome()
    ├── TournamentOutcome       # WINNER / IN_THE_MONEY / OUT_OF_THE_MONEY, of(prize, finishPosition)
    ├── SessionType             # CASH_GAME / TOURNAMENT, inferred from the file name
    ├── TournamentResult        # record: buy-in, prize, placement, realMoney; netProfit(); UNKNOWN_FINISH_POSITION
    ├── PokerSessionService     # write use case (create, or merge with the stored session: mergeWith)
    ├── PokerSessionQuery       # read use case (Page<PokerSession> by PokerSessionFilter (type, site) +
    │                           #   PokerSessionSpecification; findById → NotFoundException; findAllAccounts)
    ├── PlayerAccount           # record: site, heroName, sessions, hands (one per account, grouped from the sessions)
    ├── PokerSessionRepository
    ├── TournamentResultsQuery  # read use case: TournamentPokerSessionRepository (subtype repository, filtered by
    │                           #   the discriminator) + TournamentPokerSessionSpecification → TournamentResultsReport
    ├── TournamentResultsReport # record: Summary (tournaments, buy-ins, prizes, net, ROI, ITM %, wins, average),
    │                           #   cumulative profit points, Summary by buy-in; of(List<TournamentPokerSession>)
    ├── TournamentResultsCriteria  # realMoney, from, to (tournament start)
    ├── PokerSessionUtils       # normalizeExternalId(fileName, type): strip ".txt" + the type's rule
    │                           #   (SessionType.toExternalId: tournament drops the "HHyyyymmdd " prefix)
    └── web
        ├── PokerSessionRestService  # GET /v1/sessions, GET /v1/sessions/{sessionId}
        ├── PlayerAccountRestService, PlayerAccountResponse  # GET /v1/player-accounts
        ├── TournamentResultsRestService, TournamentResultsResponse  # GET /v1/tournament-results
        ├── PokerSessionResponse     # sealed response interface; of(entity) picks the per-type record
        └── CashSessionResponse, TournamentSessionResponse  # one response record per SessionType
```

### Dependency rules (who knows whom)

- **`core.poker` is the innermost domain** — it depends on nothing else in the project and must stay pure
  (no Spring, no JPA, no framework imports). Everything may depend on it.
- **`evaluator` depends only on `core.poker`.** Plain Java, static API, no Spring.
- **`equity` depends on `core.poker` and `evaluator`.** It must not know `hand`, `action` or `parser`.
- **`parser` depends only on `action` and `core`.** It produces `Action`s and never touches `HandState`,
  JPA, or Spring. It is a plain-Java engine (`PokerStarsParser` is instantiated with `new`, not injected).
- **`action.handler` depends on `action`, `hand` (HandState), and `core`.** Handlers mutate `HandState`.
- **`hand` depends on `action`, `parser`, `evaluator`, `equity` (`EquityCalculator`, for the all-in EV), `pokersession` (service, `SessionType`, `normalizeExternalId`, and the session factories
  `CashPokerSession.of` / `TournamentPokerSession.of` + `TournamentResult`), and
  `core`.** It is the application/persistence layer for hands.
- **`hand.stats` depends on `hand` only through its public API** (`HandResultQuery`, `HandResult`, `Position`) and
  on `core`. `HandResultRepository` stays package-private in `hand`: a sub-package reaches the data through
  `HandResultQuery`, never by making the repository public.
- **`hand.replay` depends on `hand` only through its public API** (`HandResultQuery`, `HandResult`, `Position`,
  `SummarySeats`), on `parser`/`action` (it re-parses `rawHand`), and on `core`. It never touches handlers or
  `HandState`: `ReplayState` folds **all players'** actions with its own `switch` over the `ActionType`s it uses
  (the hero handlers only track the hero). A new event the replay must show goes into that `switch`.
- **`pokersession` depends on nothing but `core`** (its `web` also on `user`). It must not know `hand`.
- **`user` depends on nothing, and only `*.web` may depend on it.** Controllers read `currentUser.getId()` and pass the
  `userId` as the **first argument** of every service/query; it never comes from a request parameter. Read it before any
  parallel stream (it will be bound to the request thread).
- **`*.web` (controllers) depend only on their domain's services/queries and domain objects**, never directly
  on repositories, the parser, or handlers.
- Direction of flow: `web → service (Import/Query) → builder/handlers/parser → domain (core.poker)`.

**Normalize at the boundary.** Inputs are normalized once, at the entry of the use case, and passed down
already clean. Example: `HandHistoryAnalyzer` derives the `SessionType` from the file name once, turns the file name
into an `externalId` with `PokerSessionUtils.normalizeExternalId(fileName, type)`, and passes them
down (`SessionIdentity` to the `SessionCollector`, the type to `HandResultBuilder`); none of those re-normalize or re-derive.

**Polymorphism over type checks.** Behaviour that differs between cash games and tournaments lives in a
per-type class (`CashPokerSession`/`TournamentPokerSession`, `CashSessionCollector`/`TournamentSessionCollector`).
The only place that branches on `SessionType` is the exhaustive `switch` in `SessionCollector.of`; do not add
`if (type == TOURNAMENT)` checks or type-specific nullable parameters to shared methods.

**Known dependency debts** (do not copy these patterns; fix them when touching the area):

- `hand ↔ action.handler` cycle: handlers mutate `hand.HandState` while `hand.HandResultBuilder` uses the
  handler registry.
- `HandRank.fromScore` (in `core.poker`) encodes the Cactus Kev score ranges, which are an `evaluator`
  implementation detail.
- `ChipsUtils` (in `core`) uses Spring's `StringUtils`.

### CQRS-flavoured separation

Write and read use cases are separated:

- **Write side:** `HandImportRestService` → `HandImportService` (**not** transactional) → `HandHistoryAnalyzer`
  (`HandResultBuilder` + the file's `SessionCollector`, fed every hand; the CPU work, all-in Monte Carlo included, holds
  no database connection) → `AnalyzedSessionService.save(...)` (`@Transactional`) →
  `PokerSessionService.save(...)` (the hands' FK needs the session first) →
  `HandResultRepository.saveAll(...)` with `HandResult.storedIn(session, storedId)` (sets the owner, the session and the
  UUID the hand already had, if any) → `PokerSessionService.save(...)` again, with the count and times of **all** the
  stored hands. `PokerSessionService.save` first takes a Postgres advisory lock on `(userId, site)` until the
  transaction ends: the files of a batch are imported in parallel (the hands are built before the lock), two of them can
  be the same tournament, and the one-nickname-per-site check must see the other files of the batch.
- **Read side (hands):** `HandResultRestService` → `HandResultQuery` (`@Transactional(readOnly = true)`) →
  `HandResultRepository.findAll(spec, pageable)` (returns `Page<HandResult>`) → the controller maps with
  `HandResultSummaryResponse::of`.
- **Read side (sessions):** `PokerSessionRestService` → `PokerSessionQuery.findAllSessions(userId, type, pageable)`
  (returns `Page<PokerSession>`) → the controller maps with `PokerSessionResponse::of`.
- **Read side (session hand stats, `hand.stats`):** `SessionHandStatsRestService` →
  `SessionHandStatsQuery.getStats(userId, sessionId)` → `HandResultQuery.findAllBySessionId` →
  `HandResultRepository.findAllByUserIdAndSessionIdOrderByTimeAscHandIdAsc` (returns the `HandResult` entities, backed by
  the `idx_hand_result_session_id_time` index) → the query maps them with `SessionHand::of` → `SessionHandStats.of(hands)`
  → `SessionHandStatsResponse::of`. Repositories return entities; the `*Query` converts them to DTOs.
  Computed on every request on purpose: a session has hundreds to a few thousand hands, and computing on read
  means a new stat applies to every session without a re-import. Cache it (evicted on import) before
  persisting it, and only if a measurement shows it is slow.
- **Read side (results report, `hand.stats`):** `ResultsRestService` (binds `HandResultCriteria` with
  `@ModelAttribute` + `zone`) → `ResultsReportQuery.getReport(userId, criteria, zone)` → `HandResultQuery.findAllOutcomes` (by `userId`, `idx_hand_result_user_id_time`) →
  `HandResultRepository.findBy(withCriteria(userId, criteria), q -> q.as(HandOutcome.class).sortBy(time, handId).all())` →
  `ResultsReport.of(outcomes, zone)` → `ResultsReportResponse::of`. It reads hands of **every** session, so it must
  stay a **projection**: the generated SQL selects only the `HandOutcome` columns (checked with `show-sql`); never load
  `HandResult` entities (with `rawHand`) for a cross-session report. Amounts are **only in bb**: it mixes sessions,
  and dollars/chips must never be summed across sessions. Computed on read, like the session stats.
- **Read side (tournament results, `pokersession`):** `TournamentResultsRestService` →
  `TournamentResultsQuery.getReport(userId, criteria)` → `TournamentPokerSessionRepository.findAll(withCriteria, startTime)`
  → `TournamentResultsReport.of(tournaments)` → `TournamentResultsResponse::of`. Reads only sessions (never hands):
  money in the buy-in currency, and `realMoney` is always a filter so dollars and play money are never summed.
  ROI = `netProfit / totalBuyIn` (%), ITM = `TournamentOutcome` ≠ `OUT_OF_THE_MONEY` (a win always counts).
- **Read side (hand replay, `hand.replay`):** `HandReplayRestService` → `HandReplayQuery.getReplay(userId, handId)` →
  `HandResultQuery.findByHandId` (404 if unknown) → `PokerStarsParser.parse(rawHand)` → `HandReplay.of(hand, actions)` →
  `HandReplayResponse::of`. Only the requested hand is read. Rebuilt on every request,
  like the stats: a parser/replay improvement applies to every stored hand without a re-import.
  Replay rules (`ReplayState`): antes are dead money (pot and stack, not the street investment); blinds/calls/bets add
  their amount; a raise costs `to − street investment`; an uncalled bet goes back to the stack and leaves the pot;
  each street resets the investment. A player with no summary line (sitting out / out of hand) keeps their seat with
  `dealtIn = false` and no position/result. Cards: hero from `Dealt to`, others from the summary `showed [..]` /
  `mucked [..]`.

### REST API

Every endpoint sees only the data of the current user; another user's session or hand is a **404**. `sessionId` is always
the session's UUID (not a UUID → 400) and comes with its readable name: `externalId` in the session responses,
`sessionExternalId` in the hand list, the replay and the `points` of the tournament results. `handId` is the PokerStars
number, unique within the user.

| Method & path | Description | Notes |
|---|---|---|
| `POST /v1/hands/import/batch` | multipart `files[]` | `204 No Content`; one transaction per file; the hero of each file is read from its `Dealt to` lines (none, or a nick other than the user's account on that site → 422) |
| `GET /v1/player-accounts` | the user's player accounts | `[{site, heroName, sessions, hands}]` ordered by site and nick, one per `(site, heroName)` of the user's sessions |
| `GET /v1/hands` | paginated hands | filters: `handId`, `sessionId`, `sessionExternalId` (exact session name), `sessionType` (`CASH_GAME`/`TOURNAMENT`; invalid → 400), `heroCards` (space-separated cards), `handRank`, `position` (`BTN`/`SB`/`BB`/`CO`/`MP`/`UTG`; invalid → 400), `site` (`POKERSTARS`; invalid → 400); default sort `time,desc`, size 20 |
| `GET /v1/sessions` | paginated sessions | optional filters `type` (`CASH_GAME`/`TOURNAMENT`; invalid → 400), `site`; each item has the common fields `{sessionId, externalId, site, heroName, type, handCount, startTime, endTime, netProfit}` plus its type's own: cash `{bigBlind}`, tournament `{buyIn, prize, finishPosition, realMoney, outcome}` (`outcome` = `TournamentOutcome` name) — `type` is the discriminator, a cash item never carries tournament fields and vice versa (`netProfit` is −buy-in, `prize` 0 and `finishPosition` 0 (unknown) for a tournament without hero finish line; `endTime` = start of the last hand); default sort `startTime,desc`, size 20 |
| `GET /v1/sessions/{sessionId}` | one session | same body as an item of `GET /v1/sessions`; unknown id → 404 (`ProblemDetail`). |
| `GET /v1/sessions/{sessionId}/hand-stats` | hand-derived stats of one session | `{points[], stats, bbPer100, bestHand, worstHand, byPosition[]}`; `stats` = `{vpipPercentage, pfrPercentage, threeBetPercentage, foldToThreeBetPercentage, flatCallPercentage, stealPercentage, foldToStealPercentage, wentToShowdownPercentage, wonAtShowdownPercentage, wonWhenSawFlopPercentage, cbetPercentage, foldToCbetPercentage, riverCallPercentage, riverCallWonPercentage}` (`HeroStats`; a percentage is `null` when the session has no opportunity for it: no 3-bet/steal/c-bet spot, no flop, no showdown, no river bet faced). `points` = one per hand ordered by time `{handId, time, netProfit, netProfitInBb, cumulativeNetProfit, cumulativeNetProfitInBb, startingStack, stackInBb}` (`stackInBb` = `startingStack / blindValue` of that hand: the tournament chart in bb; the cumulative bb result is **not** a stack in tournaments, since the blinds grow); best/worst hand by `netProfitInBb` `{handId, time, heroCards, position, handRank, netProfit, netProfitInBb}`; `resultsByPosition` in `Position` order `{position, hands, netProfit, netProfitInBb}`. Amounts in the session's unit (tournament hands: chips). Session without hands → 404. |
| `GET /v1/results` | results report across sessions (GTO Wizard "Results") | filters (all optional): `sessionType` (invalid → 400), `from`/`to` (ISO `Instant`, `from` inclusive, `to` exclusive; unparseable → 400), `position`, `site` (without it every site is summed: amounts are in bb); `zone` (IANA id, default `UTC`; invalid → 400) only groups the months. `{hands, winLossInBb, allInEvInBb, wonWithShowdownInBb, wonWithoutShowdownInBb, bbPer100, evBbPer100, stats, points[], byPosition[], byPotType[], byMonth[], byStackDepth[], vsRaise[], heatmap[]}` (`stats` = the `HeroStats` of `hand-stats`, over every matching hand; every percentage `null` without hands) (`allInEvInBb` = sum of `allInEvNetProfitInBb`, the "All-in EV" line; `evBbPer100` its bb/100). Every breakdown row and heatmap cell is `{<key>, hands, winLossInBb, allInEvInBb, bbPer100, evBbPer100}`. `byPotType` in `PotType` order (`WALK`, `LIMPED`, `SINGLE_RAISED`, `THREE_BET`, `FOUR_BET_PLUS`), only the types with hands (key `potType`). `heatmap` = **always the 169 cells** in `StartingHand.grid()` order (13×13 row-major: row = first rank A..2, pairs on the diagonal, suited above, offsuit below) (key `hand`: `"AKs"`/`"AKo"`/`"QQ"`); a hand never played has `hands` 0, `winLossInBb`/`allInEvInBb` 0, `bbPer100`/`evBbPer100` `null`; hands without hero cards are left out of it. `points` = cumulative per hand `{handNumber, handId, time, winLossInBb, allInEvInBb, wonWithShowdownInBb, wonWithoutShowdownInBb}`, sampled evenly to at most 1000 (first and last hand kept; `handNumber` is the x axis); `byPosition` in `Position` order / `byMonth` ascending (`"2026-11"`) (keys `position` / `month`). `byStackDepth` in `StackDepth` order (`UNDER_12_BB`, `FROM_12_TO_25_BB`, `FROM_25_TO_40_BB`, `OVER_40_BB`: hero's starting stack / big blind, `< 12`, `< 25`, `< 40`, the rest; key `stackDepth`), only depths with hands. `vsRaise` = the hands where the hero faced exactly one pre-flop raise, by `{stackDepth, decision}` (`FOLD`, `FLAT`, `THREE_BET` — all-in included), ordered by depth then decision, only pairs with hands. Amounts in bb only. No matching hand → 200 with `hands` 0, `bbPer100`/`evBbPer100` `null`, empty `points`/`byPosition`/`byPotType`/`byMonth` and the 169 heatmap cells at 0 |
| `GET /v1/tournament-results` | tournament results (ROI, ITM) | filters: `realMoney` (default `true`; real money and play money are never mixed; invalid → 400), `from`/`to` (ISO `Instant` on the tournament start, `from` inclusive, `to` exclusive; unparseable → 400). `{tournaments, totalBuyIn, totalPrize, netProfit, roi, itmPercentage, wins, averageNetProfit, points[], byBuyIn[]}` in the buy-in currency. `roi` (%) `null` when the total buy-in is 0 (freerolls); `itmPercentage`/`averageNetProfit` `null` without tournaments. `points` = one per tournament by start time `{tournamentNumber, sessionId, sessionExternalId, startTime, netProfit, cumulativeNetProfit}`; `byBuyIn` ascending `{buyIn, tournaments, totalPrize, netProfit, roi, itmPercentage, wins, averageNetProfit}`. Spin & Go wins have `prize` 0 (see "Tournament session result") |
| `GET /v1/hands/{handId}/replay` | visual replay of one hand | `{handId, sessionId, sessionExternalId, sessionType, time, blindValue, maxSeats, buttonSeat, seats[], streets[], results[], heroSummary}`. `heroSummary` = the stored `HandResult` fields the replay does not derive: `{potType, totalPot, startingStack, totalInvested, handRank, allInEquity (0..1; `null` = not adjusted), allInEvNetProfit, vpip, pfr, threeBet, foldedToThreeBet, stealAttempt, foldedToSteal, wentToShowdown}`. `seats` in seat order `{seat, playerName, position, startingStack, startingStackInBb, cards, hero, dealtIn}`; `streets` reached (`PRE_FLOP`..`RIVER`) `{street, newCards, board, potAtStart, actions[]}`, `actions` in order (antes and blinds included) `{playerName, position, type (ActionType name), amount (raise = "to" amount; `null` for fold/check), amountInBb, allIn, potAfter, stackAfter}` — the client jumps to any step from `potAfter`/`stackAfter`, without poker rules; `results` of the players dealt in `{playerName, position, collected, netProfit, netProfitInBb, cards}`. Amounts in the session's unit. Unknown hand → 404. `handId` is unique per site: if two sites ever share a number, the replay shows the first hand stored (`findFirstByUserIdAndHandIdOrderByIdAsc`) |
| `POST /v1/equity` | heads-up equity | JSON `{heroCards, villainCards, board}` (space-separated cards; `board` empty/absent = pre-flop, else 3/4/5 cards). Returns `{heroEquity, villainEquity, tieProbability, totalScenarios}`. Invalid/duplicated cards → 400. Pre-flop is a Monte Carlo estimate |

Dates are returned as UTC `Instant`s (ISO-8601 with `Z`); time-zone conversion is the client's job.

### Error handling

`GlobalExceptionHandler` extends `ResponseEntityExceptionHandler` and returns RFC-7807 `ProblemDetail`:

- Standard Spring MVC exceptions (missing parameter/part, type mismatch, upload too large, ...) → their proper
  4xx status (handled by the superclass).
- `IllegalArgumentException` → **400**, with the exception message as `detail` (logged at `WARN`). Throw it
  for invalid **client input** only (bad filter value, unparseable card, unknown session file name).
- `BusinessException` (`core.exception`) → **422 Unprocessable Content**, with the message as `detail` (logged at
  `WARN`). Throw it when the input is well-formed but violates a poker/business invariant (e.g. a hand whose big
  blind is missing or zero). Its message must be safe to expose.
- `ResourceNotFoundException` (`core.exception`) → **404 Not Found**, with the message as `detail` (logged at `WARN`).
  Throw it from a `*Query` when a resource looked up by id does not exist. Its message must be safe to expose.
- Any other `Exception` → **500** with a **generic** `detail` (the message is never exposed) and the stack
  trace logged at `ERROR`.

---

## 5. Technical building blocks (what each stereotype means here)

Naming conventions in this codebase differ slightly from the Spring defaults — follow them:

- **`*RestService`** = the REST controller. Annotated with `@RestController` + `@RequestMapping("/v1/...")`.
  (This project calls controllers "RestService"; do **not** rename to `*Controller`.) Controllers are thin:
  they only adapt HTTP ↔ use case and return `ResponseEntity` / `Page`.
- **`*Service`** = an application use case / business service (`@Service`). Examples: `HandImportService`
  (write), `AnalyzedSessionService` (write), `PokerSessionService` (write), `HandResultBuilder` (build
  orchestration). Transaction boundaries live here.
- **`*Query`** = a read-only use case (`@Service` + `@Transactional(readOnly = true)`). Prefer returning
  domain objects (`Page<PokerSession>`) and letting the web layer map to response records; see the
  dependency debts above for the legacy `HandResultQuery`.
- **`*Repository`** = Spring Data JPA repository interface (`extends JpaRepository<...>,
  JpaSpecificationExecutor<...>`). Repositories are **package-private** and only used by services/queries in
  the same package.
- **`*Specification`** = dynamic JPA `Specification` builders (Criteria API) for filtering
  (`HandResultSpecification.withFilters(...)`). Prefer specifications over ad-hoc query methods for optional
  filters.
- **`*Handler` (`ActionHandler`)** = a **Strategy** that consumes one or more `ActionType`s and folds them
  into the mutable `HandState`. Each implementation is a `@Component` (the interface itself is **not**
  annotated), declares its supported types via `getSupportedTypes()`, and is auto-registered into the
  `ActionHandlerRegistry` (an `EnumMap<ActionType, List<ActionHandler>>` populated from the injected
  `List<ActionHandler>`). **Several handlers may share a type** (e.g. `ACTION_RAISE` → `RaiseHandler` +
  `PreFlopActionHandler`); they all run, so a handler must **not** depend on another handler of the same type
  having run before it. **To support a new event: add an `ActionType`, add a parsing rule, and add a handler — no
  central switch to edit.**
- **`*EquityCalculation` (`EquityCalculationStrategy`)** = a **Strategy** per board length (0, 3, 4, 5),
  auto-registered into `EquityCalculator` by `getSupportedBoardLength()`. The interface is `sealed`: a new
  strategy must be added to its `permits` clause. Scenario evaluation is delegated to `ShowdownEvaluator`;
  strategies must not call back into `EquityCalculator`.
- **`ParsingRule` + `ActionMapper`** = the parser engine. A `ParsingRule` pairs a regex `Pattern` with a
  functional `ActionMapper` (`(Matcher, ParserContext, String) -> List<Action>`). Rules are declared in
  `PokerStarsParsingRuleFactory`; `PokerStarsParser` applies them line-by-line, **first match wins**. Everything
  that only makes sense for PokerStars text (the ET time zone of the header, `(button)`, `showed [..]`) is read here:
  the `Action`s carry site-independent values (`TIME` = ISO-8601 UTC), and handlers never read the raw line for it.
- **`*Converter` (`AttributeConverter`)** = JPA converters (`@Converter(autoApply = true)`) that persist rich
  value objects as strings (`Board`, `PocketCards`). This keeps the DB schema simple and the domain rich.
- **`HandState`** = a **mutable** working accumulator (`@Data`) used only during building; it is **not**
  persisted. `heroName` is `final` (set in the constructor).
  Related state is grouped in **aggregates** (`HeroChips`, `PreFlopContext`, `HeroPreFlopDecisions`, `SummarySeats`):
  public getters, **package-private mutators** (except `SummarySeats`: `ReplayState` fills its own, so positions and
  shown cards have a single implementation). `HandState` is their parent: handlers read through
  `state.getHeroChips()...` but change them only through `HandState` methods named by intent (`heroRaisesTo`,
  `recordPreFlopRaise`, `heroFacesThreeBet`, ...), which delegate. Values combining aggregates (steal flags, pot type,
  net profit, all-in EV) are computed on `HandState`. Each aggregate's rules are tested in its own `*Test`.
  `HandResult` is the **immutable** persisted aggregate (built via Lombok `@Builder`).
- **DTOs** = Java `record`s in the `web` package with a static factory `of(entity)` for mapping
  (`HandResultSummaryResponse.of(...)`, `PokerSessionResponse.of(...)`). They must be **null-safe** (use
  `Objects.toString(x, null)` / ternaries). Request filters are bound via `@ModelAttribute`.

---

## 6. Coding conventions & idioms

Follow the patterns already present. Key rules:

### General Java

- **Prefer immutability.** Use `record`s for value objects and DTOs (`Card`, `Board`, `PocketCards`,
  `HandResultFilter`, `HandResultSummaryResponse`). Records must not expose mutable state: use `List` +
  `List.copyOf` in the compact constructor, **never arrays** as record components (arrays break
  `equals`/`hashCode` and leak mutability). Keep persisted aggregates effectively immutable (built via
  `@Builder`, only getters exposed).
- **Static factory methods** are the standard construction idiom: `fromHandHistory`, `fromString`,
  `fromSymbol`, `fromDb`, `fromScore`, `fromFileName`, `of(...)`. Name factories by their source/intent.
- **No nulls leaking as control flow** — use `Optional` where a value may be absent
  (`SummarySeats.positionOf` returns `Optional<Position>`). Guard against `null` when mapping entities to
  DTOs.
- **Fail fast on bad input** with `IllegalArgumentException` (see `Rank.fromSymbol`, `HandEvaluator.eval`).
  Remember it becomes an HTTP 400.
- Use `static` imports the way the codebase does (e.g. `import static ...ActionType.*`,
  `import static org.springframework.util.StringUtils.hasText`).
- **Money is always `BigDecimal`.** Never use `double`/`float` for chips. Create amounts through
  `ChipsUtils.of(...)` (scale 2, `HALF_UP`). Entity money columns use `@Column(precision = 12, scale = 2)`.
  (Equity/probabilities are not money and use `double`.)
- Enums are stored as strings in the DB (`@Enumerated(EnumType.STRING)`). Renaming a constant is a data
  migration (see Infrastructure).
- Hot paths (`evaluator`, `equity`) may use arrays and primitive loops for performance; keep that confined
  to those packages.

### Lombok

- Use Lombok consistently: `@Getter`, `@Builder`, `@AllArgsConstructor(staticName = "of")`, `@Data`
  (only for mutable helpers like `HandState`), `@NoArgsConstructor(access = PRIVATE)` for utility/JPA classes,
  `@EqualsAndHashCode` (value-like classes only — not on Spring beans such as handlers), `@Slf4j` for logging.
- Utility classes have a **private no-args constructor** (`@NoArgsConstructor(access = PRIVATE)`) and only
  `static` methods (`PokerSessionUtils`, `HandEvaluator`, `Deck`,
  `PokerStarsParsingRuleFactory`).

### Spring

- Inject dependencies via **constructor injection** using Lombok `@AllArgsConstructor` on `final` fields.
  Do **not** use `@Autowired` on fields.
- Keep **visibility tight**: classes that are internal to a package (repositories, builders, specifications,
  converters, read controllers (`HandResultRestService`, `PokerSessionRestService`), `ParsingRule`, `ParserContext`, `GlobalExceptionHandler`, evaluator/equity
  internals) are **package-private**, and so are their helper methods. Only expose classes that genuinely
  need to be public.
- Transactions: **always** `org.springframework.transaction.annotation.Transactional` (never
  `jakarta.transaction.Transactional`). Writes use `@Transactional(rollbackFor = Exception.class)`, queries
  `@Transactional(readOnly = true)`.
- REST endpoints are versioned under `/v1/...`.

### Formatting

- The project uses **Spring's Java format** (tabs for indentation, specific import ordering). Do not fight it.
  Run `./mvnw spring-javaformat:apply` before committing.

---

## 7. Testing conventions

Tests live under `src/test/java` mirroring the main package structure. **Match these conventions exactly.**

### Libraries (use these, and only these)

- **JUnit 5** (`org.junit.jupiter`) — `@Test`, `@BeforeEach`, `@ParameterizedTest` + `@ValueSource`.
- **AssertJ** for **all** assertions: `assertThat(...)`, `assertThatCode(...).doesNotThrowAnyException()`,
  `assertThatThrownBy(...)`, `within(...)` for floating-point equity, etc.
  - ❌ **Never** use JUnit's `Assertions.assert*`, Hamcrest, or plain `assert`. Assertions must come from
    **AssertJ** only. (E.g. do not `assertEquals(...)`; use `assertThat(x).isEqualTo(...)`.)
- **Mockito** for mocking: `@Mock`, `@MockitoBean` (Spring context mocks), `when/verify/inOrder/argThat`.
  - Note: `@MockitoBean` (not the removed `@MockBean`) is used in Spring MVC slice tests.
- **Instancio** for test data generation: `Instancio.of(Type.class).create()`, `.set(field(...), value)`.
- **Spring MVC Test** for controllers: `@WebMvcTest(SomeRestService.class)` + `MockMvc` (+ `jsonPath` to check
  the body).

### Base class & helpers

- Extend **`TestBase`** for tests that need Mockito field initialisation. It:
  - runs `MockitoAnnotations.openMocks(this)` in `@BeforeEach`,
  - calls an abstract `init()` you implement to set up the subject under test,
  - provides `valid(Class<T>)` = `Instancio.of(type).create()` for quick valid instances.
- **New test classes always extend `TestBase`** and set up the subject in `init()`, even pure unit tests that
  construct it with `new` and need no mocks (see `HeroChipsTest`). Do not add a `@BeforeEach setUp()`; some older
  tests (e.g. `InvestmentHandlerTest`) still do.
- Monte Carlo tests construct `PreFlopEquityCalculation` with fewer iterations (e.g. `10000`) and assert with
  `within(...)`; exact strategies (flop/turn/river) assert exact `EquityResult`s.

### Test data: TemplateLoaders

- Reusable fixtures live in **`*TemplateLoader`** classes with **static factory methods** returning
  domain-meaningful, named instances, e.g.:
  - `ActionTemplateLoader.validGuiCall()`, `validGuiPostBigBlind()`, `validGuiSeatResultAtBtn()`, ...
  - `HandStateTemplateLoader.validGuiPreFlop()`, ...
  - `CardTemplateLoader` (card constants),
  - `HandTemplateLoader.heroAtBtn()`, `heroAtSB()`, `validWonWithShowdown()`, `validWithSidePot()`, ...
    (these return **full raw PokerStars hand-history strings** as text blocks, used to test the parser and
    builder end-to-end).
- Prefer adding a new named factory to the appropriate `*TemplateLoader` over inlining large fixtures in a
  test.

### Naming & style

- Test method names use **`snake_case` starting with `should_`**:
  `should_save_all_hand_results_from_file`, `should_sort_cards_by_rank_descending`,
  `should_handle_with_vpip`.
- **One test per real scenario, as simple as possible — no filler.** A scenario is a distinct path through the code
  under test (a branch, a rule, an error), not a different input to the same path. Do not write a second test that
  only feeds different values (explicit values, nulls, an "unfinished" case) into the same plain mapping: a mapper
  like `CashSessionResponse.of` is one test — `valid(Entity.class)` + `isEqualTo(new Response(entity.getX(), ...))`.
  Business rules belong to the test of the class that owns them (e.g. the tournament result without finish line is
  `TournamentSessionCollectorTest`, not the response test). Do cover every branch, including the `default`/error one.
- Follow the **Arrange / Act / Assert** structure seen in existing tests. Use `InOrder` to assert interaction
  ordering when relevant (`HandImportServiceTest`).
- Controller tests use `@WebMvcTest` with `MockMvc.perform(...)` and `@MockitoBean` collaborators, asserting
  `status()` (including 400/500 error paths through `GlobalExceptionHandler`) and verifying the delegated call.

### Security and integration tests

- The `@WebMvcTest` slices of the controllers keep `@AutoConfigureMockMvc(addFilters = false)`: they test the mapping,
  not the security. The security rules (401/403, CSRF, open routes, login/logout) are tested once, with the filters on,
  in `core.configuration.SecurityConfigurationTest`, against a probe controller (`ProbeRestService`) and
  `spring-security-test` (`.with(user(...))`, `.with(csrf())`, `formLogin(...)`).
- Ownership is tested end to end against a real Postgres: extend **`IntegrationTestBase`** (`@SpringBootTest`, the
  tables are truncated before each test; `registerAndLogin`, `importFile`, `read`), not `TestBase`. Users go through the
  real register/login/CSRF, and data through the real import of a `GuiRodri2013/` sample. Keep these tests few: each one
  costs a real import.

### Real hand-history samples

- End-to-end/regression samples live in `src/test/resources/GuiRodri2013/` (real exported PokerStars hand
  histories: 3-max, 4-max and 6-max cash games and tournaments, including sitting-out players). Use them when
  adding parser coverage.

---

## 8. How to add a new feature (recipes)

### Add support for a new hand-history event / new statistic

1. Add a new value to **`ActionType`** (and `ActionStreet` if a new street/phase is needed).
2. Add a **parsing rule** in `PokerStarsParsingRuleFactory` (a regex `Pattern` + an `ActionMapper` lambda
   producing one or more `Action`s). Remember: rules are evaluated top-to-bottom, **first match wins** — order
   matters (put more specific patterns before more general ones).
3. If the event affects hero stats, add fields to the matching **aggregate** of `HandState` (or a new one), with a
   package-private mutator and an intent-named `HandState` method delegating to it, and, if it must be
   persisted, to **`HandResult`** (+ builder wiring in `HandResultBuilder`). New boolean columns on an
   existing table: use `Boolean` or a column default (see Infrastructure).
4. Create a new **`ActionHandler` `@Component`** returning the new `ActionType`(s) from `getSupportedTypes()`
   and mutating `HandState` in `handle(...)`. It auto-registers — no registry edits needed. Filter by
   `heroName` when the stat is hero-specific.
5. Add unit tests: a `*HandlerTest`, parser coverage in `PokerStarsParserTest`, and (if applicable)
   `HandResultBuilderTest` using a `HandTemplateLoader` fixture.

### Add a new query filter

1. Add the field to the **`HandResultFilter`** record.
2. Add the predicate in **`HandResultSpecification.withFilters(...)`** (guard optional values with `hasText` /
   `!= null`). Typed fields (enums) are bound by Spring; an invalid value becomes a 400.
3. Cover it in `HandResultQueryTest` / the specification test.

### Add a new endpoint

1. Add the method to the appropriate **`*RestService`** under `/v1/...`, delegating to a `*Service`/`*Query`.
2. Use `record` DTOs with null-safe `of(...)` factories for requests/responses, mapped **in the web layer**.
3. Add a `@WebMvcTest` slice test (happy path + at least one error path).

### Add a session-level aggregate

1. Collect it on import in the `SessionCollector` of the session type(s) it applies to, from the built
   `HandResult`s (like `CashSessionCollector`) or from the parsed `Action`s (like `TournamentSessionCollector`),
   and hand it to the session factory in `toSession(...)`; or compute it on read in `PokerSessionQuery`.
2. Add the column to `PokerSession` if it applies to every type, or to the subclass if it is type-specific; add
   the field to the response record of its type (`CashSessionResponse` / `TournamentSessionResponse`), or to both
   when it is common. A new `SessionType` also needs its own record in the `permits` of `PokerSessionResponse`.
3. Remember that cash sessions are in dollars, tournament sessions in the buy-in currency, and tournament hands
   in chips.
4. A new `SessionType` needs a `PokerSession` subclass (`@DiscriminatorValue`) and a `SessionCollector`; the
   `switch` in `SessionCollector.of` will not compile until it is handled.

---

## 9. Do & Don't (quick checklist for agents)

**Do**
- Keep `core.poker` framework-free and pure; keep `evaluator` and `equity` free of `hand`/`action`/`parser`.
- Use `record`s (with `List`, not arrays) + static factories + constructor injection + Lombok as the
  surrounding code does.
- Use `BigDecimal` via `ChipsUtils` for money; store enums as `STRING`.
- Keep classes package-private unless they must be public.
- Normalize inputs once at the use-case boundary.
- Use **AssertJ** for every assertion and **Instancio**/`*TemplateLoader` for fixtures.
- Name tests `should_...`; controllers `*RestService`; run `spring-javaformat:apply`.

**Don't**
- ❌ Introduce assertion libraries other than AssertJ (no JUnit `assertEquals`, no Hamcrest, no bare `assert`).
- ❌ Add a dependency that isn't already in `pom.xml` without a clear reason.
- ❌ Put a central `switch`/`if` over `ActionType` — extend via a new `ActionHandler` + parsing rule instead.
- ❌ Query hands or sessions without the `userId`, or take it from a request parameter.
- ❌ Let controllers touch repositories/parser/handlers directly — go through a `*Service`/`*Query`.
- ❌ Make application services/queries depend on `*.web` DTOs (new code); map in the controller.
- ❌ Use `double`/`float` for chip amounts, or aggregate cash and tournament amounts together.
- ❌ Leak framework/JPA concerns into `core.poker`.
- ❌ Use `jakarta.transaction.Transactional`; use Spring's.
- ❌ Expose exception messages of unexpected errors in HTTP responses.
- ❌ Break Spring Java formatting (build fails in the `validate` phase).
