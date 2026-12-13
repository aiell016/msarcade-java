import static java.awt.event.KeyEvent.*;
import static java.lang.Math.*;

import java.util.*;

class MissileCommand extends Game {
  int[] cities = {130, 213, 296, 504, 587, 670}, ammo = {10, 10, 10};
  boolean[] lost = new boolean[6];
  int remaining = 12;
  List<Body> raids = new ArrayList<>(),
      interceptors = new ArrayList<>(),
      blasts = new ArrayList<>();
  boolean keyboard;
  double aimX = 400, aimY = 260;

  MissileCommand() {
    lives = 6;
  }

  int base(int j) {
    return 44 + 356 * j;
  }

  void update(Input i) {
    if (i.moved) keyboard = false;
    if (i.turn() != 0 || i.down(VK_UP) || i.down(VK_DOWN)) keyboard = true;
    if (keyboard) {
      aimX = limit(aimX + 5 * i.turn(), 2, 798);
      aimY = limit(aimY + (i.down(VK_DOWN) ? 5 : 0) - (i.down(VK_UP) ? 5 : 0), 10, 448);
    } else {
      aimX = limit(i.x, 2, 798);
      aimY = limit(i.y, 10, 448);
    }
    if (remaining > 0 && tick % max(20, 64 - wave * 3) == 1) {
      int target;
      do {
        target = rng.nextInt(6);
      } while (lost[target]);
      int x = rng.nextInt(800);
      double time = (280 + rng.nextInt(130)) / (1 + .09 * min(wave, 15));
      raids.add(new Body(x, 0, (cities[target] - x) / time, 470 / time, target));
      remaining--;
    }
    int chosen = i.down(VK_A) ? 0 : i.down(VK_S) ? 1 : i.down(VK_D) ? 2 : -1;
    if (chosen < 0 && i.fire())
      for (int j = 0; j < 3; j++)
        if (ammo[j] > 0 && (chosen < 0 || abs(base(j) - aimX) < abs(base(chosen) - aimX)))
          chosen = j;
    if (chosen >= 0 && shoot(ammo[chosen] > 0, 9)) {
      ammo[chosen]--;
      double dx = aimX - base(chosen), dy = aimY - 458;
      int time = max(1, (int) (hypot(dx, dy) / (chosen == 1 ? 13 : 9)));
      interceptors.add(new Body(base(chosen), 458, dx / time, dy / time, time));
    }
    for (Body b : new ArrayList<>(interceptors)) {
      b.move();
      if (b.age >= b.size) {
        cues.add("MC5");
        blasts.add(new Body(b.x, b.y, 0, 0, 0));
        interceptors.remove(b);
      }
    }
    // A triangular radius function expands and then contracts.
    for (Body b : blasts) b.size = 65 - abs(65 - ++b.age);
    blasts.removeIf(b -> b.size <= 0);
    for (Body r : new ArrayList<>(raids)) {
      r.move();
      if (blasts.stream().anyMatch(b -> b.distance(r.x, r.y) <= b.size)) {
        cues.add("MC5");
        award(25 * wave);
        raids.remove(r);
        blasts.add(new Body(r.x, r.y, 0, 0, 1));
      } else if (r.y >= 470) {
        raids.remove(r);
        if (!lost[r.size]) {
          lost[r.size] = true;
          lives--;
          impact = true;
        }
      }
    }
    if (lives > 0 && remaining == 0 && raids.isEmpty()) {
      score += wave * (100 * lives + 5 * Arrays.stream(ammo).sum());
      wave++;
      remaining = min(12 + wave * 2, 38);
      Arrays.fill(ammo, 10);
      interceptors.clear();
      blasts.clear();
    }
  }

  void draw(Pen p) {
    p.box(grid, 0, 470, 800, 30);
    for (int j = 0; j < 6; j++)
      if (!lost[j])
        for (int k = -2; k <= 2; k++) {
          int h = 10 + (j + 6 + k) * 17 % 21;
          p.box(blue, cities[j] + k * 10 - 4, 470 - h, 8, h);
        }
    for (int j = 0; j < 3; j++) {
      int x = base(j);
      p.path(mint, x - 32, 470, x, 450, x + 32, 470);
      p.text(white, 16, x - 20, 492, "ASD".charAt(j) + " " + ammo[j]);
    }
    for (List<Body> group : Arrays.asList(raids, interceptors))
      for (Body r : group) {
        p.line(group == raids ? pink : mint, r.x - r.dx * r.age, r.y - r.dy * r.age, r.x, r.y);
        p.circle(white, r.x, r.y, 3, true);
      }
    for (Body b : blasts) {
      p.circle(gold, b.x, b.y, b.size, false);
      p.circle(pink, b.x, b.y, b.size * .8, false);
    }
    p.line(white, aimX - 9, aimY, aimX + 9, aimY);
    p.line(white, aimX, aimY - 9, aimX, aimY + 9);
  }
}
