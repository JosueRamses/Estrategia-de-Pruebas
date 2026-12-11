package ec.edu.udla;
import org.springframework.web.client.RestClient;
public class PaymentClient {
 private final RestClient client;
 public PaymentClient(String baseUrl) { client=RestClient.builder().baseUrl(baseUrl).build(); }
 public PaymentController.Result authorize(PaymentController.Request request) {
  return client.post().uri("/payments/authorize").body(request).retrieve().body(PaymentController.Result.class);
 }
}
