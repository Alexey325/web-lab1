import java.math.BigDecimal;

public class Validation {

    public Validation() {}

    public boolean validate(BigDecimal y) {
        return y.compareTo(BigDecimal.valueOf(-5)) > 0 && y.compareTo(BigDecimal.valueOf(3)) < 0;
    }
}
