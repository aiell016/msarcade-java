import java.awt.*;
import javax.swing.*;

class Help {
  static String[][] pages = {
    {
      "Asteroids",
      "Break every rock to advance. Large and medium rocks split in two. You coast after releasing"
          + " thrust and wrap around the screen edges. A jump can land you in danger.",
      "Left / Right turn. Up thrusts. Space or left click fires. Shift jumps to a random spot.",
      "Large rocks score 20, medium 50, small 100. Rock collisions cost a life."
    },
    {
      "Battlezone",
      "Steer toward the red radar dot. Straight ahead is at the top. Lead the moving tank with the"
          + " center sight. Move out of the path of incoming fire.",
      "Up / Down drive forward or reverse. Left / Right turn. Space or left click fires.",
      "Each tank scores 1,000. Four kills advance a wave. Enemy shots and collisions cost a life."
    },
    {
      "Centipede",
      "Clear every segment to advance. Bugs turn and descend at mushrooms and walls. Destroyed"
          + " segments leave mushrooms. Dodge bugs in the lower band.",
      "Arrow keys or mouse move. Space or left click fires. Hold to keep firing.",
      "The gold segment scores 100, others 10. Clearing a mushroom takes three hits and scores 1."
          + " Contact costs a life."
    },
    {
      "Missile Command",
      "Defend six cities. Aim ahead of a descending trail so it enters an expanding blast."
          + " Explosions can chain. Each base has ten shots per wave. Losing all cities ends play.",
      "Arrows or mouse aim. Space or click fires the nearest stocked base. A, S and D fire the"
          + " left, center and right bases. The center shot is faster.",
      "Each interception scores 25. At wave end, each surviving city adds 100 and unused shot adds"
          + " 5. Multiply all awards by the wave number."
    },
    {
      "Tempest",
      "Dots mark incoming enemies. Shoot tankers and their flippers, dodge enemy shots and pulsing"
          + " lanes, and fire to shorten green spikes. Steer clear of spikes during the descent."
          + " Open tubes stop at the ends. Level 99 repeats. G opens the map. Through level 99"
          + " stops after one clear of 99.",
      "Left / Right rotate. Point the mouse toward a lane. Hold Z or left click to fire. Space"
          + " clears active enemies once per wave.",
      "Flippers score 150, tankers 100, spikers 50, fuseballs 250 and pulsars 200. Spike hits score"
          + " 2. The zapper scores 100 per enemy. Contact at the rim costs a life."
    }
  };
  static String common =
      "Auto Play (B) takes over the current run. Finish wave pauses at the next wave. Continuous"
          + " keeps going. C switches duration. Take Control (B) returns to manual play. Assisted"
          + " runs protect lives and add emergency city defense. Restart clears the assisted score"
          + " label. 1-5 select games in menu order and reset the run. Enter, P, Esc or F3 starts,"
          + " pauses or resumes. R or F2 restarts immediately. M toggles sound. F1 opens help."
          + " Enter closes help and leaves play paused.\n\n"
          + "+ / - or wheel zooms from 50% to 400%. 0 or Fit restores the full board. I J K L move"
          + " the view up, left, down and right. Right-drag pans. Pinch depends on Windows gesture"
          + " support.\n\n"
          + "Three lives per run except in Missile Command. Blue flashes indicate temporary"
          + " protection. After game over, press Enter to replay.";

  static void show(Arcade panel) {
    panel.paused = true;
    panel.input.clear();
    String[] page = pages[panel.index];
    JTextArea text =
        new JTextArea(
            "OBJECTIVE\n"
                + page[1]
                + "\n\nGAME CONTROLS\n"
                + page[2]
                + "\n\nSCORING\n"
                + page[3]
                + "\n\nALL GAMES\n"
                + common);
    text.setLineWrap(true);
    text.setWrapStyleWord(true);
    text.setEditable(false);
    text.setFont(new Font("SansSerif", Font.PLAIN, 17));
    text.setMargin(new Insets(16, 18, 16, 18));
    text.setCaretPosition(0);
    JScrollPane scroll = new JScrollPane(text);
    Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    scroll.setPreferredSize(
        new Dimension(Math.min(680, screen.width - 90), Math.min(600, screen.height - 160)));
    text.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "closeHelp");
    text.getActionMap()
        .put(
            "closeHelp",
            new AbstractAction() {
              public void actionPerformed(java.awt.event.ActionEvent event) {
                SwingUtilities.getWindowAncestor(text).dispose();
              }
            });
    JOptionPane.showMessageDialog(
        panel, scroll, page[0] + "  /  How to play", JOptionPane.PLAIN_MESSAGE);
    panel.requestFocusInWindow();
  }
}
