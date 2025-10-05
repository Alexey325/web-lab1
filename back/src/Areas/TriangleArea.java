package Areas;

import java.math.BigDecimal;

public class TriangleArea {
    private final BigDecimal side;

    public TriangleArea(BigDecimal side) {
        this.side = side;
    }

    public boolean contains(BigDecimal x, BigDecimal y) {
        if (x.compareTo(BigDecimal.ZERO) > 0 || y.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }

        BigDecimal maxY = x.add(side);
        return y.compareTo(maxY) <= 0;
    }
}
