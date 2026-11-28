//A player at the table. The human player is a Player, and the bots extend this class.
public class Player extends Participant {
   private int chips;
   private int bet;
   private int seat;          //which betting circle the player sits at (0 = far left, 4 = far right)
   private boolean finished;  //true when the player stands, busts or reaches 21
   private String result;     //"WIN", "LOSE", "PUSH", "BUST" or "BLACKJACK" after the round

   public Player(String name, int startingChips, int seat) {
      super(name);
      this.chips = startingChips;
      this.bet = 0;
      this.seat = seat;
      this.finished = false;
      this.result = "";
   }

   public int getChips() {
      return chips;
   }

   public int getBet() {
      return bet;
   }

   public int getSeat() {
      return seat;
   }

   public boolean isFinished() {
      return finished;
   }

   public void setFinished(boolean finished) {
      this.finished = finished;
   }

   public String getResult() {
      return result;
   }

   public void setResult(String result) {
      this.result = result;
   }

   //The human player is not a bot. Bot overrides this and returns true.
   public boolean isBot() {
      return false;
   }

   //Take the bet out of the player's chips. Throws an exception if the bet is not allowed.
   public void placeBet(int amount) throws InvalidBetException {
      if (amount < BlackjackGame.MIN_BET) {
         throw new InvalidBetException("The smallest bet is " + BlackjackGame.MIN_BET + ". Click the chips to bet.");
      }
      if (amount > chips) {
         throw new InvalidBetException("You only have " + chips + " coins.");
      }
      chips = chips - amount;
      bet = amount;
   }

   //Double down: pay the same bet again
   public void doubleBet() throws InvalidBetException {
      if (bet > chips) {
         throw new InvalidBetException("You need " + bet + " more coins to double down.");
      }
      chips = chips - bet;
      bet = bet * 2;
   }

   //Add the winnings at the end of a round (this already includes the bet given back)
   public void collect(int amount) {
      chips = chips + amount;
   }

   public void resetChips(int amount) {
      chips = amount;
      bet = 0;
   }

   //Get ready for a new round
   @Override
   public void clearHand() {
      super.clearHand();
      finished = false;
      result = "";
   }

   //The player can keep hitting until they stand or reach 21
   @Override
   public boolean canHit() {
      return !finished && getHand().getTotal() < 21;
   }
}
