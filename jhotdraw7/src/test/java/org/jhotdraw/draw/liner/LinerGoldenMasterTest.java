package org.jhotdraw.draw.liner;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Characterization test (golden master): every liner, in every scenario, must
 * produce exactly the same path as the original code did before the refactoring.
 */
@RunWith(Parameterized.class)
public class LinerGoldenMasterTest {

    private static final Map<String, String> CURRENT = LinerScenarios.allSnapshots();

    @Parameters(name = "{0}")
    public static Collection<Object[]> scenarios() throws IOException {
        Collection<Object[]> data = new ArrayList<>();
        for (Map.Entry<String, String> e : readGoldenMaster().entrySet()) {
            data.add(new Object[]{e.getKey(), e.getValue()});
        }
        return data;
    }

    private final String scenario;
    private final String expected;

    public LinerGoldenMasterTest(String scenario, String expected) {
        this.scenario = scenario;
        this.expected = expected;
    }

    @Test
    public void pathIsUnchangedByRefactoring() {
        assertNotNull("scenario missing: " + scenario, CURRENT.get(scenario));
        assertEquals(expected, CURRENT.get(scenario));
    }

    private static Map<String, String> readGoldenMaster() throws IOException {
        Map<String, String> m = new LinkedHashMap<>();
        try (InputStream in = LinerGoldenMasterTest.class.getResourceAsStream("/liner-golden-master.txt");
             Scanner sc = new Scanner(in, StandardCharsets.UTF_8.name())) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                int i = line.indexOf(" = ");
                m.put(line.substring(0, i), line.substring(i + 3));
            }
        }
        return m;
    }
}
