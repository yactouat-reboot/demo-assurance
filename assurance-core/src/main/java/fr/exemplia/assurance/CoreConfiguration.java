package fr.exemplia.assurance;

import fr.exemplia.assurance.devis.DevisProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(DevisProperties.class)
public class CoreConfiguration {
}
