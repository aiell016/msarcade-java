import java.awt.*;
import java.awt.geom.*;

// The two backends implement the same primitives. Coordinates are in game units.
abstract class Pen {
  double scale, left, top;

  abstract void line(Color c, double x, double y, double a, double b);

  abstract void circle(Color c, double x, double y, double radius, boolean filled);

  abstract void box(Color c, double x, double y, double w, double h);

  abstract void text(Color c, int size, double x, double y, String s);

  void path(Color c, double... points) {
    for (int i = 2; i < points.length; i += 2)
      line(c, points[i - 2], points[i - 1], points[i], points[i + 1]);
  }

  void ship(Color c, double x, double y, double angle) {
    double u = Math.cos(angle), v = Math.sin(angle);
    path(
        c,
        x + 17 * u,
        y + 17 * v,
        x - 11 * u + 10 * v,
        y - 11 * v - 10 * u,
        x - 6 * u,
        y - 6 * v,
        x - 11 * u - 10 * v,
        y - 11 * v + 10 * u,
        x + 17 * u,
        y + 17 * v);
  }
}

class SwingPen extends Pen {
  Graphics2D g;

  SwingPen(Graphics2D g) {
    this.g = g;
    g.setStroke(new BasicStroke(1.8f));
  }

  void line(Color c, double x, double y, double a, double b) {
    g.setColor(c);
    g.draw(new Line2D.Double(x, y, a, b));
  }

  void circle(Color c, double x, double y, double r, boolean fill) {
    g.setColor(c);
    Shape s = new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r);
    if (fill) g.fill(s);
    else g.draw(s);
  }

  void box(Color c, double x, double y, double w, double h) {
    g.setColor(c);
    g.fill(new Rectangle2D.Double(x, y, w, h));
  }

  void text(Color c, int size, double x, double y, String s) {
    g.setColor(c);
    g.setFont(new Font("SansSerif", Font.BOLD, size));
    g.drawString(s, (float) x, (float) y);
  }
}
