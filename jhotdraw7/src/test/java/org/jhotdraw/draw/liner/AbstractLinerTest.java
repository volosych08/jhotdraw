package org.jhotdraw.draw.liner;

import org.jhotdraw.geom.Geom;
import org.junit.Test;

import java.awt.geom.Point2D;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * New unit tests for the code that was extracted into {@link AbstractLiner}.
 */
public class AbstractLinerTest {

    private static final Point2D.Double P = new Point2D.Double(100, 50);

    @Test
    public void offsetMovesPointToTheRight() {
        assertEquals(new Point2D.Double(120, 50), AbstractLiner.offset(P, Geom.OUT_RIGHT, 20));
    }

    @Test
    public void offsetMovesPointToTheLeft() {
        assertEquals(new Point2D.Double(80, 50), AbstractLiner.offset(P, Geom.OUT_LEFT, 20));
    }

    @Test
    public void offsetMovesPointDown() {
        assertEquals(new Point2D.Double(100, 70), AbstractLiner.offset(P, Geom.OUT_BOTTOM, 20));
    }

    @Test
    public void offsetMovesPointUp() {
        assertEquals(new Point2D.Double(100, 30), AbstractLiner.offset(P, Geom.OUT_TOP, 20));
    }

    @Test
    public void offsetWithoutDirectionMovesPointUp() {
        assertEquals(new Point2D.Double(100, 30), AbstractLiner.offset(P, 0, 20));
    }

    @Test
    public void horizontalDirectionWinsWhenOutcodeIsACorner() {
        assertEquals(new Point2D.Double(120, 50),
                AbstractLiner.offset(P, Geom.OUT_RIGHT | Geom.OUT_BOTTOM, 20));
        assertEquals(new Point2D.Double(80, 50),
                AbstractLiner.offset(P, Geom.OUT_LEFT | Geom.OUT_TOP, 20));
    }

    @Test
    public void offsetDoesNotChangeTheGivenPoint() {
        Point2D.Double p = new Point2D.Double(1, 2);
        AbstractLiner.offset(p, Geom.OUT_RIGHT, 5);
        assertEquals(new Point2D.Double(1, 2), p);
    }

    @Test
    public void allConcreteLinersShareTheBaseClass() {
        for (Liner liner : new Liner[]{new ElbowLiner(), new CurvedLiner(), new SlantedLiner()}) {
            assertTrue(liner instanceof AbstractLiner);
        }
    }

    @Test
    public void constructorStoresTheShoulderSize() {
        assertEquals(35, new ElbowLiner(35).shoulderSize, 0.0);
        assertEquals(12, new CurvedLiner(12).shoulderSize, 0.0);
        assertEquals(8, new SlantedLiner(8).shoulderSize, 0.0);
        assertEquals(20, new SlantedLiner().shoulderSize, 0.0);
    }
}
