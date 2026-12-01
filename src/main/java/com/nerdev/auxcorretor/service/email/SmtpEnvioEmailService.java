    package com.nerdev.auxcorretor.service.email;

    import com.nerdev.auxcorretor.dto.email.ImobiliariaLinkDTO;
    import com.nerdev.auxcorretor.exception.EmailException;
    import jakarta.mail.MessagingException;
    import jakarta.mail.internet.MimeMessage;
    import lombok.RequiredArgsConstructor;
    import org.springframework.mail.javamail.JavaMailSender;
    import org.springframework.mail.javamail.MimeMessageHelper;
    import org.springframework.stereotype.Service;

    @Service
    @RequiredArgsConstructor
    public class SmtpEnvioEmailService implements EmailService {

        private final JavaMailSender mailSender;
        private final String emailRemetente = "scfilipedev@gmail.com";
        private final TemplateEmailLoader templateEmailLoader;

        @Override
        public void enviarEmailImobiliaria(ImobiliariaLinkDTO imobiliaria, String emailDestino, String linkAceite) {

            try {
              MimeMessage mimeMessage = mailSender.createMimeMessage();
              MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
              helper.setFrom(emailRemetente);
              helper.setTo(emailDestino);
              helper.setSubject("Convite para fazer parte da imobiliária " + imobiliaria.nomeFantasia());

                String conteudoEmail = templateEmailLoader.carregarConviteImobiliaria(imobiliaria.nomeFantasia(), linkAceite);

                helper.setText(conteudoEmail, true);
              mailSender.send(mimeMessage);

          } catch (MessagingException e) {
              throw new EmailException("Falha ao enviar e-mail", e);
          }

        }

    }
