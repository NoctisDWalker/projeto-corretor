package com.nerdev.auxcorretor.dto.clientApi;

public record ClientApiRequestDTO(
         String clientId,
         String clientSecret,
         String redirectUri,
         String scope
) {
}
