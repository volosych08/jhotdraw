package org.jhotdraw.draw.liner;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Run ONCE against the original (not yet refactored) code.
 * It records how the liners behave today, so the test can prove that the
 * refactored code still behaves exactly the same.
 */
public class GoldenMasterGenerator {
    public static void main(String[] args) throws IOException {
        Path target = Paths.get(args.length > 0 ? args[0] : "liner-golden-master.txt");
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, String> e : LinerScenarios.allSnapshots().entrySet()) {
            lines.add(e.getKey() + " = " + e.getValue());
        }
        Files.write(target, lines, StandardCharsets.UTF_8);
        System.out.println("Recorded " + lines.size() + " scenarios to " + target);
    }
}
