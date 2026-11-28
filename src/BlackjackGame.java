//The rules of the game and the order of turns. There is no window code in here.
public class BlackjackGame {
   public static final int STARTING_CHIPS = 1000;
   public static final int MIN_BET = 5;
   private static final int RESHUFFLE_LIMIT = 15;

   private Deck deck;
   private Player player;
   private Dealer dealer;
   private boolean roundActive;   //true from Deal until the round is over
   private String message;        //the text shown in the middle of the table

   public BlackjackGame(String playerName) {
      deck = new Deck();
      player = new Player(playerName, STARTING_CHIPS);
      dealer = new Dealer();
      roundActive = false;
      message = "Place your bet, then press Deal.";
   }

   public Player getPlayer() {
      return player;
   }

   public Dealer getDealer() {
      return dealer;
   }

   public boolean isRoundActive() {
      return roundActive;
   }

   public String getMessage() {
      return message;
   }

   //The game is over when the player cannot afford the smallest chip
   public boolean isGameOver() {
      return !roundActive && player.getChips() < MIN_BET;
   }

   public void startRound(int betAmount) throws InvalidBetException {
      player.placeBet(betAmount);   //stops here if the bet is not allowed

      if (deck.cardsLeft() < RESHUFFLE_LIMIT) {
         deck.reset();
      }
      player.clearHand();
      dealer.clearHand();

      //Two cards each. The dealer's second card is dealt face down.
      player.takeCard(deck.drawCard());
      dealer.takeCard(deck.drawCard());
      player.takeCard(deck.drawCard());
      Card hiddenCard = deck.drawCard();
      hiddenCard.setFaceUp(false);
      dealer.takeCard(hiddenCard);

      roundActive = true;
      message = "Your turn. Hit or stand?";

      //If anyone has blackjack the round ends right away
      if (player.getHand().isBlackjack() || dealer.getHand().isBlackjack()) {
         finishRound();
      }
   }

   public void hit() {
      if (!roundActive) {
         return;
      }
      player.takeCard(deck.drawCard());

      if (player.getHand().isBust()) {
         finishRound();
      } else if (!player.canHit()) {
         stand();   //the player has 21, so there is nothing left to do
      }
   }

   public void stand() {
      if (!roundActive) {
         return;
      }
      playDealerTurn();
      finishRound();
   }

   //Double down is only allowed on the first two cards, and only if the player has enough chips
   public boolean canDoubleDown() {
      return roundActive && player.getHand().size() == 2 && player.getChips() >= player.getBet();
   }

   public void doubleDown() throws InvalidBetException {
      if (!roundActive) {
         return;
      }
      player.doubleBet();
      player.takeCard(deck.drawCard());   //exactly one more card

      if (player.getHand().isBust()) {
         finishRound();
      } else {
         stand();
      }
   }

   private void playDealerTurn() {
      dealer.getHand().showAllCards();
      while (dealer.canHit()) {
         dealer.takeCard(deck.drawCard());
      }
   }

   //Compare the hands and pay the player
   private void finishRound() {
      dealer.getHand().showAllCards();

      int bet = player.getBet();
      int playerTotal = player.getHand().getTotal();
      int dealerTotal = dealer.getHand().getTotal();
      boolean playerBlackjack = player.getHand().isBlackjack();
      boolean dealerBlackjack = dealer.getHand().isBlackjack();

      if (player.getHand().isBust()) {
         message = "Bust. You lose " + bet + ".";
      } else if (playerBlackjack && dealerBlackjack) {
         player.collect(bet);
         message = "Both have blackjack. Push.";
      } else if (playerBlackjack) {
         int winnings = bet * 3 / 2;   //blackjack pays 3 to 2
         player.collect(bet + winnings);
         message = "Blackjack! You win " + winnings + ".";
      } else if (dealerBlackjack) {
         message = "Dealer has blackjack. You lose " + bet + ".";
      } else if (dealerTotal > 21) {
         player.collect(bet * 2);
         message = "Dealer busts. You win " + bet + ".";
      } else if (playerTotal > dealerTotal) {
         player.collect(bet * 2);
         message = "You win " + bet + ".";
      } else if (playerTotal < dealerTotal) {
         message = "Dealer wins. You lose " + bet + ".";
      } else {
         player.collect(bet);
         message = "Push. Your bet is returned.";
      }

      roundActive = false;
      if (isGameOver()) {
         message = message + " You are out of chips.";
      }
   }

   //Start over with full chips
   public void resetGame() {
      deck.reset();
      player.resetChips(STARTING_CHIPS);
      player.clearHand();
      dealer.clearHand();
      roundActive = false;
      message = "Place your bet, then press Deal.";
   }
}
