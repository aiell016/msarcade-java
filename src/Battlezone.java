import static java.awt.event.KeyEvent.*;
import static java.lang.Math.*;

import java.util.*;

class Battlezone extends Game {
  double x, y, angle;
  boolean moving;
  Body tank;
  int kills;
  List<Body> shells = new ArrayList<>();

  double bearing(Body b) {
    return atan2(b.y - y, b.x - x) - angle;
  }

  void update(Input i) {
    angle += i.turn() * .027;
    double speed = (i.down(VK_UP) ? 2 : 0) - (i.down(VK_DOWN) ? 1.6 : 0);
    moving = speed != 0;
    x += speed * cos(angle);
    y += speed * sin(angle);
    if (tank == null || tank.distance(x, y) > 1150) {
      double a = angle + rng.nextDouble() * 1.6 - .8;
      tank = new Body(x + 600 * cos(a), y + 600 * sin(a), 0, 0, 0);
    }
    double a = bearing(tank) + angle;
    double advance = tank.distance(x, y) > 180 ? -1 : .35;
    tank.x += advance * cos(a) + sin(a) * sin(tick * .018);
    tank.y += advance * sin(a) - cos(a) * sin(tick * .018);
    if (tank.distance(x, y) < 30) damage();
    if (shoot(i.fire(), 32)) shells.add(new Body(x, y, 10 * cos(angle), 10 * sin(angle), 1));
    if (tick % max(70, 190 - 10 * wave) == 0) {
      cues.add("BZ7");
      double velocity = -(3 + min(10, wave) * .25);
      shells.add(new Body(tank.x, tank.y, velocity * cos(a), velocity * sin(a), 0));
    }
    for (Body b : new ArrayList<>(shells)) {
      b.move();
      if (b.size == 0 && b.distance(x, y) < 19) {
        damage();
        shells.remove(b);
      }
      if (b.size == 1 && tank != null && tank.distance(b.x, b.y) < 25) {
        cues.add("BZ11");
        award(1000);
        tank = null;
        shells.remove(b);
        wave = 1 + (++kills) / 4;
      }
      if (b.age > 320) shells.remove(b);
    }
  }

  // Perspective divides lateral offset and apparent size by forward depth.
  void project(Pen p, Body b) {
    double a = bearing(b), depth = b.distance(x, y) * cos(a);
    if (depth < 7 || abs(tan(a)) > 1.2) return;
    double cx = 400 + 440 * tan(a), s = min(6, 440 / depth);
    if (b != tank) {
      p.circle(b.size == 1 ? gold : pink, cx, 250, 3 * s, true);
      return;
    }
    p.path(
        mint,
        cx - 25 * s,
        250 + 10 * s,
        cx - 20 * s,
        250,
        cx + 20 * s,
        250,
        cx + 25 * s,
        250 + 10 * s,
        cx - 25 * s,
        250 + 10 * s);
    p.path(
        mint, cx - 14 * s, 250, cx - 9 * s, 250 - 9 * s, cx + 9 * s, 250 - 9 * s, cx + 14 * s, 250);
    p.circle(pink, cx, 250 - 4 * s, 2 * s, false);
  }

  void draw(Pen p) {
    for (int j = 0; j < 800; j += 10) {
      double a = angle + atan((j - 400) / 440.0), b = angle + atan((j - 390) / 440.0);
      p.line(
          blue,
          j,
          246 - abs(48 * sin(7 * a) + 17 * sin(21 * a)),
          j + 10,
          246 - abs(48 * sin(7 * b) + 17 * sin(21 * b)));
    }
    p.line(mint, 0, 250, 800, 250);
    // Project a stationary grid of ground markers to show motion.
    for (int u = -7; u <= 7; u++)
      for (int v = -7; v <= 7; v++) {
        double dx = u * 80 - x % 80, dy = v * 80 - y % 80, d = dx * cos(angle) + dy * sin(angle);
        if (d > 24)
          p.circle(
              grid, 400 + 440 * (dy * cos(angle) - dx * sin(angle)) / d, 250 + 5500 / d, 2, true);
      }
    p.circle(mint, 400, 81, 59, false);
    p.path(grid, 360, 38, 400, 81, 440, 38);
    if (tank != null) {
      project(p, tank);
      double r = min(55, tank.distance(x, y) / 12);
      p.circle(pink, 400 + r * sin(bearing(tank)), 81 - r * cos(bearing(tank)), 4, true);
    }
    for (Body b : shells) project(p, b);
    p.path(player(), 375, 258, 375, 242, 390, 242);
    p.path(player(), 425, 258, 425, 242, 410, 242);
    p.circle(white, 400, 250, 2, true);
  }
}
