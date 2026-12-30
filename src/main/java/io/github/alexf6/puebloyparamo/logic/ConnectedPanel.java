package io.github.alexf6.puebloyparamo.logic;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;

/** Casillas unidas por los lados dentro de un mismo plano vertical. Sin tipos de Minecraft. */
public final class ConnectedPanel {

    /**
     * @param along posición a lo ancho del plano, en bloques
     * @param y     altura, en bloques
     */
    public record Cell(int along, int y) {
    }

    private ConnectedPanel() {
    }

    /**
     * Busca en anchura desde {@code start}, que siempre se incluye. O(casillas encontradas), con {@code maxCells} como tope.
     *
     * @param isPanel si esa casilla forma parte del panel
     */
    public static Set<Cell> find(Cell start, Predicate<Cell> isPanel, int maxCells) {
        Set<Cell> found = new LinkedHashSet<>();
        Deque<Cell> pending = new ArrayDeque<>();
        found.add(start);
        pending.add(start);
        while (!pending.isEmpty()) {
            Cell cell = pending.remove();
            for (Cell next : new Cell[] {
                    new Cell(cell.along() + 1, cell.y()), new Cell(cell.along() - 1, cell.y()),
                    new Cell(cell.along(), cell.y() + 1), new Cell(cell.along(), cell.y() - 1)}) {
                if (found.size() < maxCells && !found.contains(next) && isPanel.test(next)) {
                    found.add(next);
                    pending.add(next);
                }
            }
        }
        return found;
    }
}
