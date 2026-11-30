package pe.andina.rrhh.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Evita 500 / divulgación de error en rutas ambiguas de Swagger y OpenAPI
 * detectadas por OWASP ZAP (p. ej. {@code /swagger-ui} y {@code /v3/api-docs/}).
 */
@Configuration
public class SwaggerPathConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/swagger-ui", "/swagger-ui/index.html");
        registry.addRedirectViewController("/swagger-ui/", "/swagger-ui/index.html");
        registry.addRedirectViewController("/v3/api-docs/", "/v3/api-docs");
    }
}
