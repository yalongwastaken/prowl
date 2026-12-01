package prowl;

import java.util.Random;

/**
 * A mouse. It wanders, turning at random now and then, gives birth to one mouse in its cell after
 * {@link #ROUNDS_BEFORE_BIRTH} rounds, and dies of old age once it has lived {@link
 * #LIFESPAN_ROUNDS}.
 */
final class Mouse extends Creature {

  private static final int CELLS_PER_STEP = 1;
  private static final int LIFESPAN_ROUNDS = 22;
  private static final int ROUNDS_BEFORE_BIRTH = 20;
  private static final int TURN_ODDS_FAVORABLE = 2;
  private static final int TURN_ODDS_TOTAL = 10;

  private int roundsLeftToLive = LIFESPAN_ROUNDS;
  private int roundsUntilBirth = ROUNDS_BEFORE_BIRTH;

  Mouse(GridPoint startingPosition, Random seededRandom) {
    super(startingPosition, CELLS_PER_STEP, seededRandom);
  }

  @Override
  void takeStep(Random seededRandom) {
    if (roundsLeftToLive == 0) {
      markDead();
      return;
    }
    roundsLeftToLive--;
    if (rollOdds(seededRandom, TURN_ODDS_FAVORABLE, TURN_ODDS_TOTAL)) {
      turnRandomly(seededRandom);
    }
    moveOneStep();
  }

  @Override
  void takeAction(City city) {
    roundsUntilBirth--;
    if (roundsUntilBirth == 0) {
      city.queueMouseBirth(getPosition());
    }
  }

  @Override
  CreatureKind getDisplayKind() {
    return CreatureKind.MOUSE;
  }
}
