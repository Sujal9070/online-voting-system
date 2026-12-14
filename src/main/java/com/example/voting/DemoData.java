package com.example.voting;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class DemoData {
    @Bean @ConditionalOnProperty(name="app.seed.enabled",havingValue="true") ApplicationRunner seed(UserRepository users,ElectionRepository elections,CandidateRepository candidates,PasswordEncoder encoder) {
        return args->{
            if(users.findByEmail("admin@example.test").isEmpty()) users.save(new UserAccount("Demo Admin","admin@example.test",encoder.encode("AdminDemo!2026"),UserAccount.Role.ADMIN));
            if(users.findByEmail("voter@example.test").isEmpty()) users.save(new UserAccount("Demo Voter","voter@example.test",encoder.encode("VoterDemo!2026"),UserAccount.Role.VOTER));
            if(elections.count()==0) {
                Election e=elections.save(new Election("Student Council Election","Choose a representative for the fictional student council."));
                candidates.save(new Candidate(e,"Aarav Patil","Innovation Group"));
                candidates.save(new Candidate(e,"Ananya Joshi","Student Voice"));
                candidates.save(new Candidate(e,"Riya Shah","Campus Connect"));
                e.status=Election.Status.OPEN;elections.save(e);
            }
        };
    }
    @Bean ApplicationRunner bootstrapAdmin(UserRepository users,PasswordEncoder encoder,@Value("${ADMIN_EMAIL:}") String email,@Value("${ADMIN_PASSWORD:}") String password) {
        return args->{if(!email.isBlank() && users.findByEmail(AuthService.normalize(email)).isEmpty()) {
            int length=password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
            if(length<12 || length>72) throw new IllegalArgumentException("ADMIN_PASSWORD must be 12–72 UTF-8 bytes");
            users.save(new UserAccount("Administrator",AuthService.normalize(email),encoder.encode(password),UserAccount.Role.ADMIN));
        }};
    }
}
