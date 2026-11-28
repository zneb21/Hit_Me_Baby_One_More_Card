//Parent class of Player and Dealer. It is abstract because
//nobody plays as a plain "Participant", only as a Player or a Dealer.
public abstract class Participant {
   private String name;
   private Hand hand;

   public Participant(String name) {
      this.name = name;
      this.hand = new Hand();
   }

   public String getName() {
      return name;
   }

   public Hand getHand() {
      return hand;
   }

   public void takeCard(Card card) {
      hand.addCard(card);
   }

   public void clearHand() {
      hand.clear();
   }

   //Each subclass has its own rule for when it may take another card
   public abstract boolean canHit();

   //The score shown on the table. Dealer overrides this to hide its face-down card.
   public String getScoreText() {
      return "" + hand.getTotal();
   }
}
