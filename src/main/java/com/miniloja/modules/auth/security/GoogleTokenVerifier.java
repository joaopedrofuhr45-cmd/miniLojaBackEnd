package com.miniloja.modules.auth.security;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.miniloja.modules.auth.dto.GoogleProfile;
import com.miniloja.shared.exception.UnauthorizedException;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Valida o ID token do Google: assinatura (chaves públicas do Google, em cache), audience (nosso Client ID),
 * emissor e expiração. Nunca confie em e-mail/nome vindos do front: só no que sai daqui.
 */
@Component
public class GoogleTokenVerifier {

    private final GoogleIdTokenVerifier verifier;

    public GoogleTokenVerifier(@Value("${app.google.client-id:}") String clientId) {
        this.verifier = clientId.isBlank()
                ? null
                : new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                        .setAudience(List.of(clientId))
                        .build();
    }

    public GoogleProfile verify(String idToken) {
        if (verifier == null) {
            throw new UnauthorizedException("Login com Google não está configurado");
        }
        try {
            GoogleIdToken token = verifier.verify(idToken);
            if (token == null) {
                throw new UnauthorizedException("Token do Google inválido");
            }
            GoogleIdToken.Payload p = token.getPayload();
            String name = p.get("name") instanceof String s && !s.isBlank() ? s : p.getEmail();
            return new GoogleProfile(p.getSubject(), p.getEmail(), Boolean.TRUE.equals(p.getEmailVerified()), name);
        } catch (GeneralSecurityException | IOException | IllegalArgumentException e) {
            throw new UnauthorizedException("Token do Google inválido");
        }
    }
}
