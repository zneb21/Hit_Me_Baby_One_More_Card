# Writing Guide for the Project Documentation

This is **not** the documentation. It is a checklist of what each section needs,
where the facts are, and questions to answer **in your own words**.
Do not copy sentences from the README or the old .docx files: write each answer
the way you would explain it to a classmate, then put the facts (numbers, class
names, test results) next to it.

Keep the facts exact. The panel will compare the document with the code and the demo.

---

## 1. Project Overview (guideline: problem, target users, objectives, scope)

Facts: README "Project Overview".

Answer in your own words:
- Why did your team pick Blackjack and not one of the system topics (library, POS, ...)?
- Who would actually play this? Who in your class or family did you test it on?
- What did your team want to get out of it? (3 or 4 objectives)
- What did you decide **not** to do, and why? (Split, sound, saving)

## 2. Requirements (functional, non-functional, use cases)

Facts: README "Requirements" (FR1 to FR10, the non-functional table, UC1 to UC5).

- A table is fine here; tables are facts, not essay text.
- Rewrite each row in short words that you would use yourselves.
- Check every row against the game. Example: is it really "fewer than 30 cards left"?
  Open `BlackjackGame.java` and confirm the number.

## 3. OOP Design (class diagram, key classes, relationships, four pillars)

Facts: `docs/UML_Game_Logic.png`, `docs/UML_Screens.png`, `docs/UML_Drawing.png`,
README "OOP Design" and "How the project meets the requirements".

For each pillar, pick **one** example you can explain without notes:

| Pillar | Example in the code | File to open |
|---|---|---|
| Encapsulation | `chips` is private; only `placeBet()` takes coins | `Player.java` |
| Inheritance | `Participant` -> `Player`, `Dealer`; `Bot` -> `CarefulBot`, `RiskyBot` | `Participant.java`, `Bot.java` |
| Polymorphism | each bot overrides `wantsToHit()`; the game calls it without knowing the type | `Bot.java`, `CarefulBot.java`, `RiskyBot.java` |
| Abstraction | `Participant` and `Screen` are abstract | `Participant.java`, `Screen.java` |
| Exception | `InvalidBetException` for bets under 10 or over your coins | `Player.java`, `TableScreen.java` |
| Collections | `ArrayList<Card>` in `Deck`/`Hand`, `ArrayList<Player>`, `ArrayList<RoundResult>` | `Deck.java`, `BlackjackGame.java` |

Questions to answer in your own words:
- Why is `Participant` abstract instead of a normal class?
- Why does the dealer **not** extend `Player`?
- What would break if `chips` were public?

## 4. Implementation (language/tools, modules, screenshots, important code)

Facts: README "Project Structure", "Important Code Explained", `docs/screenshots/`.

- Tools: Java, Swing, VS Code, jpackage, Git/GitHub. Write which JDK you used.
- Screenshots: the 6 in `docs/screenshots/`. Write your own caption for each.
- Important code: choose 3 or 4 short pieces (5 to 15 lines each), for example
  `Hand.getTotal()` (Aces as 1 or 11), `Player.placeBet()`, `CarefulBot.wantsToHit()`,
  `BlackjackGame.step()`. Under each, explain it line by line **in the words of the
  member who will present it**.

## 5. Testing (input, expected, actual, pass/fail)

Facts: run the tests yourselves and copy the output.

```
javac -d out src\*.java
java -cp out TestCases
```

Result on 2026-12-04: Passed 27, Failed 0.
- Put the real output in the table (the "actual" column must come from your run).
- Add 2 or 3 manual tests you did by playing (e.g. bet 5 coins -> message shown).

## 6. Reflection (individual, each member writes their own)

Nobody can write this for you, and it is the part most graded on honesty.
Each member answers:
- What did **you** build, fix or test? Name the classes.
- What was hard for you? (A real bug, a concept that did not click at first.)
- What did you learn about OOP that you did not know before the project?
- What would you improve if you had two more weeks?

## 7. References

Facts: README "References" (Oracle Java docs, Swing tutorial, jpackage, Bicycle Cards rules,
Player Sans Mono font). Use the citation style your instructor asks for.
Add the AI tool as a reference too if your instructor asks for that.

## 8. AI Disclosure (required by the checklist)

The policy says AI is for learning and debugging only and every member must explain
every line. Write what actually happened, as a list. Things the AI did in this project
that the disclosure should cover (check with your team and add or remove):
- Splitting the code into classes and simplifying it (TableScreen, Screen helpers).
- The pixel art and the art tool `tools/ArtMaker.java`.
- The 1920s hotel background, the table with depth and the ambience animation.
- The test class `TestCases` and `StackedDeck`.
- The build script `build-exe.ps1`.
- The README, the UML images and the first drafts of the Word documents.
Then say what the team did: which rules and classes you wrote or changed, how you
reviewed the code, and how each member prepared to explain it.

## 9. Appendix

- Source code (or the GitHub link), the 3 UML images, the user manual
  (README "How to Play").

---

## Before you submit

- [ ] Every class name, number and rule in the document matches the code.
- [ ] The UML images are the ones in `docs/` (they match the final code).
- [ ] Test table "actual" column comes from your own run.
- [ ] Each reflection is written by that member.
- [ ] AI disclosure is filled in and honest.
- [ ] Instructor name, date, GitHub link filled in.
- [ ] Each member can explain the code shown in their part.
