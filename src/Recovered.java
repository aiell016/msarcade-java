// Hand translation of ASTEROID.EXE, NE segment 4, 0466h through 049Bh.
// The first operand is sign extended by CWD, the other zero extended by XOR DX,DX.
// Names are descriptive. The purpose of the surrounding records is unknown.
class Recovered {
  static boolean wordMatches(short stackWord, short recordWord) {
    return stackWord == Short.toUnsignedInt(recordWord);
  }
}
