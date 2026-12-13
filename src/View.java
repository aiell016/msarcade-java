// The camera uses Swing logical pixels. Java applies the monitor DPI transform afterward.
class View {
  double zoom = 1, cx = 400, cy = 250, w = 800, h = 500;

  double scale() {
    return Math.min(w / 800, h / 500) * zoom;
  }

  double worldX(double x) {
    return cx + (x - w / 2) / scale();
  }

  double worldY(double y) {
    return cy + (y - h / 2) / scale();
  }

  void resize(double width, double height) {
    w = Math.max(1, width);
    h = Math.max(1, height);
    bound();
  }

  void bound() {
    double a = Math.min(400, w / (2 * scale())), b = Math.min(250, h / (2 * scale()));
    cx = Game.limit(cx, a, 800 - a);
    cy = Game.limit(cy, b, 500 - b);
  }

  // Keep the world point below the gesture stationary unless we reach an edge.
  void change(double factor, double x, double y) {
    if (!Double.isFinite(factor) || factor <= 0) return;
    double a = worldX(x), b = worldY(y);
    zoom = Game.limit(zoom * factor, .5, 4);
    cx += a - worldX(x);
    cy += b - worldY(y);
    bound();
  }

  void pan(double dx, double dy) {
    cx -= dx / scale();
    cy -= dy / scale();
    bound();
  }

  void fit() {
    zoom = 1;
    cx = 400;
    cy = 250;
  }
}
