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

  abstract void update(Input i);

  abstract void draw(Pen p);

  void step(Input i) {
    shot = impact = false;
    if (lives <= 0) return;
    tick++;
    if (shield > 0) shield--;
    if (cooldown > 0) cooldown--;
    update(i);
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
