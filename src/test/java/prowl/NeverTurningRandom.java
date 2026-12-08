package prowl;

import java.io.Serial;
import java.util.Random;

/**
 * A {@link Random} that always draws the largest value it may, so a test knows where everything
 * goes: every creature starts heading west and never turns at random, and every arrival lands in
 * the grid's last cell.
 */
final class NeverTurningRandom extends Random {

  @Serial private static final long serialVersionUID = 1;

  @Override
  public int nextInt(int bound) {
    return bound - 1;
  }
}
