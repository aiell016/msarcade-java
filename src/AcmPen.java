import acm.graphics.*;
import java.awt.*;

// Rebuild the display list in one batch. GCanvas paints in insertion order.
class AcmPen extends Pen {
  final GCanvas canvas = new GCanvas();

  AcmPen() {
    canvas.setBackground(Game.ink);
    canvas.setAutoRepaintFlag(false);
  }

  void line(Color c, double x, double y, double a, double b) {
    GLine line = new GLine(x, y, a, b);
    line.setColor(c);
    canvas.add(line);
  }

  void circle(Color c, double x, double y, double r, boolean filled) {
    GOval oval = new GOval(x - r, y - r, 2 * r, 2 * r);
    oval.setColor(c);
    oval.setFilled(filled);
    canvas.add(oval);
  }

  void box(Color c, double x, double y, double w, double h) {
    GRect rect = new GRect(x, y, w, h);
    rect.setColor(c);
    rect.setFilled(true);
    canvas.add(rect);
  }

  void text(Color c, int size, double x, double y, String s) {
    GLabel label = new GLabel(s, x, y);
    label.setFont(new Font("SansSerif", Font.BOLD, size));
    label.setColor(c);
    canvas.add(label);
  }

  void paint(Graphics2D g, Game game) {
    canvas.removeAll();
    game.draw(this);
    for (int j = 0; j < canvas.getElementCount(); j++) {
      GObject obj = canvas.getElement(j);
      g.setColor(obj.getColor());
      obj.paint(g);
    }
  }
}
