# Arcade teaching edition
Five simplified Java adaptations for keyboard or mouse. Both renderers use the same models. Open Guide.html for instructions or press F1.

Install a 64-bit JDK 21. Place the two unmodified dependencies in the project root, then run Build.cmd on Windows. It compiles, tests both paths and launches ACM. To switch to Java2D run `java -cp "classes;jna.jar" Arcade`. Use a colon between classpath entries on Linux or macOS.

- [ACM Java Task Force library](https://cs.stanford.edu/people/eroberts/jtf/acm.jar) as acm.jar
- [JNA 5.14](https://repo.maven.apache.org/maven2/net/java/dev/jna/jna/5.14.0/jna-5.14.0.jar) as jna.jar

The repository omits the legacy recordings. To enable sound copy WAV files from the private archive into recovered before building. Windows pinch uses an optional WM_GESTURE adapter. Disable it with -Darcade.noTouch=true if necessary.

Read Game.step, then one game's update and draw methods. Trace Input through one tick, change a rule and compare the seeded Check output. Study View for pointer inversion and AcmPen for graphics. Recovered.java illustrates one isolated translated comparison. The simulations are newly authored.

## Assisted play and Tempest

Press B for Auto Play, C for duration and G for the Tempest level map. See [REFERENCE.md](REFERENCE.md) for source evidence, testing and differences.

Run `java -cp classes AutoCheck` and compare Auto-test.txt. For reduced motion set `-Darcade.reduceMotion=true`. OriginalBrowser.py requires a local original folder, Python 3 and Node.js. It downloads a pinned emulator and verifies file digests on first use.