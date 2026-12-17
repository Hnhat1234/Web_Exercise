package Service;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import Model.User;
import Repository.UserRepository;

@Service
public class AuthService {

    public static final String ACCESS_TOKEN = "access";
    public static final String REFRESH_TOKEN = "refresh";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final MACSigner signer;
    private final MACVerifier verifier;
    private final String issuer;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;

    public AuthService(UserRepository userRepository,
                       @Value("${app.jwt.secret}") String secret,
                       @Value("${app.jwt.issuer}") String issuer,
                       @Value("${app.jwt.access-token-expiration}") long accessTokenExpiration,
                       @Value("${app.jwt.refresh-token-expiration}") long refreshTokenExpiration) {
        byte[] key = secret.getBytes(StandardCharsets.UTF_8);
        try {
            this.signer = new MACSigner(key);
            this.verifier = new MACVerifier(key);
        } catch (JOSEException e) {
            throw new IllegalStateException(
                    "app.jwt.secret must be at least 256 bits for HS256", e);
        }
        this.userRepository = userRepository;
        this.issuer = issuer;
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    public User register(String username, String email, String rawPassword) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("That username is already taken.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("That email is already registered.");
        }

        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword_hash(passwordEncoder.encode(rawPassword));
        return userRepository.save(user);
    }

    public String authenticate(String username, String rawPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password."));

        if (!passwordEncoder.matches(rawPassword, user.getPassword_hash())) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        String accessToken = issueToken(user, ACCESS_TOKEN, accessTokenExpiration);
        user.setRefresh_token(issueToken(user, REFRESH_TOKEN, refreshTokenExpiration));
        user.setRevoked_token(null);
        userRepository.save(user);
        return accessToken;
    }

    public String refresh(String refreshToken) {
        JWTClaimsSet claims = validate(refreshToken, REFRESH_TOKEN);
        User user = userRepository.findById(claims.getSubject())
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token."));

        if (!refreshToken.equals(user.getRefresh_token())) {
            throw new IllegalArgumentException("Invalid refresh token.");
        }

        String accessToken = issueToken(user, ACCESS_TOKEN, accessTokenExpiration);
        user.setRefresh_token(issueToken(user, REFRESH_TOKEN, refreshTokenExpiration));
        userRepository.save(user);
        return accessToken;
    }

    public void revoke(String accessToken) {
        User user = currentUser(accessToken);
        user.setRevoked_token(accessToken);
        user.setRefresh_token(null);
        userRepository.save(user);
    }

    public User currentUser(String accessToken) {
        JWTClaimsSet claims = validate(accessToken, ACCESS_TOKEN);
        User user = userRepository.findById(claims.getSubject())
                .orElseThrow(() -> new IllegalArgumentException("Token does not belong to a user."));

        if (accessToken.equals(user.getRevoked_token())) {
            throw new IllegalArgumentException("Token has been revoked.");
        }
        return user;
    }

    public Optional<User> userForToken(String accessToken) {
        try {
            return Optional.of(currentUser(accessToken));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private String issueToken(User user, String type, long ttlMillis) {
        Date issuedAt = new Date();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .subject(user.getId())
                .jwtID(UUID.randomUUID().toString())
                .issueTime(issuedAt)
                .expirationTime(new Date(issuedAt.getTime() + ttlMillis))
                .claim("username", user.getUsername())
                .claim("type", type)
                .build();

        SignedJWT token = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        try {
            token.sign(signer);
        } catch (JOSEException e) {
            throw new IllegalStateException("Could not sign token.", e);
        }
        return token.serialize();
    }

    private JWTClaimsSet validate(String token, String expectedType) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!jwt.verify(verifier)) {
                throw new IllegalArgumentException("Invalid token signature.");
            }

            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            Date expiration = claims.getExpirationTime();
            if (expiration == null || expiration.before(new Date())) {
                throw new IllegalArgumentException("Token has expired.");
            }
            if (!issuer.equals(claims.getIssuer())) {
                throw new IllegalArgumentException("Invalid token issuer.");
            }
            if (!expectedType.equals(claims.getStringClaim("type"))) {
                throw new IllegalArgumentException("Unexpected token type.");
            }
            return claims;
        } catch (ParseException | JOSEException e) {
            throw new IllegalArgumentException("Invalid token.", e);
        }
    }
}
