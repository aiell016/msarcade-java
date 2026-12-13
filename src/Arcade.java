import static java.awt.event.KeyEvent.*;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.sound.sampled.*;
import javax.swing.*;

public class Arcade extends JPanel {
  static String[] titles = {"Asteroids", "Battlezone", "Centipede", "Missile Command", "Tempest"};
  static String[] hints = {
    "Turn with arrows   /   Up thrusts   /   Space fires   /   Shift jumps",
    "Arrows drive and turn   /   Space fires   /   Red dot marks the enemy",
    "Mouse or arrows move   /   Click or Space fires   /   Clear the bugs",
    "Arrows or mouse aim   /   Space or click fires   /   A S D select and fire bases",
    "Point or turn with arrows   /   Click or Z fires   /   Space zaps"
  };
  static String[][] sounds = {
    {"ASTEROID-PFIRE", "ASTEROID-LEXPLODE"},
    {"BZ-BZ6", "BZ-BZ15"},
    {"CP-CP2", "CP-CP5"},
    {"MC-MC3", "MC-MC5"},
    {"TEMPEST-TM2", "TEMPEST-TM5"}
  };

  static Game create(int n) {
    switch (n) {
      case 0:
        return new Asteroids();
      case 1:
        return new Battlezone();
      case 2:
        return new Centipede();
      case 3:
        return new MissileCommand();
      default:
        return new Tempest();
    }
  }

  final Input input = new Input();
  final View view = new View();
  Game game;
  AcmPen acm;
  JComboBox<String> games = new JComboBox<>(titles);
  int index, mx = -1, my;
  boolean paused = true, pan;
  Clip[] clips = new Clip[2];
  JLabel status = new JLabel("", SwingConstants.CENTER),
      help = new JLabel("", SwingConstants.CENTER);
  JButton pause = new JButton("Play"), fit = new JButton("Fit 100%");
  JCheckBox sound = new JCheckBox("Sound", true);
  long last = System.nanoTime();
  double time;

  void reset(int choice) {
    index = choice;
    game = create(choice);
    view.fit();
    mx = -1;
    input.x = 400;
    input.y = 250;
    input.clear();
    game.step(input);
    paused = true;
    help.setText(hints[index]);
    for (int k = 0; k < 2; k++) {
      if (clips[k] != null) clips[k].close();
      clips[k] = null;
      try (AudioInputStream stream =
          AudioSystem.getAudioInputStream(
              Arcade.class.getResource("/" + sounds[index][k] + ".wav"))) {
        Clip c = AudioSystem.getClip();
        c.open(stream);
        clips[k] = c;
      } catch (Exception ex) {
        sound.setToolTipText("Audio unavailable: " + ex);
      }
    }
    requestFocusInWindow();
  }

  void playSound(int k) {
    Clip c = clips[k];
    if (sound.isSelected() && c != null) {
      c.stop();
      c.setFramePosition(0);
      c.start();
    }
  }

  void toggle() {
    if (game.lives <= 0) reset(index);
    paused = !paused;
    input.clear();
    requestFocusInWindow();
  }

  void aim() {
    if (mx < 0) return;
    input.x = Game.limit(view.worldX(mx), 0, 799);
    input.y = Game.limit(view.worldY(my), 0, 499);
  }

  void zoom(double factor, double x, double y) {
    view.resize(getWidth(), getHeight());
    view.change(factor, x, y);
    aim();
    repaint();
  }

  void centerZoom(double factor) {
    zoom(factor, getWidth() / 2., getHeight() / 2.);
  }

  void fit() {
    view.fit();
    aim();
    repaint();
  }

  void controls() {
    setFocusable(true);
    addKeyListener(
        new KeyAdapter() {
          public void keyPressed(KeyEvent e) {
            int k = e.getKeyCode();
            if (!input.keys.add(k)) return;
            if (k >= VK_1 && k <= VK_5) {
              games.setSelectedIndex(k - VK_1);
              input.keys.add(k);
              return;
            }
            switch (k) {
              case VK_F1:
                Help.show(Arcade.this);
                break;
              case VK_M:
                sound.doClick(0);
                break;
              case VK_P:
              case VK_ESCAPE:
              case VK_ENTER:
              case VK_F3:
                toggle();
                input.keys.add(k);
                break;
              case VK_R:
              case VK_F2:
                reset(index);
                toggle();
                input.keys.add(k);
                break;
              case VK_ADD:
              case VK_EQUALS:
              case VK_PLUS:
                centerZoom(1.15);
                break;
              case VK_SUBTRACT:
              case VK_MINUS:
                centerZoom(1 / 1.15);
                break;
              case VK_0:
              case VK_NUMPAD0:
                fit();
                break;
              default:
                input.pressed.add(k);
            }
          }

          public void keyReleased(KeyEvent e) {
            input.keys.remove(e.getKeyCode());
          }
        });
    addFocusListener(
        new FocusAdapter() {
          public void focusLost(FocusEvent e) {
            paused = true;
            input.clear();
            pan = false;
          }
        });
    MouseAdapter mouse =
        new MouseAdapter() {
          void position(MouseEvent e) {
            mx = e.getX();
            my = e.getY();
            aim();
            input.moved = true;
          }

          public void mouseMoved(MouseEvent e) {
            position(e);
          }

          public void mousePressed(MouseEvent e) {
            requestFocusInWindow();
            position(e);
            if (!SwingUtilities.isLeftMouseButton(e)) {
              pan = true;
              input.moved = false;
              return;
            }
            if (!paused) {
              input.mouse = true;
              input.pressed.add(-1);
            }
          }

          public void mouseReleased(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) input.mouse = false;
            else pan = false;
          }

          public void mouseDragged(MouseEvent e) {
            if (pan) view.pan(e.getX() - mx, e.getY() - my);
            position(e);
            if (pan) input.moved = false;
          }

          public void mouseWheelMoved(MouseWheelEvent e) {
            mx = e.getX();
            my = e.getY();
            zoom(Math.pow(1.12, -e.getPreciseWheelRotation()), mx, my);
          }
        };
    addMouseListener(mouse);
    addMouseMotionListener(mouse);
    addMouseWheelListener(mouse);
  }

  void frame() {
    long now = System.nanoTime();
    time += Math.min(.10, (now - last) / 1e9);
    last = now;
    view.resize(getWidth(), getHeight());
    aim();
    while (time >= 1. / 60) {
      time -= 1. / 60;
      view.pan(
          (input.down(VK_J) ? 9 : 0) - (input.down(VK_L) ? 9 : 0),
          (input.down(VK_I) ? 9 : 0) - (input.down(VK_K) ? 9 : 0));
      aim();
      if (!paused && game.lives > 0) {
        game.step(input);
        if (game.shot) playSound(0);
        if (game.impact) playSound(1);
      }
      input.finish();
    }
    pause.setText(game.lives <= 0 ? "Replay" : paused ? "Play" : "Pause");
    fit.setText("Fit " + Math.round(view.zoom * 100) + "%");
    status.setText(
        "SCORE   "
            + game.score
            + "       WAVE   "
            + game.wave
            + "       "
            + (index == 3 ? "CITIES" : "LIVES")
            + "   "
            + game.lives);
    repaint();
  }

  protected void paintComponent(Graphics original) {
    super.paintComponent(original);
    Graphics2D g = (Graphics2D) original.create();
    view.resize(getWidth(), getHeight());
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.translate(view.w / 2, view.h / 2);
    g.scale(view.scale(), view.scale());
    g.translate(-view.cx, -view.cy);
    g.clipRect(0, 0, 800, 500);
    SwingPen pen = new SwingPen(g);
    pen.box(Game.ink, 0, 0, 800, 500);
    for (int n = 0; n < 90; n++)
      pen.circle(Game.grid, (n * 163) % 800, (n * n * 43) % 500, 1, true);
    if (acm == null) game.draw(pen);
    else acm.paint(g, game);
    g.dispose();
    if (paused || game.lives <= 0) {
      Graphics2D ui = (Graphics2D) original.create();
      ui.setColor(new Color(4, 12, 24, 202));
      ui.fillRect(0, getHeight() / 2 - 65, getWidth(), 130);
      label(ui, titles[index].toUpperCase(), 30, -6, Game.mint);
      label(
          ui,
          game.lives <= 0
              ? "Game over    /    Enter to replay"
              : game.tick == 1 ? "Press Enter or choose Play" : "Paused    /    Enter to resume",
          18,
          29,
          Game.white);
      ui.dispose();
    }
  }

  void label(Graphics2D g, String s, int size, int dy, Color color) {
    g.setColor(color);
    g.setFont(new Font("SansSerif", Font.BOLD, size));
    g.drawString(s, (getWidth() - g.getFontMetrics().stringWidth(s)) / 2, getHeight() / 2 + dy);
  }

  void open(boolean useACM) {
    if (useACM) acm = new AcmPen();
    JFrame window =
        new JFrame("Microsoft Arcade  /  Teaching edition  /  " + (useACM ? "ACM" : "Java2D"));
    window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    JPanel bar = new JPanel();
    JButton info = new JButton("Help F1");
    info.addActionListener(e -> Help.show(this));
    JButton restart = new JButton("Restart"), plus = new JButton("+"), minus = new JButton("-");
    for (JComponent c : new JComponent[] {games, pause, restart, minus, fit, plus, sound, info}) {
      c.setFocusable(false);
      c.setFont(new Font("SansSerif", Font.BOLD, 15));
      bar.add(c);
    }
    games.addActionListener(e -> reset(games.getSelectedIndex()));
    pause.addActionListener(e -> toggle());
    restart.addActionListener(
        e -> {
          reset(index);
          toggle();
        });
    plus.addActionListener(e -> centerZoom(1.15));
    minus.addActionListener(e -> centerZoom(1 / 1.15));
    fit.addActionListener(e -> fit());
    JPanel bottom = new JPanel(new GridLayout(3, 1));
    bottom.setBackground(Game.ink);
    JLabel guide =
        new JLabel(
            "Wheel or +/- zoom    /    Right-drag pans    /    0 fits    /    P pauses",
            SwingConstants.CENTER);
    for (JLabel l : new JLabel[] {status, help, guide}) {
      l.setFont(new Font("SansSerif", Font.BOLD, l == status ? 19 : 16));
      l.setForeground(l == status ? Game.gold : Game.white);
      bottom.add(l);
    }
    bottom.setPreferredSize(new Dimension(640, 94));
    window.add(bar, BorderLayout.NORTH);
    window.add(this);
    window.add(bottom, BorderLayout.SOUTH);
    setBackground(new Color(0x040912));
    controls();
    reset(0);
    Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    window.setMinimumSize(
        new Dimension(
            Math.min(screen.width, Math.max(690, bar.getPreferredSize().width + 60)),
            Math.min(410, screen.height)));
    window.setSize(Math.min(1160, screen.width), Math.min(860, screen.height));
    window.setLocationRelativeTo(null);
    window.setVisible(true);
    if (System.getProperty("os.name").startsWith("Windows")
        && !Boolean.getBoolean("arcade.noTouch")) {
      try {
        if (Touch.install(window, this))
          guide.setText(
              "Pinch, wheel or +/- zoom    /    Right-drag pans    /    0 fits    /    P pauses");
      } catch (LinkageError | RuntimeException ex) {
        System.err.println("Touch bridge unavailable: " + ex);
      }
    }
    requestFocusInWindow();
    new Timer(16, e -> frame()).start();
  }

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new Arcade().open(args.length > 0 && args[0].equals("acm")));
  }
}
