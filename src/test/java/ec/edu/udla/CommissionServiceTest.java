package ec.edu.udla;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CommissionServiceTest {
 CommissionService.SalesSource source=mock(CommissionService.SalesSource.class);
 CommissionService service=new CommissionService(source);
 @ParameterizedTest @CsvSource({"0,0.00","999.99,20.00","1000,20.00","1000.01,30.00","4999.99,150.00","5000,150.00","5000.01,250.00","0.24,0.00","0.25,0.01","0.26,0.01"})
 void tiersAndRounding(String input,String expected) { assertEquals(new BigDecimal(expected), service.calculate(new BigDecimal(input))); }
 @Test void rejectsNegative() { assertThrows(IllegalArgumentException.class,()->service.calculate(new BigDecimal("-0.01"))); }
 @Test void rejectsNull() { assertThrows(NullPointerException.class,()->service.calculate(null)); }
 @Test void requiresSource() { assertThrows(NullPointerException.class,()->new CommissionService(null)); }
 @Test void usesSalesSource() { when(source.totalFor("josue")).thenReturn(new BigDecimal("6000")); assertEquals(new BigDecimal("300.00"),service.forSeller("josue")); verify(source).totalFor("josue"); }
}
