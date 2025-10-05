import Areas.CircleArea;
import Areas.RectangleArea;
import Areas.TriangleArea;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class HitChecker {
    private final BigDecimal x;
    private final BigDecimal y;
    private final BigDecimal r;

    public HitChecker(BigDecimal x, BigDecimal y, BigDecimal r) {
        this.x = x;
        this.y = y;
        this.r = r;
    }

    public boolean check() {

        CircleArea circleArea = new CircleArea(r);
        RectangleArea rectangleArea = new RectangleArea(r,  r.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP).negate());
        TriangleArea  triangleArea = new TriangleArea(r);

        return ( circleArea.contains(x, y) || rectangleArea.contains(x, y) || triangleArea.contains(x, y) );

    }

}
