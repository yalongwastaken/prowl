package prowl;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * What one of prowl's programs did when run in its own Java process, the way a user runs it: its
 * exit status and everything it wrote to each stream.
 */
record ProgramRun(int exitStatus, String standardOutput, String standardError) {

  /**
   * Runs {@code mainClass} with {@code arguments}, feeding it {@code standardInput}, and waits for
   * it to exit. Its streams go through files in {@code workDirectory}, so a long run cannot fill a
   * pipe and stall.
   */
  static ProgramRun runProgram(
      Path workDirectory, Class<?> mainClass, String standardInput, String... arguments)
      throws IOException, InterruptedException, URISyntaxException {
    Path inputFile = Files.writeString(workDirectory.resolve("input.txt"), standardInput);
    Path outputFile = workDirectory.resolve("output.txt");
    Path errorFile = workDirectory.resolve("error.txt");
    Process runningProgram =
        new ProcessBuilder(buildJavaCommand(mainClass, arguments))
            .redirectInput(inputFile.toFile())
            .redirectOutput(outputFile.toFile())
            .redirectError(errorFile.toFile())
            .start();
    int exitStatus = runningProgram.waitFor();
    return new ProgramRun(
        exitStatus,
        Files.readString(outputFile, StandardCharsets.UTF_8),
        Files.readString(errorFile, StandardCharsets.UTF_8));
  }

  /**
   * Returns the command that runs {@code mainClass} with {@code arguments} in a new Java process,
   * from the classes the build compiled, headless so it runs where there is no display.
   */
  static List<String> buildJavaCommand(Class<?> mainClass, String... arguments)
      throws URISyntaxException {
    Path classesDirectory =
        Path.of(mainClass.getProtectionDomain().getCodeSource().getLocation().toURI());
    List<String> programCommand = new ArrayList<>();
    programCommand.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
    programCommand.add("-Djava.awt.headless=true");
    programCommand.add("-cp");
    programCommand.add(classesDirectory.toString());
    programCommand.add(mainClass.getName());
    programCommand.addAll(List.of(arguments));
    return programCommand;
  }
}
