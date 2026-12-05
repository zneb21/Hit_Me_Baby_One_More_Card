# Hit Me Baby, One More Card!

### Designing a Pixel-Art Blackjack Game with Object-Oriented Programming in Java

A pixel-art casino **Blackjack** game written in **Java** with **Swing**. You play against the dealer, alone or with up to 4 computer players (bots) at the table, following real casino rules.

| | |
|---|---|
| **Subject** | CIT 240 - Object Oriented Programming (OOP) |
| **Section** | BSCS 2A |
| **Project** | Final Project |
| **Topic** | Card or Board Game: players, rules, turns |
| **Language** | Java (Swing for the GUI) |

![Title screen](docs/screenshots/1_title.png)

## Table of Contents
1. [Team Members](#team-members)
2. [Project Overview](#project-overview)
3. [Requirements](#requirements)
4. [Features](#features)
5. [Screenshots](#screenshots)
6. [System Requirements](#system-requirements)
7. [How to Run](#how-to-run)
8. [How to Play (User Manual)](#how-to-play-user-manual)
9. [Project Structure](#project-structure)
10. [OOP Design](#oop-design)
11. [Important Code Explained](#important-code-explained)
12. [Testing](#testing)
13. [References](#references)
14. [Credits and AI Disclosure](#credits-and-ai-disclosure)
15. [Limitations and Future Improvements](#limitations-and-future-improvements)

## Team Members

| Name |
|---|
| Zneb Delariman |
| Nico Campania |
| French Mar Ballescas |

## Project Overview

**Problem:** Blackjack has clear rules about players, turns and winning. That makes it a good fit for object-oriented design: every part of the game (cards, deck, hands, players, bots, dealer, screens) becomes its own class.

**Target users:** Anyone who wants to play or learn Blackjack on their computer, and students learning how OOP is used in a real program.

**Objectives:**
- Build a complete, playable Blackjack game with a graphical user interface.
- Apply the four pillars of OOP: encapsulation, inheritance, polymorphism and abstraction.
- Enforce the betting rules with a custom exception.
- Keep the game rules separate from the drawing code so the rules can be tested on their own.

**Scope:**
- One human player against the dealer, with 0 to 4 bots at the table, using one shuffled 52-card deck.
- Betting with chips, Hit, Stand, Double Down, Blackjack payouts, and a history of your rounds.
- All data is kept in memory while the program runs. Nothing is saved to files or a database.

## Requirements

### Functional requirements

| ID | The system must... |
|---|---|
| FR1 | Let the player choose 0 to 4 bots before the game starts. |
| FR2 | Let the player build a bet with chip buttons (10, 50, 100, 500, 1K). A bet under 10 or over the player's coins is refused with a message (`InvalidBetException`). |
| FR3 | Deal 2 cards to every player and the dealer, with the dealer's second card face down. |
| FR4 | Let the player Hit, Stand or Double Down (double only on the first 2 cards and only if the player can pay). |
| FR5 | Let each bot play by itself, following its personality (careful, normal or risky). |
| FR6 | Make the dealer draw until 17 or more, after showing the hidden card. |
| FR7 | Compare every hand with the dealer's and pay: win 1 to 1, blackjack 3 to 2, push returns the bet, bust or lose loses the bet. |
| FR8 | Keep a history of the player's rounds and show stats on the Game Over screen when the player cannot afford the smallest bet. |
| FR9 | Show the rules on a How to Play screen. |
| FR10 | Shuffle a new deck when fewer than 30 cards are left, and show the round number and cards left. |

### Non-functional requirements

| Type | Requirement |
|---|---|
| Portability | Runs on any computer with Java 8 or newer; the Windows .exe runs without Java installed. |
| Performance | Updates and draws 60 times a second, so cards and chips move smoothly. |
| Usability | Only the buttons you can use right now are shown; every button also has a keyboard key; rule errors show a clear message on the table. |
| Display | The 480 x 270 pixel-art picture is scaled up by a whole number, so pixels stay sharp at any window size. |
| Maintainability | The game rules (`BlackjackGame` and the classes it uses) have no drawing code, so they can be tested in the console. Code is written in a simple, commented style. |
| Data | All data is kept in memory (no files, no database), as required. |

### Use cases

| Use case | Actor | Main steps |
|---|---|---|
| UC1 Start a game | Player | Choose the number of bots on the title screen, click PLAY. |
| UC2 Place a bet | Player | Click chips to build the bet, click DEAL. If the bet breaks a rule, read the message and fix the bet. |
| UC3 Play a hand | Player | Read your total and the dealer's card, then HIT, STAND or DOUBLE until your turn ends. |
| UC4 See the result | Player | Watch the stamps and chips, then click NEXT ROUND (or RESULTS when out of coins). |
| UC5 Learn the rules | Player | Open HOW TO PLAY from the menu and turn the pages with the arrows. |

## Features

- Hand-drawn pixel-art 1920s grand hotel casino: black lacquer walls with gold columns, a gold sunburst, arched windows over a night city, brass elevator doors, a crystal chandelier and palms in lacquer urns. The wooden table stands on the marble floor with brass studs, a card shoe and a chip rack.
- Animated: cards slide out of the shoe, the dealer's hidden card flips over, chips slide to the dealer or back to the winner, result stamps drop onto each seat, sparkles on a win. The chandelier candles flicker, its crystals sparkle, the elevator dial needles move between floors, and dust floats in the table light.
- Choose **0 to 4 bots** on the title screen. Each bot has a personality: **careful**, **normal** or **risky**.
- Chip buttons (10, 50, 100, 500, 1K) to build a bet, with Clear and Deal.
- **Hit**, **Stand** and **Double Down**. Only the buttons you can use right now are shown.
- The bottom bar shows the **round number** and how many **cards are left in the deck**; a note appears when a new deck is shuffled.
- Correct Ace handling (counts as 1 or 11 automatically). Blackjack pays 3 to 2, a push returns the bet.
- A warning on the table when a bet breaks the rules (from the custom exception).
- Title screen with a **BLACKJACK marquee sign** whose light bulbs chase around its brass frame.
- **How to Play** screen: 5 picture pages (real cards, buttons, keys and result stamps) with clickable arrows to turn the pages.
- **Game Over** screen with your stats and last rounds.
- Keyboard shortcuts: H hit, S stand, D double, SPACE deal / next round, ESC menu.

## Screenshots

| Betting | Your turn |
|---|---|
| ![Betting](docs/screenshots/2_betting.png) | ![Your turn](docs/screenshots/3_your_turn.png) |

| Round result | How to Play |
|---|---|
| ![Round result](docs/screenshots/4_round_over.png) | ![How to play](docs/screenshots/5_how_to_play.png) |

| Game over |
|---|
| ![Game over](docs/screenshots/6_game_over.png) |

## System Requirements

| Requirement | Details |
|---|---|
| Java | JDK 8 or newer (developed and tested with JDK 26) |
| Libraries | None. Swing is included with Java. |
| Editor (any one) | jGRASP, VS Code with the Extension Pack for Java, or the command line |
| Operating system | Any system that runs Java (developed on Windows 11) |

## How to Run

### Easiest: the .exe (no Java needed)
Unzip `dist/Hit Me Baby, One More Card! - Windows.zip` and open `Hit Me Baby, One More Card!\Hit Me Baby, One More Card!.exe`. Keep the `app` and `runtime` folders next to the .exe, because it needs them.

### The .jar (needs Java 8 or newer installed)
Double-click `dist/Hit Me Baby, One More Card!.jar`, or run `java -jar "dist/Hit Me Baby, One More Card!.jar"`. If double-clicking does nothing, run the command instead: it prints the error that the double-click hides.

### From the source code
All Java files are in `src`. They use no packages. The pictures and fonts are in `assets`, which must stay next to `src`.

**jGRASP:** open `src/Main.java`, click **Compile All**, then **Run**.

**VS Code:** open the `OOP_Finals` folder, open `src/Main.java`, and click **Run** above `main`.

**Command line:**
```
cd OOP_Finals/src
javac *.java
java Main
```

### Running the test cases
Run `TestCases.java` the same way (or `java TestCases` after compiling). Each test prints `[PASS]` or `[FAIL]`.

### Rebuilding the .exe after changing the code
The .exe does not update by itself. After editing anything in `src/` or `assets/`, open PowerShell in the `OOP_Finals` folder and run:
```
.\build-exe.ps1
```
It compiles `src/` for Java 8 and newer, makes `dist/Hit Me Baby, One More Card!.jar` (with the assets inside), then uses the JDK's `jpackage` tool to make `dist/Hit Me Baby, One More Card!/Hit Me Baby, One More Card!.exe` and `dist/Hit Me Baby, One More Card! - Windows.zip`. You need JDK 14 or newer. The script uses the JDK in `JAVA_HOME` if it is set, otherwise the one on your PATH. If the exe step fails with "has been modified", point `JAVA_HOME` at a normally installed JDK first, for example `$env:JAVA_HOME = 'C:\Program Files\Java\jdk-26.0.2.1'`. If Windows blocks the script, run `powershell -ExecutionPolicy Bypass -File .\build-exe.ps1`.

### Remaking the art
The pictures in `assets/` were drawn with `tools/ArtMaker.java`, which paints every sprite pixel by pixel with a fixed color palette. It is not part of the game. To remake the pictures:
```
javac -d build/tools tools/ArtMaker.java
java -cp build/tools ArtMaker
```

## How to Play (User Manual)

### Title screen
Use **<** and **>** in the bottom bar to choose how many bots sit with you (0 to 4). The table shows who will sit where. Click **PLAY**.

| Bot | Seat | Personality |
|---|---|---|
| RUBY | left of you | CAREFUL: only hits on 12 or less, bets 10 |
| OTTO | right of you | RISKY: hits until 18, bets 100 |
| MAE | far left | NORMAL: stands on 12+ when the dealer shows 2 to 6 |
| JUNO | far right | RISKY |

### Goal
Get a hand closer to **21** than the dealer, without going over 21. You start with **500 coins**.

### Card values
| Card | Value |
|---|---|
| 2 to 10 | Its number |
| J, Q, K | 10 |
| Ace | 11, or 1 if 11 would make you go over 21 |

### A round
1. **Bet:** click the chips (10, 50, 100, 500, 1K) to build your bet. **CLEAR** starts over. The smallest bet is 10. Click **DEAL**.
2. **Deal:** everyone gets 2 cards. The dealer's second card is face down, so you see only part of the dealer's total, for example `9 + ?`.
3. **Your turn** (the arrow points at you):

| Button | Key | What it does |
|---|---|---|
| **HIT** | H | Take another card. |
| **STAND** | S | Keep your cards and end your turn. |
| **DOUBLE** | D | Double your bet, take exactly 1 more card, then stand. Only with your first 2 cards. |

4. **Bots and dealer:** each bot plays, then the dealer flips the hidden card and must draw until 17 or more.
5. **Results:** a stamp drops on every seat. Lost chips slide to the dealer; winnings slide to the winners.

| Result | What you get |
|---|---|
| **WIN** (higher total, or the dealer busts) | Your bet back plus the same amount |
| **BLACKJACK** (21 with your first 2 cards) | Your bet back plus 1.5 times your bet |
| **PUSH** (same total as the dealer) | Your bet back |
| **LOSE / BUST** | Nothing, the dealer keeps your bet |

Click **NEXT ROUND** (or press SPACE). Your last bet is kept. The bottom bar shows the round number and the cards left in the deck; when fewer than 30 are left, a new deck is shuffled before the next deal. When you have less than 10 coins, the button says **RESULTS** and shows the Game Over screen.

## Project Structure

```
OOP_Finals/
|-- README.md
|-- build-exe.ps1          Rebuilds the .jar and .exe
|-- assets/                Pictures (.png) and the pixel font (.ttf)
|-- tools/ArtMaker.java    Art tool that drew the pictures (not part of the game)
|-- dist/                  The game as a .jar, and the .exe in a zip
|-- docs/                  UML diagrams and screenshots
+-- src/                   The game (31 classes)
```

**Game rules** (no drawing code)

| File | Purpose |
|---|---|
| `Card.java` | One playing card (rank, suit, face up or down) |
| `Deck.java` | 52 cards, shuffle and draw |
| `Hand.java` | Cards held by a participant, and the total (Aces count as 1 or 11) |
| `Participant.java` | **Abstract** parent of Player and Dealer |
| `Player.java` | A player at the table: coins, bet, seat, result |
| `Bot.java` | A computer player (normal style). Parent of the two below |
| `CarefulBot.java` | Bot that stops early and bets small |
| `RiskyBot.java` | Bot that draws to 18 and bets big |
| `Dealer.java` | The house: hits on 16 or less, stands on 17 |
| `InvalidBetException.java` | **Custom exception** for the betting rules |
| `RoundResult.java` | The record of one finished round (for the history) |
| `BlackjackGame.java` | The rules and the order of turns, one step at a time |

**Screens**

| File | Purpose |
|---|---|
| `Main.java` | Loads the art and opens the window |
| `GamePanel.java` | The game area: 60 fps timer, scaling the pixels up, mouse and keys |
| `Screen.java` | **Abstract** parent of every screen, with drawing helpers the screens share (tags, stamps, dotted lines, the room) |
| `TitleScreen.java` | Logo, menu, bot chooser |
| `HowToScreen.java` | The rules, page by page |
| `TableScreen.java` | The table where the game is played |
| `GameOverScreen.java` | Stats and last rounds |

**Drawing helpers**

| File | Purpose |
|---|---|
| `Art.java` | Loads the pictures and fonts from `assets/` |
| `PixelFont.java` | Draws crisp pixel text with a shadow |
| `Palette.java` | Every color the game uses |
| `Button.java` / `ChipButton.java` / `MenuButton.java` / `ArrowButton.java` | Wooden buttons, chip buttons, the bigger brass-framed main menu buttons, and the page arrows on How to Play (the last three extend Button) |
| `CardSprite.java` | A card picture that slides and flips |
| `ChipStack.java` | A pile of chips that slides |
| `Spark.java` | One sparkle of a win effect |
| `Ambience.java` | Chandelier candles and crystal sparkles, elevator dial needles, table light and floating dust |
| `TestCases.java` | Console test cases for the rules (with `StackedDeck`, a test deck that deals chosen cards) |

## OOP Design

### UML class diagrams
The diagrams were generated from the compiled classes, so they match the final source code.

**Game logic classes**

![UML Game Logic](docs/UML_Game_Logic.png)

**Screen classes**

![UML Screens](docs/UML_Screens.png)

**Drawing helper classes**

![UML Drawing](docs/UML_Drawing.png)

### How the project meets the requirements

| Requirement | Where |
|---|---|
| At least 3 meaningful classes | 31 classes (see the tables above) |
| Encapsulation | Fields are `private` with getters and setters. `Player.placeBet()` is the only way to take coins for a bet. `Hand.getCards()` returns a copy so the hand cannot be changed from outside. |
| Inheritance | `Player` and `Dealer` extend `Participant`. `Bot` extends `Player`; `CarefulBot` and `RiskyBot` extend `Bot`. The four screens extend `Screen`. `ChipButton`, `MenuButton` and `ArrowButton` extend `Button`. `InvalidBetException` extends `Exception`. `GamePanel` extends `JPanel`. |
| Polymorphism (overriding) | `canHit()` differs in `Player` and `Dealer`. `wantsToHit()`, `chooseBet()` and `getStyle()` differ in `Bot`, `CarefulBot` and `RiskyBot`; `BlackjackGame` calls them on a `Bot` variable and the right version runs. `Dealer.getScoreText()` hides the face-down card. `Player.clearHand()` calls `super.clearHand()`. Each screen overrides `update()`, `draw()`, `click()` and `keyPressed()`; `GamePanel` only knows it has "a Screen". `ChipButton.draw()`, `MenuButton.draw()` and `ArrowButton.draw()` override `Button.draw()`. In the tests, `StackedDeck` overrides `Deck.drawCard()`, and `BlackjackGame` uses it like any deck. |
| Abstraction | `abstract class Participant` with `abstract boolean canHit()`. `abstract class Screen` with `abstract void update()` and `abstract void draw()`. |
| Interface implementation | `GamePanel implements ActionListener, MouseListener, MouseMotionListener, KeyListener`. |
| Custom exception | `InvalidBetException` is thrown by `Player.placeBet()` and `doubleBet()` when a bet is under 10, more than your coins, or a double cannot be afforded. `TableScreen` catches it and shows the message on the table. |
| Collections | `ArrayList<Card>` in `Deck` and `Hand`; `ArrayList<Player>` and `ArrayList<RoundResult>` in `BlackjackGame`; `ArrayList<CardSprite>`, `ArrayList<ChipStack>` and `ArrayList<Spark>` in `TableScreen`, plus a `ChipStack[]` array indexed by seat number. |
| No duplicated code | Drawing used by several screens (`drawTag()`, `drawStamp()`, `drawDottedLine()`, `drawRoom()`) is written once in `Screen` and inherited. |
| Data storage | In memory only. Nothing is saved to files or a database. |
| User interface | Swing GUI with pixel art and animation (bonus). |

## Important Code Explained

**1. Abstraction and overriding: who may take a card.** `Participant` only says that every participant *can* decide; each subclass decides differently.
```java
//Participant.java
public abstract boolean canHit();

//Player.java: until they stand or reach 21
@Override
public boolean canHit() {
   return !finished && getHand().getTotal() < 21;
}

//Dealer.java: the house rule
@Override
public boolean canHit() {
   return getHand().getTotal() < STAND_VALUE;   //STAND_VALUE = 17
}
```

**2. Polymorphism: one call, three behaviours.** `BlackjackGame` holds every bot in a `Bot` variable. Java runs the `wantsToHit()` of the real object, so Ruby (CarefulBot), Otto (RiskyBot) and Mae (Bot) each play their own way.
```java
Bot bot = (Bot) current;
if (bot.wantsToHit(dealerCard)) {
   bot.takeCard(deck.drawCard());
}
```

**3. Custom exception for a business rule.** `Player` refuses a bet that breaks the rules; the screen catches it and shows the message.
```java
//Player.java
if (amount < BlackjackGame.MIN_BET) {
   throw new InvalidBetException("The smallest bet is " + BlackjackGame.MIN_BET + ". Click the chips to bet.");
}

//TableScreen.java
try {
   game.startRound(currentBet);
} catch (InvalidBetException e) {
   showMessage(e.getMessage(), Palette.RED);
}
```
The same exception is used for double down when the player cannot pay.

**4. The round, one step at a time.** The screen calls `step()` every few frames. Each call does only one thing, so every card can be animated before the next one is dealt.
```java
public void step() {
   if (phase == DEALING) {
      dealNextCard();
   } else if (phase == PLAYER_TURNS) {
      botStep();
   } else if (phase == DEALER_TURN) {
      dealerStep();
   }
}
```

**5. Paying a player.** `payPlayer()` compares one hand with the dealer's in a fixed order: bust first, then blackjacks, then the totals.
```java
if (p.getHand().isBust()) {
   result = "BUST";
} else if (blackjack && dealerBlackjack) {
   result = "PUSH";
   payout = bet;
} else if (blackjack) {
   result = "BLACKJACK";
   payout = bet + bet * 3 / 2;   //blackjack pays 3 to 2
}
...
```

**6. Screens and inheritance.** `GamePanel` only knows it has "a `Screen`". Every frame it calls `screen.update()` and `screen.draw()`, and the title, table, How to Play or Game Over version runs. Shared drawing (`drawTag()`, `drawStamp()`, `drawDottedLine()`) is written once in `Screen` and inherited.

## Testing

Run `TestCases.java` to check the game rules (`java TestCases` after compiling). Current result: **27 passed, 0 failed**.

| # | Test | Input | Expected | Actual | Result |
|---|---|---|---|---|---|
| 1 | Ace + King is blackjack | A of Spades, K of Hearts | true | true | PASS |
| 2 | Ace + Ace + 9 totals 21 | A, A, 9 | 21 | 21 | PASS |
| 3 | King + Queen + 5 is a bust | K, Q, 5 | true | true | PASS |
| 4 | Dealer hits on 16 | Dealer: 10, 6 | true | true | PASS |
| 5 | Dealer stands on 17 | Dealer: 10, 7 | false | false | PASS |
| 6 | Dealer score hides the hidden card | Dealer: 10, 9 face down | 10 + ? | 10 + ? | PASS |
| 7 | Bet of 0 is rejected | 100 coins, bet 0 | InvalidBetException | InvalidBetException | PASS |
| 8 | Bet over the coins is rejected | 100 coins, bet 500 | InvalidBetException | InvalidBetException | PASS |
| 9 | Bet of 60 is accepted | 100 coins, bet 60 | OK | OK | PASS |
| 10 | Coins after betting 60 from 100 | 100 coins, bet 60 | 40 | 40 | PASS |
| 11 | Double down without enough coins | 40 coins left, bet 60, double | InvalidBetException | InvalidBetException | PASS |
| 12 | Player gets 2 cards on the deal | 2 bots, bet 50, 8 deal steps | 2 | 2 | PASS |
| 13 | Each bot gets 2 cards on the deal | same game | 2 2 | 2 2 | PASS |
| 14 | Dealer gets 2 cards on the deal | same game | 2 | 2 | PASS |
| 15 | New deck has 52 cards | new Deck() | 52 | 52 | PASS |
| 16 | 4 bots + you = 5 players | new game with 4 bots | 5 | 5 | PASS |
| 17 | You sit in the middle seat | same game | 2 | 2 | PASS |
| 18 | Normal bot hits 15 vs dealer 10 | Bot with 10, 5; dealer shows 10 | true | true | PASS |
| 19 | Careful bot stands on 15 | CarefulBot with 10, 5 | false | false | PASS |
| 20 | Risky bot hits 15 | RiskyBot with 10, 5 | true | true | PASS |
| 21 | Normal bot stands 15 vs dealer 5 | Bot with 10, 5; dealer shows 5 | false | false | PASS |
| 22 | One round is saved in the history | 0 bots, bet 50, stand, dealer plays | 1 | 1 | PASS |
| 23 | Dealer blackjack ends the round | You 10, 8; dealer A up, K down | true | true | PASS |
| 24 | You lose 50 to a dealer blackjack | 500 coins, bet 50, same game | 450 | 450 | PASS |
| 25 | First round is round 1 | one round started | 1 | 1 | PASS |
| 26 | A full deck is not shuffled again | deck with 52 cards | false | false | PASS |
| 27 | A low deck is shuffled | deck with 10 cards left | true | true | PASS |

Tests 23 to 27 use `StackedDeck`, a small test class that extends `Deck`, so the dealer gets exactly the cards the test needs (for example a blackjack). "Actual" is what the program printed on the last run.

## References

- Oracle. *Java Platform, Standard Edition API Documentation* (Swing, `Graphics2D`, `ArrayList`, `Timer`). https://docs.oracle.com/en/java/javase/
- Oracle. *The Java Tutorials: Creating a GUI With Swing.* https://docs.oracle.com/javase/tutorial/uiswing/
- Oracle. *The jpackage Command* (making the .exe). https://docs.oracle.com/en/java/javase/21/docs/specs/man/jpackage.html
- Bicycle Cards. *How to Play Blackjack* (rules and payouts). https://bicyclecards.com/how-to-play/blackjack/
- Pixel Buddha. *Player Sans Mono* font, SIL Open Font License. https://pixelbuddha.net/

## Credits and AI Disclosure

- **Font:** Player Sans Mono, from Pixel Buddha (pixelbuddha.net), under the SIL Open Font License. The license text is in `assets/fonts/`.
- **Chip design:** based on the chip design from the team's earlier version of the game.
- **AI disclosure:** AI tools (Claude) were used to help restructure the code into separate classes, design the pixel art and write the art tool. Every team member reviewed the code and can explain the classes they present. *(Edit this to match exactly how your team used AI.)*

## Limitations and Future Improvements

**Current limitations**
- Split is not included.
- Coins reset when the program is closed (in-memory only, as required).
- No sound.

**Possible improvements**
- Add Split.
- Add sound effects.
- Let the player type their name and pick bot names.

---

Academic project for CIT 240 - Object Oriented Programming, BSCS 2A.
