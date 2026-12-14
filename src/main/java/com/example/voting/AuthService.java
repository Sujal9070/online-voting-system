package com.example.voting;
import static com.example.voting.ApiTypes.*;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.util.*;
@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder passwords; private final JwtEncoder encoder;
    AuthService(UserRepository users,PasswordEncoder passwords,JwtEncoder encoder) {this.users=users;this.passwords=passwords;this.encoder=encoder;}
    static String normalize(String email) {return email.trim().toLowerCase(Locale.ROOT);}
    static Account view(UserAccount u) {return new Account(u.id,u.name,u.email,u.role.name());}
    public Account register(Register r) {
        String email=normalize(r.email());
        if(r.password().getBytes(StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password must be at most 72 UTF-8 bytes");
        if(users.findByEmail(email).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
        return view(users.saveAndFlush(new UserAccount(r.name().trim(),email,passwords.encode(r.password()),UserAccount.Role.VOTER)));
    }
    public Session login(Login r) {
        UserAccount u=users.findByEmail(normalize(r.email())).orElse(null);
        if(u==null || r.password().getBytes(StandardCharsets.UTF_8).length>72 || !passwords.matches(r.password(),u.passwordHash)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
        Instant now=Instant.now();
        JwtClaimsSet claims=JwtClaimsSet.builder().issuer(SecurityConfig.ISSUER).subject(u.id.toString()).issuedAt(now).expiresAt(now.plusSeconds(3600)).claim("roles",List.of(u.role.name())).build();
        String token=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
        return new Session(token,view(u));
    }
    public UserAccount current(Jwt jwt) {return users.findById(Long.valueOf(jwt.getSubject())).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Account unavailable"));}
}
