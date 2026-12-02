# Prowl

A predator/prey simulation in Java. Cats hunt mice across a grid that wraps
around at its edges, mice breed and die of old age, and new creatures arrive
over time. One program plays the simulation and prints every round as text; a
second reads that text from a pipe and draws it live in a window.

> **Status: complete.**

## How It Works

The city is a grid whose edges wrap around, so a creature that walks off one
side enters from the other. Every round, each creature first takes a step and
then acts on where everyone landed:

- **Mice** wander, turning at random now and then. Each gives birth to one mouse
  partway through its life, and dies of old age.
- **Cats** move faster and hunt the nearest mouse: they chase it once it is
  close, eat it when they land on its cell, and starve if they go too long
  without a meal.

New mice and cats also arrive at random cells at regular intervals. One seeded
random-number generator makes every choice, so the same arguments always replay
the same run. The numbers behind each rule live with the code that applies them,
in [`Mouse.java`](src/main/java/prowl/Mouse.java),
[`Cat.java`](src/main/java/prowl/Cat.java), and
[`City.java`](src/main/java/prowl/City.java).

At the end of each round the simulator prints one line per creature, such as
`mouse 62 58` or `chasing-cat 43 27`, and then `round 1`.
[`OutputLine.java`](src/main/java/prowl/OutputLine.java) defines that format for
both programs, and the viewer draws each kind of creature in its own color,
which its `--help` lists.

## Repository Structure

```
prowl/
├── src/
│   ├── main/java/prowl/   # the simulation, the simulator, and the viewer
│   └── test/java/prowl/   # tests of the rules and of what each program prints
├── .github/workflows/     # CI: mvn verify on the oldest supported JDK
└── pom.xml
```

## Building and Running

### Requirements

- JDK 17 or newer, and a display for the viewer
- Maven 3.9 or newer

### Build

```sh
mvn package
```

This builds prowl and runs its tests. `mvn verify` also checks the formatting,
and `mvn spotless:apply` fixes it.

### Run

```sh
java -cp target/classes prowl.Simulator MICE CATS ROUNDS [SEED]
```

| Argument | Meaning                                                           |
| -------- | ----------------------------------------------------------------- |
| `MICE`   | How many mice the city starts with                                |
| `CATS`   | How many cats the city starts with                                |
| `ROUNDS` | How many rounds to play                                           |
| `SEED`   | Optional. Decides the run; without it, a fixed default seed does. |

Pipe the simulator into the viewer to watch a run:

```sh
java -cp target/classes prowl.Simulator 10 3 500 | java -cp target/classes prowl.Viewer
```

The viewer plays the rounds as they arrive, keeps the last one on screen, and
exits when its window closes. Both programs explain their arguments, defaults,
and exit statuses with `--help`.

## Author

**Anthony Yalong**

- Email: yalong.anthony123@gmail.com
- GitHub: [@yalongwastaken](https://github.com/yalongwastaken)

## License

MIT. See [LICENSE](LICENSE).
