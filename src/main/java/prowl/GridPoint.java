package prowl;

/**
 * A cell of the city's grid, which wraps around at its edges: moving off one side enters from the
 * opposite side, and distances are measured the shorter way around.
 *
 * @param column counted from 0 at the left edge, below {@link City#WIDTH}
 * @param row counted from 0 at the top edge, below {@link City#HEIGHT}
 * @throws IllegalArgumentException when the cell is off the grid
 */
record GridPoint(int column, int row) {

  GridPoint {
    if (column < 0 || column >= City.WIDTH || row < 0 || row >= City.HEIGHT) {
      throw new IllegalArgumentException(
          String.format("(%d, %d) is off the %d by %d grid", column, row, City.WIDTH, City.HEIGHT));
    }
  }

  /**
   * Returns the cell reached by moving {@code columnOffset} right and {@code rowOffset} down,
   * wrapping.
   */
  GridPoint moveBy(int columnOffset, int rowOffset) {
    return new GridPoint(
        Math.floorMod(column + columnOffset, City.WIDTH),
        Math.floorMod(row + rowOffset, City.HEIGHT));
  }

  /**
   * Returns the Manhattan distance to {@code otherPoint}, each axis measured the shorter way
   * around.
   */
  int measureDistanceTo(GridPoint otherPoint) {
    return measureWrappedAxisDistance(column, otherPoint.column, City.WIDTH)
        + measureWrappedAxisDistance(row, otherPoint.row, City.HEIGHT);
  }

  private static int measureWrappedAxisDistance(
      int fromCoordinate, int toCoordinate, int axisLength) {
    int directDistance = Math.abs(fromCoordinate - toCoordinate);
    return Math.min(directDistance, axisLength - directDistance);
  }
}
