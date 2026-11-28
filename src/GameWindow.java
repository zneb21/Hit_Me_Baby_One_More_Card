import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

//The main window: the table on top and the buttons at the bottom
public class GameWindow extends JFrame implements ActionListener {
   private static final Color BAR = new Color(40, 25, 16);
   private static final Color CREAM = new Color(239, 230, 207);
   private static final Color TAN = new Color(176, 150, 112);

   private BlackjackGame game;
   private TablePanel table;
   private int currentBet = 0;   //the bet being built with the chip buttons

   private JLabel chipsLabel;
   private JLabel betLabel;

   //Betting buttons
   private JButton chip5Button;
   private JButton chip25Button;
   private JButton chip50Button;
   private JButton chip100Button;
   private JButton clearButton;
   private JButton dealButton;

   //Playing buttons
   private JButton hitButton;
   private JButton standButton;
   private JButton doubleButton;

   //Other buttons
   private JButton newGameButton;
   private JButton rulesButton;

   public GameWindow(String playerName) {
      game = new BlackjackGame(playerName);
      table = new TablePanel(game);

      setTitle("Blackjack");
      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      setLayout(new BorderLayout());
      add(table, BorderLayout.CENTER);
      add(createBottomBar(), BorderLayout.SOUTH);
      updateScreen();   //hide the buttons that are not needed yet

      pack();
      setResizable(false);
      setLocationRelativeTo(null);   //open in the middle of the screen
   }

   private JPanel createBottomBar() {
      //Left side: chips and bet
      chipsLabel = new JLabel();
      betLabel = new JLabel();
      chipsLabel.setForeground(CREAM);
      betLabel.setForeground(TAN);
      chipsLabel.setFont(new Font("Georgia", Font.BOLD, 18));
      betLabel.setFont(new Font("Georgia", Font.PLAIN, 15));

      JPanel infoPanel = new JPanel(new GridLayout(2, 1));
      infoPanel.setBackground(BAR);
      infoPanel.add(chipsLabel);
      infoPanel.add(betLabel);

      //Right side: the buttons
      chip5Button = makeButton("5", new Color(168, 38, 43), CREAM);
      chip25Button = makeButton("25", new Color(46, 107, 63), CREAM);
      chip50Button = makeButton("50", new Color(43, 79, 122), CREAM);
      chip100Button = makeButton("100", new Color(30, 30, 30), CREAM);
      clearButton = makeButton("Clear", BAR, TAN);
      dealButton = makeButton("Deal", CREAM, BAR);
      hitButton = makeButton("Hit", CREAM, BAR);
      standButton = makeButton("Stand", CREAM, BAR);
      doubleButton = makeButton("Double", CREAM, BAR);
      newGameButton = makeButton("New Game", CREAM, BAR);
      rulesButton = makeButton("Rules", BAR, TAN);

      JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
      buttonPanel.setBackground(BAR);
      buttonPanel.add(chip5Button);
      buttonPanel.add(chip25Button);
      buttonPanel.add(chip50Button);
      buttonPanel.add(chip100Button);
      buttonPanel.add(clearButton);
      buttonPanel.add(dealButton);
      buttonPanel.add(hitButton);
      buttonPanel.add(standButton);
      buttonPanel.add(doubleButton);
      buttonPanel.add(newGameButton);
      buttonPanel.add(rulesButton);

      JPanel bar = new JPanel(new BorderLayout());
      bar.setBackground(BAR);
      bar.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 18));
      bar.add(infoPanel, BorderLayout.WEST);
      bar.add(buttonPanel, BorderLayout.EAST);
      return bar;
   }

   //Every button has the same style, only the colors change
   private JButton makeButton(String text, Color background, Color textColor) {
      JButton button = new JButton(text);
      button.setBackground(background);
      button.setForeground(textColor);
      button.setFont(new Font("Georgia", Font.BOLD, 15));
      button.setFocusPainted(false);
      button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(TAN, 1),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)));
      button.addActionListener(this);
      return button;
   }

   //Runs every time a button is clicked
   @Override
   public void actionPerformed(ActionEvent e) {
      Object clicked = e.getSource();

      if (clicked == chip5Button) {
         currentBet = currentBet + 5;
      } else if (clicked == chip25Button) {
         currentBet = currentBet + 25;
      } else if (clicked == chip50Button) {
         currentBet = currentBet + 50;
      } else if (clicked == chip100Button) {
         currentBet = currentBet + 100;
      } else if (clicked == clearButton) {
         currentBet = 0;
      } else if (clicked == dealButton) {
         try {
            game.startRound(currentBet);
         } catch (InvalidBetException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid bet", JOptionPane.WARNING_MESSAGE);
         }
      } else if (clicked == hitButton) {
         game.hit();
      } else if (clicked == standButton) {
         game.stand();
      } else if (clicked == doubleButton) {
         try {
            game.doubleDown();
         } catch (InvalidBetException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid bet", JOptionPane.WARNING_MESSAGE);
         }
      } else if (clicked == newGameButton) {
         game.resetGame();
         currentBet = 0;
      } else if (clicked == rulesButton) {
         showRules();
      }

      updateScreen();
   }

   //Shows the right buttons for this moment of the game and redraws the table
   private void updateScreen() {
      Player player = game.getPlayer();
      boolean playing = game.isRoundActive();
      boolean gameOver = game.isGameOver();
      boolean betting = !playing && !gameOver;

      //Keep the last bet for the next round, unless the player can no longer afford it
      if (betting && currentBet > player.getChips()) {
         currentBet = 0;
      }

      chipsLabel.setText("Chips  " + player.getChips());
      if (playing) {
         betLabel.setText("Bet  " + player.getBet());
      } else {
         betLabel.setText("Bet  " + currentBet);
      }

      chip5Button.setVisible(betting);
      chip25Button.setVisible(betting);
      chip50Button.setVisible(betting);
      chip100Button.setVisible(betting);
      clearButton.setVisible(betting);
      dealButton.setVisible(betting);

      hitButton.setVisible(playing);
      standButton.setVisible(playing);
      doubleButton.setVisible(playing);
      doubleButton.setEnabled(game.canDoubleDown());

      newGameButton.setVisible(gameOver);

      table.repaint();
   }

   private void showRules() {
      String rules = "Get closer to 21 than the dealer without going over.\n\n"
            + "Cards 2 to 10 are worth their number. J, Q and K are worth 10.\n"
            + "An Ace is worth 11, or 1 if 11 would put you over 21.\n\n"
            + "Hit: take another card.\n"
            + "Stand: keep your cards. The dealer then plays.\n"
            + "Double: double your bet, take one card, then stand.\n\n"
            + "The dealer must hit on 16 or less and stand on 17.\n"
            + "A win pays 1 to 1. Blackjack pays 3 to 2. A tie is a push.";
      JOptionPane.showMessageDialog(this, rules, "Rules", JOptionPane.PLAIN_MESSAGE);
   }
}
