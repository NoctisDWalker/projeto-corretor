package com.nerdev.auxcorretor.service.email;

import com.nerdev.auxcorretor.dto.email.ImobiliariaLinkDTO;

public interface EmailService {

    void enviarEmailImobiliaria(ImobiliariaLinkDTO imobiliaria, String emailDestino, String linkAceite);

}
