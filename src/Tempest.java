import static java.awt.event.KeyEvent.*;
import static java.lang.Math.*;

import java.util.*;

class Tempest extends Game {
  int lane, remaining = 16;
  boolean zap = true;
  List<Body> enemies = new ArrayList<>(), shots = new ArrayList<>();

  // x stores a lane index. y stores radial distance from the tunnel center.
  double angle(double lane) {
    return lane * PI / 8;
  }

  double x(double lane, double r) {
    return 400 + r * cos(angle(lane));
  }

  double y(double lane, double r) {
    return 250 + r * sin(angle(lane));
  }

  void update(Input i) {
    if (i.moved) lane = ((int) round(atan2(i.y - 250, i.x - 400) * 8 / PI) + 16) % 16;
    if (tick % 5 == 0) lane = (lane + i.turn() + 16) % 16;
    if (remaining > 0 && tick % max(16, 44 - wave * 2) == 1) {
      enemies.add(new Body(rng.nextInt(16), 32, 0, .72 + min(wave, 14) * .10, 0));
      remaining--;
    }
    if (shoot(i.mouse || i.down(-1) || i.down(VK_Z), 8)) shots.add(new Body(lane, 220, 0, -8, 0));
    if (zap && i.pressed.contains(VK_SPACE) && !enemies.isEmpty()) {
      zap = false;
      award(enemies.size() * 100);
      enemies.clear();
    }
    for (Body s : shots) s.move();
    shots.removeIf(s -> s.y < 22);
    for (Body e : new ArrayList<>(enemies)) {
      e.move();
      if (e.y >= 218) {
        e.y = 218;
        if (e.x != lane && e.age % 22 == 0)
          e.x = (e.x + ((lane - e.x + 16) % 16 < 8 ? 1 : 15)) % 16;
      }
      for (Body s : shots)
        if (s.x == e.x && abs(e.y - s.y) < 13) {
          shots.remove(s);
          enemies.remove(e);
          award(150);
          break;
        }
      if (enemies.contains(e) && e.y >= 218 && e.x == lane) {
        damage();
        enemies.remove(e);
      }
    }
    if (remaining == 0 && enemies.isEmpty()) {
      wave++;
      remaining = 16 + min(wave, 15) * 2;
      zap = true;
    }
  }

  void draw(Pen p) {
    for (int j = 0; j < 16; j++) {
      double a = j - .5;
      p.line(blue, x(a, 32), y(a, 32), x(a, 222), y(a, 222));
      for (int r : new int[] {32, 82, 145, 222})
        p.line(r == 222 ? blue : grid, x(a, r), y(a, r), x(a + 1, r), y(a + 1, r));
    }
    for (Body e : enemies) {
      double a = e.x, r = e.y;
      p.path(
          pink,
          x(a - .35, r - 8),
          y(a - .35, r - 8),
          x(a + .35, r + 8),
          y(a + .35, r + 8),
          x(a + .35, r - 8),
          y(a + .35, r - 8),
          x(a - .35, r + 8),
          y(a - .35, r + 8),
          x(a - .35, r - 8),
          y(a - .35, r - 8));
    }
    for (Body s : shots) p.circle(white, x(s.x, s.y), y(s.x, s.y), 3, true);
    p.ship(player(), x(lane, 222), y(lane, 222), angle(lane) + PI);
    p.text(zap ? gold : blue, 16, 28, 45, zap ? "ZAP READY" : "ZAP SPENT");
  }
}
