import com.sun.jna.*;
import java.awt.*;
import javax.swing.*;

// Optional Windows x64 bridge. All game and camera operations stay on Swing's event thread.
class Touch {
  interface Proc extends Callback {
    long call(Pointer hwnd, int msg, long wp, long lp);
  }

  interface User extends Library {
    Pointer GetWindowLongPtrW(Pointer hwnd, int index);

    Pointer SetWindowLongPtrW(Pointer hwnd, int index, Proc proc);

    long CallWindowProcW(Pointer old, Pointer hwnd, int message, long wp, long lp);

    int GetGestureInfo(Pointer handle, Pointer info);

    int CloseGestureInfoHandle(Pointer handle);

    int SetGestureConfig(Pointer hwnd, int reserved, int count, Pointer config, int size);

    int ScreenToClient(Pointer hwnd, Pointer point);

    int GetClientRect(Pointer hwnd, Pointer rect);
  }

  static final User api = Native.load("user32", User.class);
  static Proc callback;
  static volatile Pointer previous;
  static long last;

  static boolean install(JFrame frame, Arcade panel) {
    if (Native.POINTER_SIZE != 8) return false;
    Pointer hwnd = Native.getComponentPointer(frame);
    Memory config = new Memory(12);
    config.clear();
    config.setInt(0, 3);
    config.setInt(4, 1);
    if (api.SetGestureConfig(hwnd, 0, 1, config, 12) == 0) return false;
    callback =
        (window, msg, wp, lp) -> {
          if (msg == 0x119) {
            Pointer handle = new Pointer(lp);
            Memory info = new Memory(56);
            info.setInt(0, 56);
            if (api.GetGestureInfo(handle, info) != 0 && info.getInt(8) == 3) {
              long distance = info.getLong(40);
              int flags = info.getInt(4);
              double ratio =
                  (flags & 1) != 0 || last == 0 || distance == 0 ? 1 : (double) distance / last;
              last = (flags & 4) != 0 ? 0 : distance;
              Memory point = new Memory(8), rect = new Memory(16);
              point.setInt(0, info.getShort(24));
              point.setInt(4, info.getShort(26));
              api.ScreenToClient(window, point);
              api.GetClientRect(window, rect);
              double x = (double) point.getInt(0) / Math.max(1, rect.getInt(8));
              double y = (double) point.getInt(4) / Math.max(1, rect.getInt(12));
              api.CloseGestureInfoHandle(handle);
              SwingUtilities.invokeLater(
                  () -> {
                    Container root = frame.getContentPane();
                    panel.input.mouse = false;
                    panel.input.pressed.remove(-1);
                    panel.zoom(
                        ratio,
                        x * root.getWidth() - panel.getX(),
                        y * root.getHeight() - panel.getY());
                  });
              return 0;
            }
          }
          return api.CallWindowProcW(previous, window, msg, wp, lp);
        };
    previous = api.GetWindowLongPtrW(hwnd, -4);
    if (previous == null) return false;
    previous = api.SetWindowLongPtrW(hwnd, -4, callback);
    return previous != null;
  }
}
