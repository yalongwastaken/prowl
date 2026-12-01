package prowl;

import java.util.Random;

/**
 * A cat. It roams the grid, turning at random now and then. Each round it eats the nearest mouse if
 * that mouse shares its cell, and chases the nearest mouse when it is closer than {@link
 * #CHASE_RANGE_CELLS}. A meal lasts {@link #ROUNDS_A_MEAL_LASTS} rounds, and a cat that goes that
 * long without one starves.
 */
final class Cat extends Creature {

  private static final int CELLS_PER_STEP = 2;
  private static final int ROUNDS_A_MEAL_LASTS = 50;
  private static final int CHASE_RANGE_CELLS = 20;
  private static final int TURN_ODDS_FAVORABLE = 5;
  private static final int TURN_ODDS_TOTAL = 100;

  private int roundsUntilStarved = ROUNDS_A_MEAL_LASTS;
  private boolean chasing;

  Cat(GridPoint startingPosition, Random seededRandom) {
    super(startingPosition, CELLS_PER_STEP, seededRandom);
  }

  /** Starves the cat if its last meal ran out; a starving cat still takes this last step. */
  @Override
  void takeStep(Random seededRandom) {
    if (roundsUntilStarved == 0) {
      markDead();
    }
    if (!isDead() && rollOdds(seededRandom, TURN_ODDS_FAVORABLE, TURN_ODDS_TOTAL)) {
      turnRandomly(seededRandom);
    }
    moveOneStep();
  }

  /**
   * Eats or chases the nearest mouse. The nearest may already be dead this round, of old age, and
   * the cat still eats it.
   */
  @Override
  void takeAction(City city) {
    Mouse nearestMouse = city.findNearestMouse(getPosition()).orElse(null);
    if (nearestMouse != null && nearestMouse.getPosition().equals(getPosition())) {
      nearestMouse.markDead();
      roundsUntilStarved = ROUNDS_A_MEAL_LASTS;
    } else {
      roundsUntilStarved--;
    }

    chasing =
        nearestMouse != null
            && nearestMouse.getPosition().measureDistanceTo(getPosition()) < CHASE_RANGE_CELLS;
    if (chasing && !nearestMouse.isDead()) {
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
