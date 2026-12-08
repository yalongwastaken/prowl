package prowl;

import java.util.Random;

/**
 * A creature living in the city. Each round the city calls {@link #takeStep} on every creature and
 * then {@link #takeAction} on every creature still alive, so each action sees where everyone moved,
 * and then removes the dead. A creature that dies in its step, of old age or hunger, takes no
 * action that round; one eaten during the actions still takes its own, so what it does that round
 * does not depend on whether it acts before or after the cat that eats it.
 */
abstract sealed class Creature permits Mouse, Cat {

  private final int cellsPerStep;
  private GridPoint position;
  private Direction heading;
  private boolean dead;

  /** Places the creature at {@code startingPosition}, heading in a random direction. */
  Creature(GridPoint startingPosition, int cellsPerStep, Random seededRandom) {
    this.position = startingPosition;
    this.cellsPerStep = cellsPerStep;
    this.heading = Direction.pickRandomly(seededRandom);
  }

  /**
   * Ages the creature by a round and moves it, the first thing it does each round, drawing any
   * random choice from {@code seededRandom}.
   */
  abstract void takeStep(Random seededRandom);

  /**
   * Acts on where everyone in {@code city} is after the round's steps, the second thing it does.
   */
  abstract void takeAction(City city);

  /** Returns what the creature is, as the simulator prints it. */
  abstract CreatureKind getDisplayKind();

  GridPoint getPosition() {
    return position;
  }

  boolean isDead() {
    return dead;
  }

  /** Marks the creature dead, so the city removes it at the end of the round. */
  void markDead() {
    dead = true;
  }

  /** Moves {@code cellsPerStep} cells in the current heading, wrapping at the grid's edges. */
  void moveOneStep() {
    position = position.moveBy(cellsPerStep * heading.columnStep, cellsPerStep * heading.rowStep);
  }

  void turnTo(Direction newHeading) {
    heading = newHeading;
  }

  void turnRandomly(Random seededRandom) {
    heading = Direction.pickRandomly(seededRandom);
  }

  /** Returns true with probability {@code favorableOutcomes} in {@code totalOutcomes}. */
  static boolean rollOdds(Random seededRandom, int favorableOutcomes, int totalOutcomes) {
    return seededRandom.nextInt(totalOutcomes) < favorableOutcomes;
  }
}
