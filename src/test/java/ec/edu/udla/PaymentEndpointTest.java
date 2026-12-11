package ec.edu.udla;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(PaymentController.class)
class PaymentEndpointTest {
 @Autowired MockMvc mvc;
 @Test void authorizesLimit() throws Exception {
  mvc.perform(post("/payments/authorize").contentType("application/json").content("{\"paymentId\":\"limit\",\"amount\":1000}"))
   .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("AUTHORIZED"));
 }
 @Test void declinesAboveLimit() throws Exception {
  mvc.perform(post("/payments/authorize").contentType("application/json").content("{\"paymentId\":\"limit\",\"amount\":1000.01}"))
   .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DECLINED"));
 }
 @Test void rejectsMalformedJson() throws Exception {
  mvc.perform(post("/payments/authorize").contentType("application/json").content("{bad")) .andExpect(status().isBadRequest());
 }
 @Test void rejectsInvalidFields() throws Exception {
  for(String body:new String[]{"{}","{\"paymentId\":\"\",\"amount\":1}","{\"paymentId\":\"p\",\"amount\":-1}","{\"paymentId\":\"p\"}"})
   mvc.perform(post("/payments/authorize").contentType("application/json").content(body)).andExpect(status().isBadRequest());
 }
}
