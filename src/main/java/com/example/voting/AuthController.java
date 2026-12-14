package com.example.voting;
import static com.example.voting.ApiTypes.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    AuthController(AuthService auth) {this.auth=auth;}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) Account register(@Valid @RequestBody Register r) {return auth.register(r);}
    @PostMapping("/login") Session login(@Valid @RequestBody Login r) {return auth.login(r);}
    @GetMapping("/me") Account me(@AuthenticationPrincipal Jwt jwt) {return AuthService.view(auth.current(jwt));}
}
