package prowl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Situations set up by hand, each where a rule once went wrong. Every creature heads west and never
 * turns, so each moves west at its own speed every round.
 */
class RulesTest {

  private final Random neverTurningRandom = new NeverTurningRandom();

  @Test
  void starvingCatEatsNothingInTheRoundItStarves() {
    Cat hungryCat = new Cat(new GridPoint(40, 40), neverTurningRandom);
    City city = new City(List.of(hungryCat), neverTurningRandom);
    for (int playedRounds = 0; playedRounds < Cat.ROUNDS_A_MEAL_LASTS - 1; playedRounds++) {
      city.playRound();
    }
    // two mice join after the next round, and in the round after that, the one the cat starves
    // in, their steps west land one where the cat stands and one where a last step would take it,
    // so a starving cat that ate would eat one of them whether it took that step or not
    GridPoint catCell = hungryCat.getPosition().moveBy(-Cat.CELLS_PER_STEP, 0);
    GridPoint lastStepCell = catCell.moveBy(-Cat.CELLS_PER_STEP, 0);
    city.queueMouseBirth(catCell.moveBy(Mouse.CELLS_PER_STEP, 0));
    city.queueMouseBirth(lastStepCell.moveBy(Mouse.CELLS_PER_STEP, 0));
    city.playRound();

    List<Creature> survivors = city.playRound();

    long survivingMice = survivors.stream().filter(Mouse.class::isInstance).count();
    assertTrue(survivingMice == 2, survivingMice + " of the 2 mice survived the starving cat");
  }

  @Test
  void twoCatsLandingOnTwoMiceEatBoth() {
    // the mice step one cell west and the cats two, so all four meet on one cell
    Mouse firstMouse = new Mouse(new GridPoint(40, 40), neverTurningRandom);
    Mouse secondMouse = new Mouse(new GridPoint(40, 40), neverTurningRandom);
    Cat firstCat = new Cat(new GridPoint(41, 40), neverTurningRandom);
    Cat secondCat = new Cat(new GridPoint(41, 40), neverTurningRandom);
    City city = new City(List.of(firstMouse, secondMouse, firstCat, secondCat), neverTurningRandom);

    List<Creature> survivors = city.playRound();

    assertTrue(survivors.stream().noneMatch(Mouse.class::isInstance));
  }

  @Test
  void catIsNoLongerShownChasingTheMouseItAte() {
    // the cat closes one cell a round on the mouse ahead of it, so it chases in the first round
    // and eats in the second
    Mouse onlyMouse = new Mouse(new GridPoint(40, 40), neverTurningRandom);
    Cat hungryCat = new Cat(new GridPoint(42, 40), neverTurningRandom);
    City city = new City(List.of(onlyMouse, hungryCat), neverTurningRandom);

    city.playRound();
    assertEquals(CreatureKind.CHASING_CAT, hungryCat.getDisplayKind());
    city.playRound();

    assertTrue(onlyMouse.isDead());
    assertEquals(CreatureKind.CAT, hungryCat.getDisplayKind());
  }

  @Test
  void catChasesAMouseAcrossTheEdgeTheShortWay() {
    // the mouse is just past the right edge, a few cells east of the cat the short way round and
    // most of the grid west of it the long way
    Mouse edgeMouse = new Mouse(new GridPoint(1, 40), neverTurningRandom);
    Cat chasingCat = new Cat(new GridPoint(City.WIDTH - 2, 40), neverTurningRandom);
    City city = new City(List.of(edgeMouse, chasingCat), neverTurningRandom);

    city.playRound();
    int distanceWhenTheChaseStarts =
        chasingCat.getPosition().measureDistanceTo(edgeMouse.getPosition());
    city.playRound();
    int distanceAfterOneChasingStep =
        chasingCat.getPosition().measureDistanceTo(edgeMouse.getPosition());

    assertTrue(distanceAfterOneChasingStep < distanceWhenTheChaseStarts);
  }
}
