//The record of one finished round for the human player (kept in the round history)
public class RoundResult {
   private int roundNumber;
   private String result;   //"WIN", "LOSE", "PUSH", "BUST" or "BLACKJACK"
   private int coinChange;  //how many coins were won (positive) or lost (negative)

   public RoundResult(int roundNumber, String result, int coinChange) {
      this.roundNumber = roundNumber;
      this.result = result;
      this.coinChange = coinChange;
   }

   public int getRoundNumber() {
      return roundNumber;
   }

   public String getResult() {
      return result;
   }

   public int getCoinChange() {
      return coinChange;
   }

   public boolean isWin() {
      return coinChange > 0;
   }

   public boolean isLoss() {
      return coinChange < 0;
   }

   @Override
   public String toString() {
      return "Round " + roundNumber + ": " + result + " (" + coinChange + ")";
   }
}
