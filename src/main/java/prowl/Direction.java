package prowl;

import java.util.Random;

/** A direction a creature can head in, where north is toward row 0. */
enum Direction {
  NORTH(0, -1),
  EAST(1, 0),
  SOUTH(0, 1),
  WEST(-1, 0);

  final int columnStep;
  final int rowStep;

  Direction(int columnStep, int rowStep) {
    this.columnStep = columnStep;
    this.rowStep = rowStep;
  }

  /** Returns one of the four directions, each equally likely. */
  static Direction pickRandomly(Random seededRandom) {
    Direction[] allDirections = values();
    return allDirections[seededRandom.nextInt(allDirections.length)];
  }
}
