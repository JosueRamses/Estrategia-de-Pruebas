package ec.edu.udla;
import au.com.dius.pact.provider.junit5.*;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
@Provider("PaymentProvider") @PactFolder("target/pacts")
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration"})
class PaymentProviderIT {
 @LocalServerPort int port;
 @BeforeEach void target(PactVerificationContext context) { context.setTarget(new HttpTestTarget("localhost",port)); }
 @TestTemplate @ExtendWith(PactVerificationInvocationContextProvider.class)
 void verify(PactVerificationContext context) { context.verifyInteraction(); }
}
