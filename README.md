# Blackjack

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
3. [Features](#features)
4. [Screenshots](#screenshots)
5. [Requirements](#requirements)
6. [How to Run](#how-to-run)
7. [How to Play (User Manual)](#how-to-play-user-manual)
8. [Project Structure](#project-structure)
9. [OOP Design](#oop-design)
10. [Testing](#testing)
11. [Credits and AI Disclosure](#credits-and-ai-disclosure)
12. [Limitations and Future Improvements](#limitations-and-future-improvements)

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

## Features

- Hand-drawn pixel-art casino: carpet, wooden table with brass studs, card shoe, chip rack, side table with a candle.
- Animated: cards slide out of the shoe, the dealer's hidden card flips over, chips slide to the dealer or back to the winner, result stamps drop onto each seat, sparkles on a win, flickering lamp light and floating dust.
- Choose **0 to 4 bots** on the title screen. Each bot has a personality: **careful**, **normal** or **risky**.
- Chip buttons (10, 50, 100, 500, 1K) to build a bet, with Clear and Deal.
- **Hit**, **Stand** and **Double Down**. Only the buttons you can use right now are shown.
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

## Requirements

| Requirement | Details |
|---|---|
| Java | JDK 8 or newer (developed and tested with JDK 26) |
| Libraries | None. Swing is included with Java. |
| Editor (any one) | jGRASP, VS Code with the Extension Pack for Java, or the command line |
| Operating system | Any system that runs Java (developed on Windows 11) |

## How to Run

### Easiest: the .exe (no Java needed)
Unzip `dist/Blackjack-Windows.zip` and open `Blackjack\Blackjack.exe`. Keep the `app` and `runtime` folders next to the .exe, because it needs them.

### The .jar (needs Java 8 or newer installed)
Double-click `dist/Blackjack.jar`, or run `java -jar dist/Blackjack.jar`. If double-clicking does nothing, run the command instead: it prints the error that the double-click hides.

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
It compiles `src/` for Java 8 and newer, makes `dist/Blackjack.jar` (with the assets inside), then uses the JDK's `jpackage` tool to make `dist/Blackjack/Blackjack.exe` and `dist/Blackjack-Windows.zip`. You need JDK 14 or newer on your PATH. If Windows blocks the script, run `powershell -ExecutionPolicy Bypass -File .\build-exe.ps1`.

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

Click **NEXT ROUND** (or press SPACE). Your last bet is kept. When you have less than 10 coins, the button says **RESULTS** and shows the Game Over screen.

## Project Structure

```
OOP_Finals/
|-- README.md
|-- build-exe.ps1          Rebuilds the .jar and .exe
|-- assets/                Pictures (.png) and the pixel font (.ttf)
|-- tools/ArtMaker.java    Art tool that drew the pictures (not part of the game)
|-- dist/                  Blackjack.jar and Blackjack-Windows.zip (the .exe)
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
| `Screen.java` | **Abstract** parent of every screen |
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
| `Ambience.java` | Lamp light, candle flame and floating dust |
| `TestCases.java` | Console test cases for the rules |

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
| Polymorphism (overriding) | `canHit()` differs in `Player` and `Dealer`. `wantsToHit()`, `chooseBet()` and `getStyle()` differ in `Bot`, `CarefulBot` and `RiskyBot`; `BlackjackGame` calls them on a `Bot` variable and the right version runs. `Dealer.getScoreText()` hides the face-down card. `Player.clearHand()` calls `super.clearHand()`. Each screen overrides `update()`, `draw()`, `click()` and `keyPressed()`; `GamePanel` only knows it has "a Screen". `ChipButton.draw()`, `MenuButton.draw()` and `ArrowButton.draw()` override `Button.draw()`. |
| Abstraction | `abstract class Participant` with `abstract boolean canHit()`. `abstract class Screen` with `abstract void update()` and `abstract void draw()`. |
| Interface implementation | `GamePanel implements ActionListener, MouseListener, MouseMotionListener, KeyListener`. |
| Custom exception | `InvalidBetException` is thrown by `Player.placeBet()` and `doubleBet()` when a bet is under 10, more than your coins, or a double cannot be afforded. `TableScreen` catches it and shows the message on the table. |
| Collections | `ArrayList<Card>` in `Deck` and `Hand`; `ArrayList<Player>` and `ArrayList<RoundResult>` in `BlackjackGame`; `HashMap<Card, CardSprite>` and `HashMap<Player, ChipStack>` in `TableScreen`. |
| Data storage | In memory only. Nothing is saved to files or a database. |
| User interface | Swing GUI with pixel art and animation (bonus). |

## Testing

Run `TestCases.java` to check the game rules. Current result: **22 passed, 0 failed**.

| # | Test | Expected |
|---|---|---|
| 1 | Ace + King is blackjack | true |
| 2 | Ace + Ace + 9 totals 21 | 21 |
| 3 | King + Queen + 5 is a bust | true |
| 4 | Dealer hits on 16 | true |
| 5 | Dealer stands on 17 | false |
| 6 | Dealer score hides the hidden card | `10 + ?` |
| 7 | Bet of 0 is rejected | InvalidBetException |
| 8 | Bet over the coins is rejected | InvalidBetException |
| 9 | Bet of 60 is accepted | OK |
| 10 | Coins after betting 60 from 100 | 40 |
| 11 | Double down without enough coins | InvalidBetException |
| 12 | Player gets 2 cards on the deal | 2 |
| 13 | Each bot gets 2 cards on the deal | 2 2 |
| 14 | Dealer gets 2 cards on the deal | 2 |
| 15 | New deck has 52 cards | 52 |
| 16 | 4 bots + you = 5 players | 5 |
| 17 | You sit in the middle seat | 2 |
| 18 | Normal bot hits 15 vs dealer 10 | true |
| 19 | Careful bot stands on 15 | false |
| 20 | Risky bot hits 15 | true |
| 21 | Normal bot stands 15 vs dealer 5 | false |
| 22 | One round is saved in the history | 1 |

## Credits and AI Disclosure

- **Font:** Player Sans Mono, from Pixel Buddha (pixelbuddha.net), under the SIL Open Font License. The license text is in `assets/fonts/`.
- **Chip design:** based on the chip design from the team's earlier version of the game.
- **AI disclosure:** AI tools (Claude) were used to help restructure the code into separate classes, design the pixel art and write the art tool. Every team member reviewed the code and can explain the classes they present. *(Edit this to match exactly how your team used AI.)*

## Limitations and Future Improvements

**Current limitations**
- Split and Insurance are not included.
- Coins reset when the program is closed (in-memory only, as required).
- No sound.

**Possible improvements**
- Add Split and Insurance.
- Add sound effects.
- Let the player type their name and pick bot names.

---

Academic project for CIT 240 - Object Oriented Programming, BSCS 2A.
