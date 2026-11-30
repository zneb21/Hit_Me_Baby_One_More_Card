import java.util.ArrayList;

//Tests the game rules in the console, without opening the window
public class TestCases {
   //A deck that deals the cards we choose, in order. It extends Deck and overrides
   //drawCard() and cardsLeft(), so the game uses it like a normal deck (polymorphism).
   static class StackedDeck extends Deck {
      private ArrayList<Card> order = new ArrayList<Card>();
      private int pretendLeft;

      StackedDeck(String[] ranks, int pretendLeft) {
         for (int i = 0; i < ranks.length; i++) {
            order.add(new Card(ranks[i], "Spades"));
         }
         this.pretendLeft = pretendLeft;
      }

      @Override
      public Card drawCard() {
         if (order.size() > 0) {
            return order.remove(0);
         }
         return super.drawCard();
      }

      @Override
      public int cardsLeft() {
         return pretendLeft;
      }
   }

   static int passed = 0;
   static int failed = 0;

   public static void main(String[] args) {
      System.out.println("===== BLACKJACK TEST CASES =====");

      //1. Ace + King is blackjack
      Hand hand1 = new Hand();
      hand1.addCard(new Card("A", "Spades"));
      hand1.addCard(new Card("K", "Hearts"));
      check("Ace + King is blackjack", "true", "" + hand1.isBlackjack());

      //2. Ace + Ace + 9 is 21 (one Ace counts as 1)
      Hand hand2 = new Hand();
      hand2.addCard(new Card("A", "Spades"));
      hand2.addCard(new Card("A", "Clubs"));
      hand2.addCard(new Card("9", "Hearts"));
      check("Ace + Ace + 9 totals 21", "21", "" + hand2.getTotal());

      //3. King + Queen + 5 is a bust
      Hand hand3 = new Hand();
      hand3.addCard(new Card("K", "Spades"));
      hand3.addCard(new Card("Q", "Clubs"));
      hand3.addCard(new Card("5", "Hearts"));
      check("King + Queen + 5 is a bust", "true", "" + hand3.isBust());

      //4. Dealer hits on 16
      Dealer dealer1 = new Dealer();
      dealer1.takeCard(new Card("10", "Spades"));
      dealer1.takeCard(new Card("6", "Hearts"));
      check("Dealer hits on 16", "true", "" + dealer1.canHit());

      //5. Dealer stands on 17
      Dealer dealer2 = new Dealer();
      dealer2.takeCard(new Card("10", "Spades"));
      dealer2.takeCard(new Card("7", "Hearts"));
      check("Dealer stands on 17", "false", "" + dealer2.canHit());

      //6. Dealer hides the face-down card in its score
      Dealer dealer3 = new Dealer();
      dealer3.takeCard(new Card("10", "Spades"));
      Card hidden = new Card("9", "Hearts");
      hidden.setFaceUp(false);
      dealer3.takeCard(hidden);
      check("Dealer score hides the hidden card", "10 + ?", dealer3.getScoreText());

      //7. A bet of 0 is not allowed
      Player player1 = new Player("Test", 100, 2);
      check("Bet of 0 is rejected", "InvalidBetException", tryBet(player1, 0));

      //8. A bet bigger than the chips is not allowed
      check("Bet over the chips is rejected", "InvalidBetException", tryBet(player1, 500));

      //9. A normal bet is accepted and taken from the chips
      check("Bet of 60 is accepted", "OK", tryBet(player1, 60));
      check("Chips after betting 60 from 100", "40", "" + player1.getChips());

      //10. Double down without enough chips is not allowed
      String result = "OK";
      try {
         player1.doubleBet();
      } catch (InvalidBetException e) {
         result = "InvalidBetException";
      }
      check("Double down without enough chips", "InvalidBetException", result);

      //11. Everyone gets 2 cards when a round starts (you + 2 bots + dealer = 8 cards)
      BlackjackGame game = new BlackjackGame("Test", 2);
      try {
         game.startRound(50);
      } catch (InvalidBetException e) {
         System.out.println("Unexpected error: " + e.getMessage());
      }
      for (int i = 0; i < 8; i++) {
         game.step();   //each step deals one card
      }
      check("Player gets 2 cards on the deal", "2", "" + game.getHuman().getHand().size());
      int leftBot = game.getPlayers().get(0).getHand().size();
      int rightBot = game.getPlayers().get(2).getHand().size();
      check("Each bot gets 2 cards on the deal", "2 2", leftBot + " " + rightBot);
      check("Dealer gets 2 cards on the deal", "2", "" + game.getDealer().getHand().size());

      //12. A new deck has 52 cards
      Deck deck = new Deck();
      check("New deck has 52 cards", "52", "" + deck.cardsLeft());

      //13. Choosing 4 bots fills all 5 seats, and you sit in the middle
      BlackjackGame fullTable = new BlackjackGame("Test", 4);
      check("4 bots + you = 5 players", "5", "" + fullTable.getPlayers().size());
      check("You sit in the middle seat", "2", "" + fullTable.getHuman().getSeat());

      //14. Each kind of bot decides differently on the same hand (polymorphism)
      Bot normal = new Bot("A", 100, 0);
      Bot careful = new CarefulBot("B", 100, 1);
      Bot risky = new RiskyBot("C", 100, 3);
      Bot[] bots = {normal, careful, risky};
      for (int i = 0; i < bots.length; i++) {
         bots[i].takeCard(new Card("10", "Spades"));
         bots[i].takeCard(new Card("5", "Hearts"));   //everyone has 15
      }
      check("Normal bot hits 15 vs dealer 10", "true", "" + normal.wantsToHit(10));
      check("Careful bot stands on 15", "false", "" + careful.wantsToHit(10));
      check("Risky bot hits 15", "true", "" + risky.wantsToHit(10));
      check("Normal bot stands 15 vs dealer 5", "false", "" + normal.wantsToHit(5));

      //15. A full round is saved in the history
      BlackjackGame oneRound = new BlackjackGame("Test", 0);
      try {
         oneRound.startRound(50);
      } catch (InvalidBetException e) {
         System.out.println("Unexpected error: " + e.getMessage());
      }
      for (int i = 0; i < 4; i++) {
         oneRound.step();   //deal 4 cards
      }
      oneRound.stand();
      for (int i = 0; i < 20; i++) {
         oneRound.step();   //the dealer plays
      }
      check("One round is saved in the history", "1", "" + oneRound.getHistory().size());

      //16. A dealer blackjack ends the round right away, and you lose your bet
      //Deal order with no bots: you, dealer (face up), you, dealer (face down)
      BlackjackGame dealerBlackjack = dealGame(new String[]{"10", "A", "8", "K"}, 52);
      check("Dealer blackjack ends the round", "true", "" + (dealerBlackjack.getPhase() == BlackjackGame.ROUND_OVER));
      check("You lose 50 to a dealer blackjack", "450", "" + dealerBlackjack.getHuman().getChips());

      //17. The round counter goes up and the deck is shuffled when it runs low
      BlackjackGame tenUp = dealGame(new String[]{"10", "10", "8", "7"}, 52);
      check("First round is round 1", "1", "" + tenUp.getRoundNumber());
      check("A full deck is not shuffled again", "false", "" + tenUp.wasShuffledThisRound());
      BlackjackGame lowDeck = dealGame(new String[]{"10", "10", "8", "7"}, 10);
      check("A low deck is shuffled", "true", "" + lowDeck.wasShuffledThisRound());

      System.out.println("================================");
      System.out.println("Passed: " + passed + "   Failed: " + failed);
   }

   //A game with no bots and a bet of 50, where the first 4 cards are dealt
   static BlackjackGame dealGame(String[] firstCards, int pretendCardsLeft) {
      BlackjackGame game = new BlackjackGame("Test", 0, new StackedDeck(firstCards, pretendCardsLeft));
      try {
         game.startRound(50);
      } catch (InvalidBetException e) {
         System.out.println("Unexpected error: " + e.getMessage());
      }
      for (int i = 0; i < 4; i++) {
         game.step();
      }
      return game;
   }

   //Returns "OK" if the bet worked, or the name of the exception if it did not
   static String tryBet(Player player, int amount) {
      try {
         player.placeBet(amount);
         return "OK";
      } catch (InvalidBetException e) {
         return "InvalidBetException";
      }
   }

   static void check(String name, String expected, String actual) {
      if (expected.equals(actual)) {
         System.out.println("[PASS] " + name);
         passed++;
      } else {
         System.out.println("[FAIL] " + name + "  (expected " + expected + ", got " + actual + ")");
         failed++;
      }
   }
}
