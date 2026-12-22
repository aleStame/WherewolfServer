package alessandro.stamera.wherewolfserver.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Entity public class Utente
{

    @Id private final String username;
    private String password;

    private final PasswordEncoder encoder;

    public Utente(String username, String password)
    {
        this.username = username;
        encoder = new BCryptPasswordEncoder();
        setPassword(password);
    }

    public boolean login(String username, String password) { return username.equals(getUsername()) && controlloPassword(password); }

    public String getUsername() { return username; }

    public void cambiaPassword(String password)
    {
        if(controlloPassword(password)) throw new IllegalArgumentException("ERRORE!!! Password uguale alla precedente");
        setPassword(password);
    }

    public boolean controlloPassword(String password) { return encoder.matches(password, this.password); }

    private void setPassword(String password) { this.password = encoder.encode(password); }

}