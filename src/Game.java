import static java.awt.event.KeyEvent.*;

import java.awt.*;
import java.util.*;

// Logical playfield is 800 x 500. One update represents 1/60 second.
abstract class Game {
  static final Color ink = new Color(0x091322),
      white = new Color(0xe9f5ff),
      mint = new Color(0x53f5c7),
      pink = new Color(0xff6584),
      gold = new Color(0xffcf67),
      blue = new Color(0x6eaaff),
      grid = new Color(0x28436a);
  Random rng = new Random();
  int score, wave = 1, lives = 3, tick, shield = 100, cooldown;
  boolean shot, impact;
  final Set<String> cues = new LinkedHashSet<>();

  abstract void update(Input i);

  abstract void draw(Pen p);

  void step(Input i) {
    cues.clear();
    shot = impact = false;
    if (lives <= 0) return;
    tick++;
    if (shield > 0) shield--;
    if (cooldown > 0) cooldown--;
    update(i);
  }

  static final String[] fire = {"PFIRE","BZ4","CP2","MC7","TM4"}, loss = {"LEXPLODE","BZ5","CP3","MC4","TM3"};
  void collectCues(int index, int before, int previousWave) {
    if (shot) cues.add(fire[index]);
    if (lives < before) cues.add(loss[index]);
    if (index == 0 && tick % 36 == 0) cues.add(tick % 72 == 0 ? "BEAT1" : "BEAT2");
    if (index == 3 && wave > previousWave) cues.add("MC8");
    if (index == 4 && lives == 0) cues.add("TM8");
    if (index == 3 && lives == 0) cues.add("MC11");
  }

  boolean shoot(boolean wanted, int delay) {
    if (!wanted || cooldown > 0) return false;
    cooldown = delay;
    shot = true;
    return true;
  }

  void damage() {
    if (shield == 0) {
      lives--;
      shield = 130;
      impact = true;
    }
  }

  Color player() {
    return shield > 0 && shield % 16 < 8 ? blue : mint;
  }

  void award(int points) {
    score += points;
    impact = true;
  }

  static double limit(double x, double min, double max) {
    return Math.max(min, Math.min(max, x));
  }
}

class Input {
  Set<Integer> keys = new HashSet<>(), pressed = new HashSet<>();
  double x = 400, y = 450;
  boolean mouse, moved;

  boolean down(int key) {
    return keys.contains(key) || pressed.contains(key);
  }

  boolean fire() {
    return mouse || down(VK_SPACE) || down(-1);
  }

  int turn() {
    return (down(VK_RIGHT) ? 1 : 0) - (down(VK_LEFT) ? 1 : 0);
  }

  void finish() {
    pressed.clear();
    moved = false;
  }

  void clear() {
    keys.clear();
    mouse = false;
    finish();
  }
}

class Body {
  double x, y, dx, dy;
  int size, age;
  boolean targeted;

  Body(double x, double y, double dx, double dy, int size) {
    this.x = x;
    this.y = y;
    this.dx = dx;
    this.dy = dy;
    this.size = size;
  }

  void move() {
    x += dx;
    y += dy;
    age++;
  }

  double distance(double a, double b) {
    return Math.hypot(x - a, y - b);
  }
}
