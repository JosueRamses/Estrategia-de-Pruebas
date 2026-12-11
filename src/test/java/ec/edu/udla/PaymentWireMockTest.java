package ec.edu.udla;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.math.BigDecimal;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
class PaymentWireMockTest {
 @RegisterExtension static WireMockExtension server=WireMockExtension.newInstance().options(wireMockConfig().dynamicPort()).build();
 @ParameterizedTest @ValueSource(strings={"AUTHORIZED","DECLINED"})
 void readsDecision(String decision) {
  server.stubFor(post(urlEqualTo("/payments/authorize")).withRequestBody(equalToJson("{\"paymentId\":\"w1\",\"amount\":10}"))
   .willReturn(okJson("{\"paymentId\":\"w1\",\"status\":\""+decision+"\"}")));
  assertEquals(new PaymentController.Result("w1",decision),new PaymentClient(server.baseUrl()).authorize(new PaymentController.Request("w1",BigDecimal.TEN)));
  server.verify(1,postRequestedFor(urlEqualTo("/payments/authorize")));
 }
 @ParameterizedTest @ValueSource(ints={400,503})
 void propagatesHttpErrors(int status) {
  server.stubFor(post(urlEqualTo("/payments/authorize")).willReturn(aResponse().withStatus(status)));
  var error=assertThrows(org.springframework.web.client.RestClientResponseException.class,()->new PaymentClient(server.baseUrl()).authorize(new PaymentController.Request("w1",BigDecimal.TEN)));
  assertEquals(status,error.getStatusCode().value());
 }
}
