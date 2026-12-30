package io.github.alexf6.puebloyparamo.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.alexf6.puebloyparamo.logic.ConnectedPanel.Cell;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ConnectedPanelTest {

    private static final Cell ORIGIN = new Cell(0, 0);

    @Test
    void aloneItFindsOnlyItself() {
        assertEquals(Set.of(ORIGIN), ConnectedPanel.find(ORIGIN, cell -> false, 64));
    }

    @Test
    void findsTheWholePanelFromAnyCell() {
        for (Cell start : new Cell[] {ORIGIN, new Cell(3, 2), new Cell(1, 1)}) {
            assertEquals(12, ConnectedPanel.find(start, ConnectedPanelTest::inFourByThree, 64).size());
        }
    }

    @Test
    void doesNotCrossAGapOrADiagonal() {
        Set<Cell> panel = Set.of(ORIGIN, new Cell(1, 1), new Cell(2, 0));
        assertEquals(Set.of(ORIGIN), ConnectedPanel.find(ORIGIN, panel::contains, 64));
    }

    @Test
    void anEndlessWallStopsAtTheLimit() {
        Set<Cell> found = ConnectedPanel.find(ORIGIN, cell -> true, 64);
        assertEquals(64, found.size());
        assertTrue(found.contains(ORIGIN));
        assertFalse(found.contains(new Cell(60, 0)));
    }

    private static boolean inFourByThree(Cell cell) {
        return cell.along() >= 0 && cell.along() < 4 && cell.y() >= 0 && cell.y() < 3;
    }
}
