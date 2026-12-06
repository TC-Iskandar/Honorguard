import Utils.DualPrintStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertLinesMatch;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Citation: https://www.baeldung.com/java-write-console-output-file
 */
public class DualPrintStreamTest {
    final static List<String> OUTPUT_LINES = new ArrayList<String>() {{
        add("Veni");
        add("Vidi");
        add("Vici");
    }};

    @Test
    public void whenUsingDualPrintStream_thenOutputsGoToConsoleAndFile(@TempDir Path tempDir) throws IOException {
        PrintStream originalOut = System.out;
        File outputFilePath = tempDir.resolve("dual-output.txt").toFile();
        DualPrintStream dualOut = new DualPrintStream(Files.newOutputStream(outputFilePath.toPath()), originalOut);
        try {
            System.setOut(dualOut);
            OUTPUT_LINES.forEach(line -> System.out.println(line));
            assertTrue(outputFilePath.exists(), "The file exists");
            assertLinesMatch(OUTPUT_LINES, Files.readAllLines(outputFilePath.toPath()));
        } finally {
            System.setOut(originalOut);
        }
    }
}
