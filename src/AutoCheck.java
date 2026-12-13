import java.util.Arrays;

class AutoCheck {
  public static void main(String[] args) {
    for (int j = 0; j < 5; j++) {
      int longest = 0;
      for (int seed = 1; seed <= 40; seed++) {
        Game g = Arcade.create(j);
        g.rng.setSeed(seed);
        Input i = new Input();
        for (int n = 0; n < seed * 6; n++) g.step(i);
        if (g instanceof MissileCommand m) {
          Arrays.fill(m.ammo, 0);
          Arrays.fill(m.lost, true);
          m.lost[0] = false;
        }
        g.lives = 1;
        g.shield = 0;
        for (int w = 1; w <= 4; w++) {
          int start = g.tick;
          while (g.wave == w && g.lives > 0 && g.tick - start < 20000) AutoPlay.step(g);
          if (g.lives != 1 || g.wave != w + 1) throw new AssertionError();
          longest = Math.max(longest, g.tick - start);
        }
      }
      System.out.println(
          Arcade.create(j).getClass().getSimpleName() + " 160 waves cleared, longest " + longest);
    }
    Tempest t = new Tempest();
    t.rng.setSeed(23);
    for (int k = 1; k <= 101; k++) {
      int before = t.tick;
      while (t.landings < k && t.tick - before < 20000) AutoPlay.step(t);
      if (t.wave != Math.min(99, k + 1) || t.landings != k || t.lives != 3)
        throw new AssertionError();
      System.out.println(k + " " + t.tick + " " + t.score);
    }
    System.out.println("Tempest 99 levels and two repeated landings passed");
  }
}
