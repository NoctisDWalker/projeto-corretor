package com.nerdev.auxcorretor.service.email;

import com.nerdev.auxcorretor.exception.EmailException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class TemplateEmailLoader {

    private final ResourceLoader resourceLoader;

    public String carregarConviteImobiliaria(String nomeImobiliaria, String linkAceite) {
        try {

            Resource resource = resourceLoader.getResource("classpath:templates/modelo-email.html");
            String template = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

            return template
                    .replace("{nomeImobiliaria}", nomeImobiliaria)
                    .replace("{linkAceite}", linkAceite);

        } catch (IOException e) {
            throw new EmailException("Erro crítico ao carregar o template de e-mail de convite", e);
        }
    }
}
