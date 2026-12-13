public class RunCheck {
  public static void main(String[] args) {
    Arcade a = new Arcade();
    a.setSize(800,500);
    a.sound.setSelected(false);
    for (int i = 0; i < 5; i++) {
      a.reset(i);
      a.game.score = 120;
      a.automate();
      a.game.score += 80;
      a.automate();
      assert !a.automatic && a.assisted && a.manualScore == 120;
      a.automate();
      assert a.manualScore == 120;
    }
    Tempest t = (Tempest)a.game;
    t.start(98); t.flight = 264;
    a.time = .02; a.frame();
    assert a.automatic && !a.paused && t.wave == 99;
    t.flight = 264;
    a.time = .02; a.frame();
    assert a.paused && a.cleared == 99 && !a.automatic;
    a.automate(); assert !a.automatic;
    a.toggle(); assert a.game.wave == 1 && !a.assisted && !a.paused;
  }
}
