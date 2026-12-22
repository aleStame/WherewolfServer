package alessandro.stamera.wherewolfserver.classi;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration public final class SecurityConfig
{
    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}