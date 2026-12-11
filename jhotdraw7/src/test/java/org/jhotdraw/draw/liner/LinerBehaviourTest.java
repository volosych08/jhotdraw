package org.jhotdraw.draw.liner;

import org.jhotdraw.draw.LineConnectionFigure;
import org.jhotdraw.geom.BezierPath;
import org.junit.Test;

import java.awt.geom.Point2D;
import java.util.function.Supplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Readable unit tests that describe what each concrete strategy is supposed to do.
 * They pass on the original code and must still pass after the refactoring.
 */
public class LinerBehaviourTest {

    private static final double[] RIGHT = {300, 100, 80, 50};
    private static final double[] LOWER_RIGHT = {280, 260, 70, 40};

    @Test
    public void elbowLinerOnlyDrawsHorizontalAndVerticalSegments() {
        for (double[] end : LinerScenarios.endPositions().values()) {
            BezierPath path = LinerScenarios.connect(new ElbowLiner(), end).getBezierPath();
            for (int i = 1; i < path.size(); i++) {
                Point2D.Double a = path.get(i - 1).getControlPoint(0);
                Point2D.Double b = path.get(i).getControlPoint(0);
                assertTrue("segment " + i + " is diagonal", a.x == b.x || a.y == b.y);
            }
        }
    }

    @Test
    public void elbowAndSlantedLinerOnlyUseStraightNodes() {
        for (Supplier<Liner> liner : new Supplier[]{ElbowLiner::new, SlantedLiner::new}) {
            BezierPath path = LinerScenarios.connect(liner.get(), LOWER_RIGHT).getBezierPath();
            for (BezierPath.Node node : path) {
                assertEquals(BezierPath.C0_MASK, node.getMask());
            }
        }
    }

    @Test
    public void slantedLinerLeavesStartAndEndFigureWithSlantOfGivenSize() {
        LineConnectionFigure cf = LinerScenarios.connect(new SlantedLiner(20), RIGHT);
        BezierPath path = cf.getBezierPath();
        Point2D.Double start = cf.getStartPoint();
        Point2D.Double end = cf.getEndPoint();

        assertEquals(4, path.size());
        assertEquals(start.x + 20, path.get(1).x[0], 0.0); // leaves the right side of the start figure
        assertEquals(start.y, path.get(1).y[0], 0.0);
        assertEquals(end.x - 20, path.get(2).x[0], 0.0);   // enters the left side of the end figure
        assertEquals(end.y, path.get(2).y[0], 0.0);
    }

    @Test
    public void curvedLinerUsesACurvedControlPointForDiagonalConnections() {
        BezierPath path = LinerScenarios.connect(new CurvedLiner(), LOWER_RIGHT).getBezierPath();
        assertEquals(BezierPath.C2_MASK, path.get(0).getMask());
    }

    @Test
    public void selfLoopOfElbowLinerHasFiveNodes() {
        BezierPath path = LinerScenarios.selfLoop(new ElbowLiner(), 1.1, 0.5, 0.5, -0.1).getBezierPath();
        assertEquals(5, path.size());
        assertEquals(188 + 20, path.get(1).x[0], 0.0); // shoulder of 20px to the right of the start point
    }

    @Test
    public void linersDoNotOfferExtraHandles() {
        for (Liner liner : new Liner[]{new ElbowLiner(), new CurvedLiner(), new SlantedLiner()}) {
            assertTrue(liner.createHandles(new BezierPath()).isEmpty());
        }
    }

    @Test
    public void cloneReturnsANewLinerOfTheSameType() {
        for (Liner liner : new Liner[]{new ElbowLiner(), new CurvedLiner(), new SlantedLiner()}) {
            Liner copy = liner.clone();
            assertNotSame(liner, copy);
            assertSame(liner.getClass(), copy.getClass());
        }
    }

    @Test
    public void lineoutWithoutConnectorsLeavesThePathAlone() {
        for (Liner liner : new Liner[]{new ElbowLiner(), new CurvedLiner(), new SlantedLiner()}) {
            LineConnectionFigure cf = new LineConnectionFigure();
            String before = LinerScenarios.snapshot(cf.getBezierPath());
            liner.lineout(cf);
            assertEquals(before, LinerScenarios.snapshot(cf.getBezierPath()));
        }
    }
}
