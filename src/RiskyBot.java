//A bot that loves to gamble. It keeps taking cards and bets big.
public class RiskyBot extends Bot {

   public RiskyBot(String name, int startingChips, int seat) {
      super(name, startingChips, seat);
   }

   @Override
   public String getStyle() {
      return "RISKY";
   }

   //Hits until it has 18 or more
   @Override
   public boolean wantsToHit(int dealerCard) {
      return getHand().getTotal() < 18;
   }

   @Override
   public int chooseBet() {
      int amount = 100;
      if (amount > getChips()) {
         amount = getChips();
      }
      return amount;
   }
}
