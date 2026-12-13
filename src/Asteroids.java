import static java.awt.event.KeyEvent.*;
import static java.lang.Math.*;

import java.util.*;

class Asteroids extends Game {
  Body ship = new Body(400, 250, 0, 0, 10);
  double angle = -PI / 2;
  boolean thrust;
  List<Body> rocks = new ArrayList<>(), bullets = new ArrayList<>();

  Body rock(double x, double y, int size) {
    double a = rng.nextDouble() * 2 * PI, speed = 1 + 18.0 / size + min(wave, 10) * .09;
    return new Body(x, y, cos(a) * speed, sin(a) * speed, size);
  }

  void wrap(Body b) {
    b.move();
    b.x = (800 + b.x) % 800;
    b.y = (500 + b.y) % 500;
  }

  void update(Input i) {
    if (rocks.isEmpty()) {
      if (tick > 1) wave++;
      for (int j = 0; j < min(wave + 3, 12); j++)
        rocks.add(rock((ship.x + 400) % 800, rng.nextInt(500), 36));
    }
    angle += i.turn() * .08;
    thrust = i.down(VK_UP);
    double u = cos(angle), v = sin(angle);
    ship.dx = limit(ship.dx * .995 + (thrust ? .14 * u : 0), -5, 5);
    ship.dy = limit(ship.dy * .995 + (thrust ? .14 * v : 0), -5, 5);
    wrap(ship);
    if (i.pressed.contains(VK_SHIFT)) {
      ship.x = rng.nextInt(800);
      ship.y = rng.nextInt(500);
    }
    if (shoot(i.fire(), 10))
      bullets.add(new Body(ship.x, ship.y, ship.dx + 8 * u, ship.dy + 8 * v, 2));
    for (Body r : rocks) {
      wrap(r);
      if (r.distance(ship.x, ship.y) < r.size + 8) damage();
    }
    // Iterate over a copy because a collision replaces a rock with two fragments.
    for (Body b : new ArrayList<>(bullets)) {
      wrap(b);
      if (b.age > 62) {
        bullets.remove(b);
        continue;
      }
      for (Body r : rocks)
        if (b.distance(r.x, r.y) < r.size) {
          bullets.remove(b);
          rocks.remove(r);
          cues.add(r.size == 36 ? "LEXPLODE" : r.size == 18 ? "MEXPLODE" : "SEXPLODE");
          award(r.size == 36 ? 20 : r.size == 18 ? 50 : 100);
          if (r.size > 9) for (int j = 0; j < 2; j++) rocks.add(rock(r.x, r.y, r.size / 2));
          break;
        }
    }
  }

  void draw(Pen p) {
    for (Body r : rocks) {
      double[] points = new double[22];
      for (int j = 0; j <= 10; j++) {
        double a = j * PI / 5 + r.age * .008,
            radius = r.size * (.92 + .14 * sin((j % 10) * 4 + r.dx));
        points[j * 2] = r.x + radius * cos(a);
        points[j * 2 + 1] = r.y + radius * sin(a);
      }
      p.path(white, points);
    }
    for (Body b : bullets) p.circle(gold, b.x, b.y, 3, true);
    if (thrust)
      p.line(
          gold,
          ship.x - 8 * cos(angle),
          ship.y - 8 * sin(angle),
          ship.x - 24 * cos(angle),
          ship.y - 24 * sin(angle));
    p.ship(player(), ship.x, ship.y, angle);
  }
}
