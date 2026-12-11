package ec.edu.udla;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="transactions")
public class Transaction {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private LocalDate date;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
 protected Transaction() {}
 public Transaction(LocalDate date, BigDecimal amount) { this.date=date; this.amount=amount; }
 public Long getId() { return id; }
 public LocalDate getDate() { return date; }
 public BigDecimal getAmount() { return amount; }
}
