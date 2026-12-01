package com.plt_cine_teatro.usuarios.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Par de claves RSA para firmar los JWT (RS256). Se crea la primera vez y se reutiliza después.
 * Los otros microservicios (cartelera, entradas) validan los tokens con la clave PÚBLICA
 * publicada en /api/auth/jwks, sin conocer ningún secreto.
 */
@Component
public class JwtKeys {

  private final RSAKey rsa;

  public JwtKeys(@Value("${app.keys-directory}") String dir) throws Exception {
    Path carpeta = Path.of(dir);
    Files.createDirectories(carpeta);
    Path privada = carpeta.resolve("private.pk8");
    Path publica = carpeta.resolve("public.der");

    if (!Files.exists(privada) || !Files.exists(publica)) {
      KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
      g.initialize(2048);
      KeyPair par = g.generateKeyPair();
      Files.write(privada, par.getPrivate().getEncoded());
      Files.write(publica, par.getPublic().getEncoded());
      try {
        Files.setPosixFilePermissions(
            privada, java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));
      } catch (UnsupportedOperationException ignorado) {
        // Windows: no soporta permisos POSIX
      }
    }

    KeyFactory f = KeyFactory.getInstance("RSA");
    RSAPrivateKey priv =
        (RSAPrivateKey) f.generatePrivate(new PKCS8EncodedKeySpec(Files.readAllBytes(privada)));
    RSAPublicKey pub =
        (RSAPublicKey) f.generatePublic(new X509EncodedKeySpec(Files.readAllBytes(publica)));
    String kid =
        Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(MessageDigest.getInstance("SHA-256").digest(pub.getEncoded()));
    this.rsa = new RSAKey.Builder(pub).privateKey(priv).keyID(kid).build();
  }

  public RSAKey rsaKey() { return rsa; }

  public Map<String, Object> publicJwks() {
    return new JWKSet(rsa.toPublicJWK()).toJSONObject();
  }
}
