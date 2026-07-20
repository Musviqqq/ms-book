package az.musviq.bookservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title ="Book-Service",
                version = "1.0.0",
                description = "Book-service crud operations",
                contact = @Contact(name = "Musviq",email = "musviqrehimov2004@gmail.com"),
                license = @License(name = "Apache 2.0")
        ),
        servers = {
                @Server(url = "http://localhost:8082", description = "Local Server")
        }
)
public class OpenApiConfig {

}
