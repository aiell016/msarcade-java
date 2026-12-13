import java.io.*;
import java.util.*;
import java.util.zip.*;
import javax.sound.sampled.*;

// The flight follows simulation time even after a pause or a long frame.
final class SamplePlayer {
  final Map<String,byte[]> bank = new HashMap<>();
  final Map<String,Clip> clips = new HashMap<>();
  String error, ambience;
  boolean flying;
  SamplePlayer() {
    try (ZipInputStream zip = new ZipInputStream(getClass().getResourceAsStream("/samples.zip"))) {
      ZipEntry e;
      while ((e = zip.getNextEntry()) != null)
        bank.put(e.getName().replace(".wav",""), zip.readAllBytes());
    } catch (Exception ex) { error = ex.toString(); }
  }
  void reset() {
    clips.values().forEach(c -> { if (c != null) c.close(); });
    clips.clear();
    flying = false;
    ambience = null;
  }
  void stop(String id) {
    Clip c = clips.get(id);
    if (c != null) c.stop();
  }
  void play(String id, boolean loop, double seconds) {
    if (!clips.containsKey(id)) {
      Clip clip = null;
      try (AudioInputStream stream = AudioSystem.getAudioInputStream(
          new ByteArrayInputStream(bank.get(id)))) {
        byte[] pcm = stream.readAllBytes(), data = new byte[pcm.length * 2];
        // Convert unsigned PCM to signed 16-bit, leaving room for overlapping sounds.
        double gain = loop ? .14 : id.equals("TM7") ? .5 : .30;
        for (int n = 0; n < pcm.length; n++) {
          int v = (int)(((pcm[n] & 255) - 128) * 256 * gain);
          data[2*n] = (byte)v;
          data[2*n+1] = (byte)(v >> 8);
        }
        clip = AudioSystem.getClip();
        clip.open(new AudioFormat(11025,16,1,true,false), data, 0, data.length);
      } catch (Exception ex) {
        if (clip != null) clip.close();
        clip = null;
        error = "Audio unavailable: " + ex;
      }
      clips.put(id, clip);
    }
    Clip c = clips.get(id);
    if (c == null) return;
    c.stop();
    c.setFramePosition(Math.min(c.getFrameLength(), (int)(seconds * 11025)));
    if (loop) c.loop(Clip.LOOP_CONTINUOUSLY);
    else c.start();
  }
  void sync(Game g, boolean quiet) {
    if (quiet) {
      for (String id : clips.keySet()) stop(id);
      flying = false;
      ambience = null;
      return;
    }
    int flight = g.lives > 0 && g instanceof Tempest t ? t.flight : 0;
    double offset = (flight - 1) / 60.0;
    Clip c = clips.get("TM7");
    if (flight > 0 && (!flying || c != null &&
        Math.abs(c.getFramePosition()/11025.0 - offset) > .18))
      play("TM7", false, offset);
    if (flight == 0 && flying) stop("TM7");
    flying = flight > 0;
    String next = g.lives <= 0 ? null :
        g instanceof Asteroids a && a.thrust ? "THRUST" :
        g instanceof Centipede ? "CP1" :
        g instanceof Battlezone b ? (b.moving ? "BZ1" : "BZ14") : null;
    if (!Objects.equals(ambience,next)) {
      stop(ambience);
      if (next != null) play(next,true,0);
      ambience = next;
    }
  }
}
