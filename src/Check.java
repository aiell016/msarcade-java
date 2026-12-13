import static java.awt.event.KeyEvent.*;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

class Check {
  static void require(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  public static void main(String[] args) throws Exception {
    boolean acm = args.length > 0;
    View view = new View();
    for (int[] size :
        new int[][] {{800, 500}, {1920, 1080}, {3840, 2160}, {1100, 1900}, {3440, 1440}}) {
      view.fit();
      view.resize(size[0], size[1]);
      require(view.worldX(0) <= .001 && view.worldY(0) <= .001);
      view.change(2, view.w / 2, view.h / 2);
      double point = view.worldX(.51 * view.w);
      view.change(1.25, .51 * view.w, view.h / 2);
      if (800 * view.scale() > view.w * 1.3)
        require(Math.abs(point - view.worldX(.51 * view.w)) < .001);
      view.change(10, 0, 0);
      require(view.zoom == 4);
      view.pan(1e6, 1e6);
      view.change(.001, 0, 0);
      require(view.zoom == .5);
      view.fit();
      require(view.cx == 400 && view.cy == 250);
    }
    require(
        Recovered.wordMatches((short) 8, (short) 8)
            && !Recovered.wordMatches((short) -1, (short) -1));
    for (int j = 0; j < 5; j++) {
      Game test = Arcade.create(j);
      Input keys = new Input();
      keys.keys.add(VK_RIGHT);
      keys.keys.add(j == 4 ? VK_Z : VK_SPACE);
      test.step(keys);
      require(test.shot);
      if (j == 3) require(((MissileCommand) test).aimX > 400);
    }
    Arcade panel = new Arcade();
    if (acm) panel.acm = new AcmPen();
    for (int j = 0; j < 5; j++) {
      Game g = Arcade.create(j);
      g.rng.setSeed(10);
      Input i = new Input();
      panel.game = g;
      panel.index = j;
      panel.paused = false;
      Random random = new Random(42);
      for (int n = 0; n < 12000; n++) {
        i.mouse = true;
        i.moved = true;
        i.x = random.nextInt(800);
        i.y = random.nextInt(500);
        i.pressed.add(n % 200 < 100 ? VK_LEFT : VK_RIGHT);
        if (n % 8 == 0) i.pressed.add(VK_UP);
        if (j == 3) i.pressed.clear();
        if (g instanceof Battlezone b && b.tank != null) {
          i.pressed.clear();
          double a = Math.IEEEremainder(b.bearing(b.tank), 2 * Math.PI);
          if (Math.abs(a) > .015) i.pressed.add(a > 0 ? VK_RIGHT : VK_LEFT);
        }
        g.step(i);
        i.finish();
        if (n == 120 || n == 240) {
          int w = n == 120 ? 1920 : 3840, h = w * 9 / 16;
          panel.setSize(w, h);
          panel.view.fit();
          panel.centerZoom(n == 120 ? 1 : 1.5);
          BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
          Graphics2D graphics = image.createGraphics();
          panel.paint(graphics);
          graphics.dispose();
          if (Boolean.getBoolean("preview") && n == 120)
            javax.imageio.ImageIO.write(image, "png", new java.io.File(j + ".png"));
        }
      }
      require(g.tick > 200 && g.score > 0);
      System.out.println(
          Arcade.titles[j]
              + " tick="
              + g.tick
              + " score="
              + g.score
              + " lives="
              + g.lives
              + " wave="
              + g.wave);
    }
  }
}
