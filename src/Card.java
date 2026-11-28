//One playing card, for example the Ace of Spades
public class Card {
   private String rank;     //"A", "2" to "10", "J", "Q", "K"
   private String suit;     //"Spades", "Hearts", "Diamonds", "Clubs"
   private boolean faceUp;  //false = the card is shown face down

   public Card(String rank, String suit) {
      this.rank = rank;
      this.suit = suit;
      this.faceUp = true;
   }

   public String getRank() {
      return rank;
   }

   public String getSuit() {
      return suit;
   }

   public boolean isFaceUp() {
      return faceUp;
   }

   public void setFaceUp(boolean faceUp) {
      this.faceUp = faceUp;
   }

   //Ace = 11, J Q K = 10, the rest are worth their number
   public int getValue() {
      if (rank.equals("A")) {
         return 11;
      } else if (rank.equals("J") || rank.equals("Q") || rank.equals("K")) {
         return 10;
      } else {
         return Integer.parseInt(rank);
      }
   }

   public boolean isAce() {
      return rank.equals("A");
   }

   public boolean isRed() {
      return suit.equals("Hearts") || suit.equals("Diamonds");
   }

   //The suit symbol that is drawn on the card
   public String getSymbol() {
      if (suit.equals("Spades")) {
         return "♠";
      } else if (suit.equals("Hearts")) {
         return "♥";
      } else if (suit.equals("Diamonds")) {
         return "♦";
      } else {
         return "♣";
      }
   }

   @Override
   public String toString() {
      return rank + " of " + suit;
   }
}
