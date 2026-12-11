package ec.edu.udla;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
public class CommissionService {
 public interface SalesSource { BigDecimal totalFor(String seller); }
 private final SalesSource source;
 public CommissionService(SalesSource source) { this.source = Objects.requireNonNull(source); }
 public BigDecimal forSeller(String seller) { return calculate(source.totalFor(seller)); }
 public BigDecimal calculate(BigDecimal sales) {
  Objects.requireNonNull(sales, "sales");
  if (sales.signum() < 0) throw new IllegalArgumentException("Ventas negativas");
  String rate = sales.compareTo(new BigDecimal("1000")) <= 0 ? "0.02"
      : sales.compareTo(new BigDecimal("5000")) <= 0 ? "0.03" : "0.05";
  return sales.multiply(new BigDecimal(rate)).setScale(2, RoundingMode.HALF_UP);
 }
}
