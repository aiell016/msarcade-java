import static java.lang.Math.*;

import java.awt.Color;
import java.util.*;

// Positions store lane and radial progress. Flight ticks continue to accept steering.
class Tempest extends Game {
  int lane, remaining = 16, flight, landings, serial;
  Tube tube = new Tube(1, 0), next;
  boolean zap = true;
  ArrayList<Body> enemies = new ArrayList<>(),
      shots = new ArrayList<>(),
      incoming = new ArrayList<>();
  ArrayDeque<Integer> queued = new ArrayDeque<>();
  double[] spikes = new double[16];
  static final int FLIPPER = 0, TANKER = 1, SPIKER = 2, FUSEBALL = 3, PULSAR = 4;

  void prepare() {
    queued.clear();
    for (int j = 0; j < remaining; j++) queued.add(rng.nextInt(tube.n));
  }

  void start(int level) {
    wave = level;
    tube = new Tube(level, score);
    lane = tube.lane(lane);
    remaining = level == 1 ? 16 : 16 + min(level, 15) * 2;
    serial = 0;
    Arrays.fill(spikes, 0);
    incoming.clear();
    shots.clear();
    zap = true;
    prepare();
  }

  void steer(Input i) {
    int oldLane = lane;
    if (i.moved) {
      double best = Double.POSITIVE_INFINITY;
      for (int j = 0; j < tube.n; j++) {
        double[] a = tube.at(j + .5, 1);
        double d = hypot(i.x - a[0], i.y - a[1]);
        if (d < best) {
          best = d;
          lane = j;
        }
      }
    }
    if (tick % 5 == 0) lane = tube.lane(lane + i.turn());
    if (oldLane != lane) cues.add("TM1");
  }

  void spawn(int lane, double r, int kind) {
    enemies.add(new Body(lane, r, 0, .75 * (.72 + min(wave, 14) * .1), kind));
  }

  void update(Input i) {
    boolean firing = i.mouse || i.down(90) || i.down(-1);
    if (flight > 0) {
      if (flight <= 110) {
        steer(i);
        if (shoot(firing, 8)) spikes[lane] = max(0, spikes[lane] - 32);
        if (spikes[lane] > 222 - 190.0 * flight / 110) {
          damage();
          spikes[lane] = 0;
        }
      }
      if (++flight > 264) {
        flight = 0;
        landings++;
        start(min(99, wave + 1));
      }
      return;
    }
    steer(i);
    if (queued.isEmpty() && remaining > 0) prepare();
    if (remaining > 0 && tick % max(16, 44 - wave * 2) == 1) {
      cues.add("TM2");
      int k = ++serial;
      int kind =
          wave >= 17 && k % 11 == 0
              ? PULSAR
              : wave >= 11 && k % 9 == 0
                  ? FUSEBALL
                  : wave >= 4 && k % 5 == 0 ? SPIKER : wave >= 3 && k % 4 == 0 ? TANKER : FLIPPER;
      spawn(queued.remove(), 32, kind);
      remaining--;
    }
    if (shoot(firing, 8)) shots.add(new Body(lane, 220, 0, -8, 0));
    if (zap && i.pressed.contains(32) && !enemies.isEmpty()) {
      cues.add("TM5");
      zap = false;
      award(enemies.size() * 100);
      enemies.clear();
    }
    for (Body shot : shots) shot.move();
    for (Body e : new ArrayList<>(enemies)) {
      e.move();
      int j = (int) e.x;
      if (e.size == SPIKER && e.y < 168) spikes[j] = e.y;
      if (e.age % 121 == 0 && e.y < 175 && e.size != FUSEBALL)
        incoming.add(new Body(j, e.y, 0, 1.85, 0));
      if (e.size == PULSAR && e.age % 100 == 0 && j == lane) damage();
      if (e.y >= 218) {
        e.y = 218;
        if (e.age % 22 == 0) e.x = tube.lane(j + tube.direction(j, lane));
      } else if (e.size == FUSEBALL && e.age % 40 == 0)
        e.x = tube.lane(j + tube.direction(j, lane));
      Body hit = null;
      for (Body s : shots)
        if (s.x == e.x && abs(e.y - s.y) < 13) {
          hit = s;
          break;
        }
      if (hit != null || e.y >= 218 && (e.x == lane || e.size == TANKER)) {
        if (hit != null) {
          shots.remove(hit);
          cues.add("TM5");
          award(new int[] {150, 100, 50, 250, 200}[e.size]);
        } else if (e.size != TANKER) damage();
        enemies.remove(e);
        if (e.size == TANKER)
          for (int d : new int[] {-1, 1}) spawn(tube.lane((int) e.x + d), e.y, FLIPPER);
      }
    }
    shots.removeIf(
        s -> {
          int j = (int) s.x;
          if (s.y <= spikes[j]) {
            spikes[j] = max(0, spikes[j] - 28);
            score += 2;
            return true;
          }
          return s.y < 22;
        });
    incoming.removeIf(
        s -> {
          s.move();
          if (s.y < 218) return false;
          if (s.x == lane) damage();
          return true;
        });
    if (remaining == 0 && enemies.isEmpty()) {
      flight = 1;
      next = new Tube(min(99, wave + 1), score);
      shots.clear();
      incoming.clear();
    }
  }

  void drawSpikes(Pen p, double z) {
    for (int j = 0; j < 16; j++)
      if (spikes[j] > 32)
        tube.path(p, mint, tube.at(j + .5, .15 * z), tube.at(j + .5, spikes[j] / 222 * z));
  }

  void drawFlight(Pen p) {
    int t = flight;
    if (Boolean.getBoolean("arcade.reduceMotion")) {
      tube.draw(p, 1, .15, lane);
      drawSpikes(p, 1);
      tube.blaster(p, lane, 1, gold);
      p.text(gold, 18, 280, 30, t <= 110 ? "DESCENDING / AVOID SPIKES" : "SUPERZAPPER RECHARGE");
      return;
    }
    if (t <= 110) {
      double u = t / 110.0, z = 1 / (1 - .91 * u * u);
      tube.draw(p, z, .15 * z, lane);
      drawSpikes(p, z);
      tube.blaster(p, lane, 1, gold);
      if (Arrays.stream(spikes).anyMatch(r -> r > 32)) p.text(white, 22, 318, 210, "AVOID SPIKES");
    }
    if (t > 75 && t < 210) {
      double cy = tube.cy + (next.cy - tube.cy) * limit((t - 105) / 60., 0, 1);
      for (int j = 0; j < 90; j++) {
        double a = j * 2.39996, r = 5 + 540 * pow((j * .618 + (t - 75) / 105.) % 1, 3);
        if (t < 110 && r > 45) continue;
        p.line(
            new Color[] {blue, gold, mint, pink}[j % 4],
            400 + r * cos(a),
            cy + r * sin(a),
            400 + 1.025 * r * cos(a),
            cy + 1.025 * r * sin(a));
      }
    }
    if (t >= 146) {
      double z = .025 + .975 * pow((t - 146) / 118., 2);
      int j = next.lane(lane);
      next.draw(p, z, .15 * z, j);
      next.blaster(p, j, z, gold);
    }
    if (t > 110) {
      p.text(blue, 17, 355, 28, "LEVEL " + min(99, wave + 1));
      p.text(gold, 16, 287, 487, "SUPERZAPPER RECHARGE");
    }
  }

  void enemy(Pen p, Body e, Color c, double... coords) {
    double[][] points = new double[coords.length / 2][];
    for (int j = 0; j < points.length; j++)
      points[j] = tube.at(e.x + coords[j * 2], e.y / 222 + coords[j * 2 + 1]);
    tube.path(p, c, points);
  }

  void draw(Pen p) {
    if (flight > 0) {
      drawFlight(p);
      return;
    }
    tube.draw(p, 1, .15, lane);
    drawSpikes(p, 1);
    int[] counts = new int[16];
    for (int j : queued) tube.dot(p, pink, j + .5, .13 - .017 * (counts[j]++ % 6), 1.45);
    for (Body e : enemies)
      switch (e.size) {
        case FLIPPER -> enemy(p, e, pink, .06, -.035, .94, .035, .94, -.035, .06, .035, .06, -.035);
        case TANKER -> enemy(p, e, new Color(0xfd78f4), .08, 0, .5, -.06, .92, 0, .5, .06, .08, 0);
        case SPIKER -> enemy(p, e, mint, .1, -.04, .5, .055, .9, -.04, .1, -.04);
        case FUSEBALL -> tube.dot(p, gold, e.x + .5, e.y / 222, 7);
        case PULSAR -> {
          enemy(p, e, white, .1, 0, .4, .045, .6, -.045, .9, 0);
          if (e.age % 100 > 75)
            tube.path(p, pink, tube.at(e.x + .5, e.y / 222), tube.at(e.x + .5, 1));
        }
      }
    for (Body s : shots) tube.dot(p, gold, s.x + .5, s.y / 222, 3);
    for (Body s : incoming) tube.dot(p, pink, s.x + .5, s.y / 222, 4);
    tube.blaster(p, lane, 1, shield > 0 && tick % 16 < 8 ? white : gold);
    p.text(zap ? gold : blue, 16, 24, 30, zap ? "ZAP READY" : "ZAP SPENT");
    p.text(pink, 16, 624, 30, "INCOMING  " + remaining);
  }
}
