//Custom exception for the betting rules (bet under 10 coins, or more than the player has)
public class InvalidBetException extends Exception {

   public InvalidBetException(String message) {
      super(message);
   }
}
