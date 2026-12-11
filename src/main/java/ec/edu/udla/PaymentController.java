package ec.edu.udla;
import java.math.BigDecimal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
public class PaymentController {
 public record Request(String paymentId, BigDecimal amount) {}
 public record Result(String paymentId, String status) {}
 @PostMapping("/payments/authorize")
 public ResponseEntity<Result> authorize(@RequestBody Request request) {
  if (request.paymentId()==null || request.paymentId().isBlank() || request.amount()==null || request.amount().signum()<=0)
   return ResponseEntity.badRequest().build();
  return ResponseEntity.ok(new Result(request.paymentId(),request.amount().compareTo(new BigDecimal("1000"))<=0 ? "AUTHORIZED" : "DECLINED"));
 }
}
