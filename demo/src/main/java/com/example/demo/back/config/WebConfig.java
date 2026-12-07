package com.example.demo.back.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Redireciona a raiz da aplicação para a página inicial do front-end,
 * que passou a ser servido pelo próprio Spring Boot (CR-002).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    public static final String PAGINA_INICIAL = "/pages/home.html";

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/", PAGINA_INICIAL);
    }
}
