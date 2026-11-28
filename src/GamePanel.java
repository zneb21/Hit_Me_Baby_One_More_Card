import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.Timer;

//The game area of the window. Everything is drawn on a small 480 x 270 picture,
//then that picture is made bigger to fill the window, so every pixel stays sharp.
public class GamePanel extends JPanel implements ActionListener, MouseListener, MouseMotionListener, KeyListener {
   public static final int WIDTH = 480;
   public static final int HEIGHT = 270;

   private BufferedImage canvas = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
   private Screen screen;
   private Ambience ambience = new Ambience();
   private Timer timer;

   public GamePanel() {
      setBackground(Color.BLACK);
      setFocusable(true);
      addMouseListener(this);
      addMouseMotionListener(this);
      addKeyListener(this);
      screen = new TitleScreen(this);
      timer = new Timer(16, this);   //about 60 frames per second
      timer.start();
   }

   public Ambience getAmbience() {
      return ambience;
   }

   public void setScreen(Screen newScreen) {
      screen = newScreen;
   }

   //Runs every frame: move everything, then redraw
   @Override
   public void actionPerformed(ActionEvent e) {
      ambience.update();
      screen.update();
      repaint();
   }

   @Override
   protected void paintComponent(Graphics g) {
      super.paintComponent(g);
      Graphics2D canvasGraphics = canvas.createGraphics();
      screen.draw(canvasGraphics);
      canvasGraphics.dispose();
      g.drawImage(canvas, offsetX(), offsetY(), WIDTH * scale(), HEIGHT * scale(), null);
   }

   //How many times bigger the picture is drawn (a whole number keeps the pixels square)
   private int scale() {
      int scale = Math.min(getWidth() / WIDTH, getHeight() / HEIGHT);
      if (scale < 1) {
         scale = 1;
      }
      return scale;
   }

   //The picture is centered in the window, with black bars if the window shape is different
   private int offsetX() {
      return (getWidth() - WIDTH * scale()) / 2;
   }

   private int offsetY() {
      return (getHeight() - HEIGHT * scale()) / 2;
   }

   //Changes a mouse position in the window into a position on the 480 x 270 picture
   private int toCanvasX(MouseEvent e) {
      return (e.getX() - offsetX()) / scale();
   }

   private int toCanvasY(MouseEvent e) {
      return (e.getY() - offsetY()) / scale();
   }

   @Override
   public void mousePressed(MouseEvent e) {
      requestFocusInWindow();
      screen.click(toCanvasX(e), toCanvasY(e));
   }

   @Override
   public void mouseMoved(MouseEvent e) {
      screen.setMouse(toCanvasX(e), toCanvasY(e));
   }

   @Override
   public void mouseDragged(MouseEvent e) {
      screen.setMouse(toCanvasX(e), toCanvasY(e));
   }

   @Override
   public void keyPressed(KeyEvent e) {
      screen.keyPressed(e.getKeyCode());
   }

   //These events are not used, but the interfaces require them
   @Override
   public void mouseClicked(MouseEvent e) {
   }

   @Override
   public void mouseReleased(MouseEvent e) {
   }

   @Override
   public void mouseEntered(MouseEvent e) {
   }

   @Override
   public void mouseExited(MouseEvent e) {
   }

   @Override
   public void keyReleased(KeyEvent e) {
   }

   @Override
   public void keyTyped(KeyEvent e) {
   }
}
