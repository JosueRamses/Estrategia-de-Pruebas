package ec.edu.udla;
import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.*;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
@PactConsumerTest
class PaymentConsumerTest {
 @Pact(consumer="PaymentConsumer",provider="PaymentProvider")
 public RequestResponsePact authorization(PactDslWithProvider builder) {
  return builder.uponReceiving("authorize affordable payment").path("/payments/authorize").method("POST")
   .headers(Map.of("Content-Type","application/json")).body("{\"paymentId\":\"p1\",\"amount\":100}")
   .willRespondWith().status(200).headers(Map.of("Content-Type","application/json"))
   .body("{\"paymentId\":\"p1\",\"status\":\"AUTHORIZED\"}")
   .uponReceiving("decline large payment").path("/payments/authorize").method("POST")
   .headers(Map.of("Content-Type","application/json")).body("{\"paymentId\":\"p2\",\"amount\":1001}")
   .willRespondWith().status(200).headers(Map.of("Content-Type","application/json"))
   .body("{\"paymentId\":\"p2\",\"status\":\"DECLINED\"}")
   .uponReceiving("reject invalid payment").path("/payments/authorize").method("POST")
   .headers(Map.of("Content-Type","application/json")).body("{\"paymentId\":\"p3\",\"amount\":0}")
   .willRespondWith().status(400).toPact();
 }
 @Test @PactTestFor(pactMethod="authorization",pactVersion=au.com.dius.pact.core.model.PactSpecVersion.V3)
 void realConsumer(MockServer server) {
  PaymentClient client=new PaymentClient(server.getUrl());
  assertEquals(new PaymentController.Result("p1","AUTHORIZED"),client.authorize(new PaymentController.Request("p1",new BigDecimal("100"))));
  assertEquals(new PaymentController.Result("p2","DECLINED"),client.authorize(new PaymentController.Request("p2",new BigDecimal("1001"))));
  assertThrows(org.springframework.web.client.HttpClientErrorException.BadRequest.class,()->client.authorize(new PaymentController.Request("p3",BigDecimal.ZERO)));
 }
}
