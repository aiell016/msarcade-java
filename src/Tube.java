import static java.lang.Math.*;

import java.awt.Color;

// Default Microsoft Arcade geometry. The score chooses the last tube.
class Tube {
  static Color[] colors = {
    new Color(0x567dff),
    new Color(0xff5664),
    new Color(0xffdf55),
    new Color(0x45e6ed),
    null,
    new Color(0x42ec84)
  };
  int n, id;
  double cy, scale = Double.POSITIVE_INFINITY;
  Color color;

  Tube(int level, int score) {
    id = level == 99 ? Math.floorMod(score, 16) : (level - 1) % 16;
    color = colors[((level - 1) % 96) / 16];
    n = Rails.closed[id] ? 16 : 15;
    cy = 500 * Rails.center[id];
    for (double[] point : Rails.points[id]) {
      scale =
          min(scale, min(350 / abs(point[0]), (point[1] < 0 ? cy - 47 : 477 - cy) / abs(point[1])));
    }
  }

  int lane(int j) {
    return n == 16 ? (j + 16) % 16 : max(0, min(14, j));
  }

  int direction(int a, int b) {
    int diff = b - a;
    if (n == 16 && abs(diff) > 8) diff -= Integer.signum(diff) * 16;
    return Integer.signum(diff);
  }

  double[] at(double lane, double r) {
    int j = (int) lane;
    double f = lane - j;
    double[] a = Rails.points[id][j % 16], b = Rails.points[id][(j + 1) % 16];
    return new double[] {
      400 + (a[0] + f * (b[0] - a[0])) * scale * r, cy + (a[1] + f * (b[1] - a[1])) * scale * r
    };
  }

  void path(Pen p, Color c, double[]... points) {
    for (int j = 1; j < points.length; j++)
      p.line(c, points[j - 1][0], points[j - 1][1], points[j][0], points[j][1]);
  }

  void dot(Pen p, Color c, double lane, double r, double size) {
    double[] a = at(lane, r);
    p.circle(c, a[0], a[1], size, true);
  }

  void draw(Pen p, double near, double far, int lane) {
    for (int j = 0; j < 16; j++) {
      Color c = j == lane || j == (lane + 1) % 16 ? Game.gold : color;
      if (c != null) path(p, c, at(j, near), at(j, far));
      if (j < n && color != null)
        for (double r : new double[] {near, far}) path(p, color, at(j, r), at(j + 1, r));
    }
  }

  void blaster(Pen p, int lane, double r, Color c) {
    double[] a = at(lane, r), b = at(lane + 1, r), m = at(lane + .5, r);
    double dx = b[0] - a[0], dy = b[1] - a[1], s = 16 * r / max(.001, hypot(dx, dy));
    if (dy * (m[0] - 400) - dx * (m[1] - cy) < 0) s = -s;
    path(
        p,
        c,
        a,
        new double[] {m[0] + dy * s, m[1] - dx * s},
        b,
        new double[] {m[0] + dy * s * .42, m[1] - dx * s * .42},
        a);
  }
}
