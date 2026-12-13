import static java.awt.event.KeyEvent.*;

import java.util.*;

class Centipede extends Game {
  int[][] mushrooms = new int[32][20];
  List<Body> bugs = new ArrayList<>(), shots = new ArrayList<>();
  double x = 400, y = 475;

  // Each segment follows the same grid rules independently. New mushrooms split the train.
  void update(Input i) {
    if (bugs.isEmpty()) {
      if (tick > 1) wave++;
      for (int n = 0; n < (wave == 1 ? 48 : 8); n++)
        mushrooms[rng.nextInt(32)][2 + rng.nextInt(13)] = 3;
      for (int n = 0; n < Math.min(10 + wave, 22); n++) bugs.add(new Body(22 - n, 0, 1, 1, 0));
    }
    if (i.moved) {
      x = limit(i.x, 12, 788);
      y = limit(i.y, 395, 485);
    }
    x = limit(x + i.turn() * 6, 12, 788);
    y = limit(y + (i.down(VK_DOWN) ? 5 : 0) - (i.down(VK_UP) ? 5 : 0), 395, 485);
    if (shoot(i.fire(), 9)) shots.add(new Body(x, y, 0, -11, 0));
    for (Body b : bugs) {
      if (tick % Math.max(3, 9 - wave) == 0) {
        int next = (int) (b.x + b.dx);
        if (next < 0 || next >= 32 || mushrooms[next][(int) b.y] > 0) {
          b.dx = -b.dx;
          if (b.y >= 19) b.dy = -1;
          if (b.y <= 15) b.dy = 1;
          b.y += b.dy;
        } else b.x = next;
      }
      if (Math.hypot(25 * b.x + 12 - x, 25 * b.y + 12 - y) < 22) damage();
    }
    for (Body s : new ArrayList<>(shots)) {
      s.move();
      if (s.y < 0) {
        shots.remove(s);
        continue;
      }
      int col = (int) s.x / 25, row = (int) s.y / 25;
      for (Body b : bugs)
        if (b.x == col && b.y == row) {
          cues.add("CP8");
          award(b == bugs.get(0) ? 100 : 10);
          bugs.remove(b);
          shots.remove(s);
          mushrooms[col][row] = 3;
          break;
        }
      if (shots.contains(s) && mushrooms[col][row] > 0) {
        shots.remove(s);
        if (--mushrooms[col][row] == 0) score++;
      }
    }
  }

  void draw(Pen p) {
    for (int a = 0; a < 32; a++)
      for (int b = 0; b < 20; b++) {
        int hp = mushrooms[a][b];
        if (hp == 0) continue;
        int cx = 25 * a + 12, cy = 25 * b + 12;
        p.box(white, cx - 3, cy, 6, 9);
        p.circle(hp == 3 ? pink : gold, cx, cy - 2, hp + 5, true);
        p.circle(white, cx - 2, cy - 5, 2, true);
      }
    for (Body b : bugs) {
      double cx = 25 * b.x + 12, cy = 25 * b.y + 12;
      p.circle(b == bugs.get(0) ? gold : mint, cx, cy, 11, true);
      p.circle(ink, cx + 4 * b.dx, cy - 3, 3, true);
    }
    for (Body s : shots) p.line(gold, s.x, s.y, s.x, s.y + 12);
    p.ship(player(), x, y, -Math.PI / 2);
  }
}
