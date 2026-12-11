package ec.edu.udla;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TransactionRepository extends JpaRepository<Transaction,Long> {
 List<Transaction> findByDateBetweenOrderByDateAsc(LocalDate from, LocalDate to);
}
