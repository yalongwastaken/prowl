package prowl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ViewerTest {

  @TempDir Path workDirectory;

  @Test
  void helpWritesOnlyToStandardOutputAndExitsZero() throws Exception {
    ProgramRun helpRun = runViewer("", "--help");

    assertEquals(0, helpRun.exitStatus());
    assertTrue(helpRun.standardOutput().startsWith("Usage:"));
    assertEquals("", helpRun.standardError());
  }

  @Test
  void lineTheSimulatorWouldNotPrintIsNamedAndExitsTwo() throws Exception {
    ProgramRun viewerRun = runViewer("mouse 3 4\nmouse 03 4\n");

    assertEquals(2, viewerRun.exitStatus());
    assertEquals("", viewerRun.standardOutput());
    assertTrue(viewerRun.standardError().contains("line 2"));
    assertTrue(viewerRun.standardError().contains("\"mouse 03 4\""));
  }

  @Test
  void argumentOtherThanHelpIsNamedAndExitsTwo() throws Exception {
    ProgramRun viewerRun = runViewer("", "run.txt");

    assertEquals(2, viewerRun.exitStatus());
    assertEquals("", viewerRun.standardOutput());
    assertTrue(viewerRun.standardError().contains("\"run.txt\""));
  }

  @Test
  void roundWithNoDisplayToDrawOnIsNamedAndExitsThree() throws Exception {
    ProgramRun viewerRun = runViewer("mouse 3 4\nround 1\n");

    assertEquals(3, viewerRun.exitStatus());
    assertEquals("", viewerRun.standardOutput());
    assertTrue(viewerRun.standardError().contains("no display"));
  }

  private ProgramRun runViewer(String standardInput, String... arguments) throws Exception {
    return ProgramRun.runProgram(workDirectory, Viewer.class, standardInput, arguments);
  }
}
