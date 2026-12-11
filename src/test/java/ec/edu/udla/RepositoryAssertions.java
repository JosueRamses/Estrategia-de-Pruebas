package ec.edu.udla;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.persistence.EntityManager;
import static org.junit.jupiter.api.Assertions.*;
@org.springframework.transaction.annotation.Transactional
abstract class RepositoryAssertions {
 @Autowired TransactionRepository repository;
 @Autowired EntityManager em;
 LocalDate start=LocalDate.of(2026,1,1), end=LocalDate.of(2026,1,31);
 @Test void persistsAndReloads() {
  Transaction saved=repository.saveAndFlush(new Transaction(start,new BigDecimal("12.34"))); em.clear();
  Transaction actual=repository.findById(saved.getId()).orElseThrow();
  assertEquals(start,actual.getDate()); assertEquals(0,new BigDecimal("12.34").compareTo(actual.getAmount()));
 }
 @Test void includesBothDateBoundariesAndExcludesOutside() {
  for(LocalDate date: new LocalDate[]{start.minusDays(1),start,start.plusDays(10),end,end.plusDays(1)}) repository.save(new Transaction(date,BigDecimal.TEN));
  repository.flush(); em.clear();
  assertEquals(java.util.List.of(start,start.plusDays(10),end),repository.findByDateBetweenOrderByDateAsc(start,end).stream().map(Transaction::getDate).toList());
 }
 @Test void emptyRange() { repository.saveAndFlush(new Transaction(start,BigDecimal.ONE)); assertTrue(repository.findByDateBetweenOrderByDateAsc(end,end.plusDays(1)).isEmpty()); }
 @Test void singleDay() { repository.saveAndFlush(new Transaction(start,BigDecimal.ONE)); assertEquals(1,repository.findByDateBetweenOrderByDateAsc(start,start).size()); }
}
