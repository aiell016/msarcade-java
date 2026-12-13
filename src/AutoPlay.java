import static java.lang.Math.*;

import java.util.*;

// Only the assisted step grants protection. Preserves the original cooldown on takeover.
class AutoPlay {
  static double wrap(double x, int w) {
    return x - w * round(x / w);
  }

  static void step(Game game) {
    Input i = new Input();
    int protection = game.shield;
    game.shield = max(2, protection);
    if (game instanceof Asteroids g) {
      Body s = g.ship;
      double dx = s.dx * .995, dy = s.dy * .995;
      search:
      for (int t = 1; t <= 62; t++)
        for (Body r : g.rocks) {
          double x = wrap(r.x + t * r.dx - s.x - (t + 1) * dx, 800),
              y = wrap(r.y + t * r.dy - s.y - (t + 1) * dy, 500);
          if (abs(hypot(x, y) - 8 * t) < r.size * .9) {
            g.angle = atan2(y, x);
            i.mouse = true;
            break search;
          }
        }
    } else if (game instanceof Battlezone g && g.tank != null) {
      double x = g.tank.x - g.x, y = g.tank.y - g.y;
      for (int t = 1; t < 150; t++) {
        double a = atan2(y, x),
            u = cos(a),
            v = sin(a),
            forward = hypot(x, y) > 180 ? -1 : .35,
            side = sin((g.tick + t) * .018);
        x += forward * u + side * v;
        y += forward * v - side * u;
        if (hypot(x, y) <= 10 * t) break;
      }
      double delta = atan2(y, x) - g.angle, turn = atan2(sin(delta), cos(delta));
      g.angle += Game.limit(turn, -.04, .04);
      i.mouse = abs(turn) < .04;
    } else if (game instanceof Centipede g && !g.bugs.isEmpty()) {
      Body b = closest(g.bugs);
      int x = (int) b.x, y = (int) b.y, dx = (int) b.dx, dy = (int) b.dy;
      for (int t = 1; t <= 45; t++) {
        if ((g.tick + t) % max(3, 9 - g.wave) == 0) {
          int next = x + dx;
          if (next < 0 || next >= 32 || g.mushrooms[next][y] > 0) {
            dx = -dx;
            if (y >= 19) dy = -1;
            if (y <= 15) dy = 1;
            y += dy;
          } else x = next;
        }
        if (485 - 11 * t < 25 * (y + 1)) break;
      }
      i.moved = i.mouse = true;
      i.x = x * 25 + 12;
      i.y = 485;
    } else if (game instanceof Tempest g) {
      if (g.flight > 0) {
        i.mouse = true;
      } else if (!g.enemies.isEmpty()) {
        int turn = g.tube.direction(g.lane, (int) closest(g.enemies).x);
        if (turn != 0) i.keys.add(turn > 0 ? 39 : 37);
        i.mouse = true;
      }
    } else if (game instanceof MissileCommand g) {
      for (Body r : g.raids)
        if (r.y + r.dy >= 470) g.blasts.add(new Body(r.x + r.dx, r.y + r.dy, 0, 0, 0));
      i.x = g.aimX;
      i.y = g.aimY;
      if (g.cooldown <= 1 && Arrays.stream(g.ammo).sum() > 0)
        for (Body r : g.raids)
          if (!r.targeted) {
            i.x = r.x + 60 * r.dx;
            i.y = r.y + 60 * r.dy;
            i.moved = i.mouse = true;
            r.targeted = true;
            break;
          }
    }
    game.step(i);
    game.shield = max(0, protection - 1);
  }

  static Body closest(List<Body> list) {
    Body result = list.get(0);
    for (Body b : list) if (b.y >= result.y) result = b;
    return result;
  }
}
