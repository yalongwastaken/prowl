package prowl;

import java.util.Random;

/**
 * A cat. It roams the grid, turning at random now and then, and sees only living mice. Each round
 * it eats the nearest one if it shares the cat's cell, which is the cat's whole action that round;
 * otherwise it chases the nearest one when it is closer than {@link #CHASE_RANGE_CELLS}. A meal
 * lasts {@link #ROUNDS_A_MEAL_LASTS} rounds, and a cat that goes that long without one starves.
 */
final class Cat extends Creature {

  static final int CELLS_PER_STEP = 2;
  static final int ROUNDS_A_MEAL_LASTS = 50;
  private static final int CHASE_RANGE_CELLS = 20;
  private static final int TURN_ODDS_FAVORABLE = 5;
  private static final int TURN_ODDS_TOTAL = 100;

  private int roundsUntilStarved = ROUNDS_A_MEAL_LASTS;
  private boolean chasing;

  Cat(GridPoint startingPosition, Random seededRandom) {
    super(startingPosition, CELLS_PER_STEP, seededRandom);
  }

  /** Starves the cat if its last meal ran out. */
  @Override
  void takeStep(Random seededRandom) {
    if (roundsUntilStarved == 0) {
      markDead();
      return;
    }
    if (rollOdds(seededRandom, TURN_ODDS_FAVORABLE, TURN_ODDS_TOTAL)) {
      turnRandomly(seededRandom);
    }
    moveOneStep();
  }

  /**
   * Eats the nearest living mouse if it shares the cat's cell, which is the cat's whole action that
   * round; otherwise goes hungrier, and chases the nearest living mouse if it is close enough.
   */
  @Override
  void takeAction(City city) {
    Mouse nearestMouse = city.findNearestLivingMouse(getPosition()).orElse(null);
    if (nearestMouse != null && nearestMouse.getPosition().equals(getPosition())) {
      nearestMouse.markDead();
      roundsUntilStarved = ROUNDS_A_MEAL_LASTS;
      chasing = false;
      return;
    }
    roundsUntilStarved--;
    chasing =
        nearestMouse != null
            && nearestMouse.getPosition().measureDistanceTo(getPosition()) < CHASE_RANGE_CELLS;
    if (chasing) {
      turnTo(chooseHeadingToward(nearestMouse.getPosition()));
    }
  }

  @Override
  CreatureKind getDisplayKind() {
    return chasing ? CreatureKind.CHASING_CAT : CreatureKind.CAT;
  }

  /**
   * Returns the heading that closes the larger of the row and column gaps to {@code
   * targetPosition}, the column gap on a tie. The gaps are measured across the grid without
   * wrapping, so a mouse just across an edge is chased the long way round.
   */
  private Direction chooseHeadingToward(GridPoint targetPosition) {
    GridPoint catPosition = getPosition();
    int columnGap = Math.abs(catPosition.column() - targetPosition.column());
    int rowGap = Math.abs(catPosition.row() - targetPosition.row());
    if (rowGap > columnGap) {
      return targetPosition.row() > catPosition.row() ? Direction.SOUTH : Direction.NORTH;
    }
    return targetPosition.column() < catPosition.column() ? Direction.WEST : Direction.EAST;
  }
}
