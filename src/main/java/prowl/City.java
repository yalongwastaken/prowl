package prowl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * The grid the creatures live on and the rounds they live through. A new mouse arrives every {@link
 * #ROUNDS_BETWEEN_MOUSE_ARRIVALS} rounds and a new cat every {@link #ROUNDS_BETWEEN_CAT_ARRIVALS},
 * each at a random cell. A new creature, arrival or birth, joins at the end of the round it appears
 * in, after the dead are removed, so it first moves the round after.
 *
 * <p>Every random choice in the simulation draws from the one {@link Random} the city is given, in
 * the order the creatures joined, so a seed decides a whole run.
 */
final class City {

  static final int WIDTH = 80;
  static final int HEIGHT = 80;
  private static final int ROUNDS_BETWEEN_MOUSE_ARRIVALS = 100;
  private static final int ROUNDS_BETWEEN_CAT_ARRIVALS = 25;

  private final Random seededRandom;
  private final List<Creature> creatures = new ArrayList<>();
  private final List<Creature> newcomers = new ArrayList<>();
  private int roundsPlayed;

  /** Places {@code startingMice} mice and then {@code startingCats} cats at random cells. */
  City(int startingMice, int startingCats, Random seededRandom) {
    this.seededRandom = seededRandom;
    for (int placedMice = 0; placedMice < startingMice; placedMice++) {
      queueToJoin(new Mouse(pickRandomCell(), seededRandom));
    }
    for (int placedCats = 0; placedCats < startingCats; placedCats++) {
      queueToJoin(new Cat(pickRandomCell(), seededRandom));
    }
    admitNewcomers();
  }

  /**
   * Places {@code placedCreatures} where they stand, in that order, for a situation set by hand.
   */
  City(List<Creature> placedCreatures, Random seededRandom) {
    this.seededRandom = seededRandom;
    creatures.addAll(placedCreatures);
  }

  /**
   * Plays one round: any arrival due this round is queued, every creature steps, every creature
   * still alive after the steps acts, the dead are removed, and the round's newcomers join. Returns
   * the creatures alive at the end of the round, in the order they joined, as a read-only view the
   * next round changes.
   */
  List<Creature> playRound() {
    roundsPlayed++;
    if (roundsPlayed % ROUNDS_BETWEEN_MOUSE_ARRIVALS == 0) {
      queueToJoin(new Mouse(pickRandomCell(), seededRandom));
    }
    if (roundsPlayed % ROUNDS_BETWEEN_CAT_ARRIVALS == 0) {
      queueToJoin(new Cat(pickRandomCell(), seededRandom));
    }

    for (Creature steppingCreature : creatures) {
      steppingCreature.takeStep(seededRandom);
    }
    List<Creature> actingCreatures =
        creatures.stream().filter(steppedCreature -> !steppedCreature.isDead()).toList();
    for (Creature actingCreature : actingCreatures) {
      actingCreature.takeAction(this);
    }
    creatures.removeIf(Creature::isDead);
    admitNewcomers();
    return Collections.unmodifiableList(creatures);
  }

  /** Queues a newborn mouse in {@code birthCell} to join at the end of the current round. */
  void queueMouseBirth(GridPoint birthCell) {
    queueToJoin(new Mouse(birthCell, seededRandom));
  }

  /**
   * Returns the living mouse nearest {@code fromPosition}, by wrapped distance; on a tie, the one
   * that joined first. Empty when no mouse is alive, so a mouse that died this round, of old age or
   * eaten, is never found again.
   */
  Optional<Mouse> findNearestLivingMouse(GridPoint fromPosition) {
    Mouse nearestMouse = null;
    int nearestDistance = Integer.MAX_VALUE;
    for (Creature candidateCreature : creatures) {
      if (!(candidateCreature instanceof Mouse candidateMouse) || candidateMouse.isDead()) {
        continue;
      }
      int candidateDistance = fromPosition.measureDistanceTo(candidateMouse.getPosition());
      if (candidateDistance < nearestDistance) {
        nearestMouse = candidateMouse;
        nearestDistance = candidateDistance;
      }
    }
    return Optional.ofNullable(nearestMouse);
  }

  private void queueToJoin(Creature joiningCreature) {
    newcomers.add(joiningCreature);
  }

  private GridPoint pickRandomCell() {
    int randomColumn = seededRandom.nextInt(WIDTH);
    int randomRow = seededRandom.nextInt(HEIGHT);
    return new GridPoint(randomColumn, randomRow);
  }

  private void admitNewcomers() {
    creatures.addAll(newcomers);
    newcomers.clear();
  }
}
