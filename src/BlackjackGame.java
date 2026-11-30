import java.util.ArrayList;

//The rules of the game and the order of turns. There is no drawing code in here.
//The screen calls step() over and over, and each call does ONE thing (deal one card,
//let one bot act, let the dealer act...). That way every card can be animated.
public class BlackjackGame {
   public static final int STARTING_CHIPS = 500;
   public static final int MIN_BET = 10;
   private static final int RESHUFFLE_LIMIT = 30;

   //The parts of a round, in order
   public static final int BETTING = 0;
   public static final int DEALING = 1;
   public static final int PLAYER_TURNS = 2;
   public static final int DEALER_TURN = 3;
   public static final int ROUND_OVER = 4;

   private Deck deck;
   private Dealer dealer;
   private Player human;
   private ArrayList<Player> players = new ArrayList<Player>();             //left to right around the table
   private ArrayList<RoundResult> history = new ArrayList<RoundResult>();   //the human's finished rounds
   private int phase;
   private int turn;           //index in players of whose turn it is
   private int cardsDealt;     //how many cards have been dealt at the start of this round
   private int roundNumber;
   private int bestChips;
   private boolean shuffledThisRound;   //true when a new deck was shuffled at the start of this round

   public BlackjackGame(String playerName, int botCount) {
      deck = new Deck();
      dealer = new Dealer();

      //The human always sits in the middle seat (2). Bots fill the seats around them.
      Player[] seats = new Player[5];
      seats[2] = new Player(playerName, STARTING_CHIPS, 2);
      human = seats[2];
      if (botCount >= 1) {
         seats[1] = new CarefulBot("RUBY", STARTING_CHIPS, 1);
      }
      if (botCount >= 2) {
         seats[3] = new RiskyBot("OTTO", STARTING_CHIPS, 3);
      }
      if (botCount >= 3) {
         seats[0] = new Bot("MAE", STARTING_CHIPS, 0);
      }
      if (botCount >= 4) {
         seats[4] = new RiskyBot("JUNO", STARTING_CHIPS, 4);
      }
      for (int i = 0; i < seats.length; i++) {
         if (seats[i] != null) {
            players.add(seats[i]);
         }
      }

      phase = BETTING;
      roundNumber = 0;
      bestChips = STARTING_CHIPS;
   }

   //The same game, but with a deck you give it (the tests use this to choose the cards)
   public BlackjackGame(String playerName, int botCount, Deck deck) {
      this(playerName, botCount);
      this.deck = deck;
   }

   // ---------------- getters ----------------
   public Dealer getDealer() {
      return dealer;
   }

   public Player getHuman() {
      return human;
   }

   public ArrayList<Player> getPlayers() {
      return players;
   }

   public ArrayList<RoundResult> getHistory() {
      return history;
   }

   public int getPhase() {
      return phase;
   }

   public int getRoundNumber() {
      return roundNumber;
   }

   public int getBestChips() {
      return bestChips;
   }

   public int getCardsLeft() {
      return deck.cardsLeft();
   }

   public boolean wasShuffledThisRound() {
      return shuffledThisRound;
   }

   //The player whose turn it is, or null when no player is playing
   public Player getCurrentPlayer() {
      if (phase == PLAYER_TURNS && turn < players.size()) {
         return players.get(turn);
      }
      return null;
   }

   public boolean isHumanTurn() {
      return getCurrentPlayer() == human;
   }

   //The human cannot afford the smallest bet any more
   public boolean isGameOver() {
      return phase == ROUND_OVER && human.getChips() < MIN_BET;
   }

   // ---------------- starting a round ----------------
   public void startRound(int bet) throws InvalidBetException {
      human.placeBet(bet);   //stops here if the bet is not allowed

      for (int i = 0; i < players.size(); i++) {
         Player p = players.get(i);
         if (p.isBot()) {
            Bot bot = (Bot) p;
            if (bot.getChips() < MIN_BET) {
               bot.resetChips(STARTING_CHIPS);   //a broke bot buys more chips
            }
            bot.placeBet(bot.chooseBet());
         }
      }

      shuffledThisRound = false;
      if (deck.cardsLeft() < RESHUFFLE_LIMIT) {
         deck.reset();
         shuffledThisRound = true;
      }
      for (int i = 0; i < players.size(); i++) {
         players.get(i).clearHand();
      }
      dealer.clearHand();

      roundNumber++;
      cardsDealt = 0;
      phase = DEALING;
   }

   // ---------------- one step of the round ----------------
   public void step() {
      if (phase == DEALING) {
         dealNextCard();
      } else if (phase == PLAYER_TURNS) {
         botStep();
      } else if (phase == DEALER_TURN) {
         dealerStep();
      }
   }

   //Deals one card: every player, then the dealer, two times around the table
   private void dealNextCard() {
      int seatsInRound = players.size() + 1;
      int index = cardsDealt % seatsInRound;
      Card card = deck.drawCard();

      if (index < players.size()) {
         players.get(index).takeCard(card);
      } else {
         if (cardsDealt >= seatsInRound) {
            card.setFaceUp(false);   //the dealer's second card is dealt face down
         }
         dealer.takeCard(card);
      }
      cardsDealt++;

      if (cardsDealt == seatsInRound * 2) {
         afterDeal();
      }
   }

   //All cards are out. The dealer peeks at the hidden card: with blackjack the round ends right away.
   private void afterDeal() {
      if (dealer.getHand().isBlackjack()) {
         finishRound();
         return;
      }
      //A player with blackjack does not need to play
      for (int i = 0; i < players.size(); i++) {
         if (players.get(i).getHand().isBlackjack()) {
            players.get(i).setFinished(true);
         }
      }
      phase = PLAYER_TURNS;
      turn = 0;
      skipFinishedPlayers();
   }

   //A bot takes one action: hit or stand
   private void botStep() {
      Player current = getCurrentPlayer();
      if (current == null || !current.isBot()) {
         return;   //it is the human's turn, so wait for a button click
      }
      Bot bot = (Bot) current;
      int dealerCard = dealer.getHand().getCards().get(0).getValue();
      if (bot.wantsToHit(dealerCard)) {
         bot.takeCard(deck.drawCard());
         if (!bot.canHit()) {
            bot.setFinished(true);   //bust or 21
         }
      } else {
         bot.setFinished(true);
      }
      skipFinishedPlayers();
   }

   //The dealer takes one action: show the hidden card, or take one card, or finish
   private void dealerStep() {
      if (dealer.getHand().hasHiddenCard()) {
         dealer.getHand().showAllCards();
      } else if (dealer.canHit() && someoneStillIn()) {
         dealer.takeCard(deck.drawCard());
      } else {
         finishRound();
      }
   }

   //Is there at least one player who did not bust? If everyone busted, the dealer does not draw.
   private boolean someoneStillIn() {
      for (int i = 0; i < players.size(); i++) {
         if (!players.get(i).getHand().isBust()) {
            return true;
         }
      }
      return false;
   }

   //Moves the turn past players who are already finished
   private void skipFinishedPlayers() {
      while (turn < players.size() && players.get(turn).isFinished()) {
         turn++;
      }
      if (turn >= players.size()) {
         phase = DEALER_TURN;
      }
   }

   // ---------------- the human's buttons ----------------
   public void hit() {
      if (!isHumanTurn()) {
         return;
      }
      human.takeCard(deck.drawCard());
      if (!human.canHit()) {
         human.setFinished(true);   //bust or 21
      }
      skipFinishedPlayers();
   }

   public void stand() {
      if (!isHumanTurn()) {
         return;
      }
      human.setFinished(true);
      skipFinishedPlayers();
   }

   //Double down is only allowed on the first two cards
   public boolean canDoubleDown() {
      return isHumanTurn() && human.getHand().size() == 2 && human.getChips() >= human.getBet();
   }

   public void doubleDown() throws InvalidBetException {
      if (!isHumanTurn()) {
         return;
      }
      human.doubleBet();
      human.takeCard(deck.drawCard());   //exactly one more card, then the turn is over
      human.setFinished(true);
      skipFinishedPlayers();
   }

   // ---------------- end of the round ----------------
   private void finishRound() {
      dealer.getHand().showAllCards();
      for (int i = 0; i < players.size(); i++) {
         payPlayer(players.get(i));
      }
      phase = ROUND_OVER;
      if (human.getChips() > bestChips) {
         bestChips = human.getChips();
      }
   }

   //Compares one player's hand with the dealer's and pays them
   private void payPlayer(Player p) {
      int bet = p.getBet();
      int total = p.getHand().getTotal();
      int dealerTotal = dealer.getHand().getTotal();
      boolean blackjack = p.getHand().isBlackjack();
      boolean dealerBlackjack = dealer.getHand().isBlackjack();
      String result;
      int payout = 0;

      if (p.getHand().isBust()) {
         result = "BUST";
      } else if (blackjack && dealerBlackjack) {
         result = "PUSH";
         payout = bet;
      } else if (blackjack) {
         result = "BLACKJACK";
         payout = bet + bet * 3 / 2;   //blackjack pays 3 to 2
      } else if (dealerBlackjack) {
         result = "LOSE";
      } else if (dealerTotal > 21 || total > dealerTotal) {
         result = "WIN";
         payout = bet * 2;
      } else if (total == dealerTotal) {
         result = "PUSH";
         payout = bet;
      } else {
         result = "LOSE";
      }

      p.collect(payout);
      p.setResult(result);
      if (p == human) {
         history.add(new RoundResult(roundNumber, result, payout - bet));
      }
   }

   //Back to betting for the next round (the cards stay on the table until the next deal)
   public void nextRound() {
      if (phase == ROUND_OVER && !isGameOver()) {
         phase = BETTING;
      }
   }

   // ---------------- stats for the game over screen ----------------
   public int countResults(String result) {
      int count = 0;
      for (int i = 0; i < history.size(); i++) {
         if (history.get(i).getResult().equals(result)) {
            count++;
         }
      }
      return count;
   }

   public int getWins() {
      return countResults("WIN") + countResults("BLACKJACK");
   }

   public int getLosses() {
      return countResults("LOSE") + countResults("BUST");
   }

   public int getPushes() {
      return countResults("PUSH");
   }
}
