package alessandro.stamera.wherewolfserver.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity public class Utente
{

    @Id private String username;
    private String password;

    public Utente(String username, String password)
    {
        this.username = username;
        setPassword(password);
    }

    public Utente() { }

    public String getUsername() { return username; }

    public void cambiaPassword(String password) { setPassword(password); }

    public boolean controlloPassword(String password) { return getPassword().equals(password); }

    public String getPassword() { return password; }

    private void setPassword(String password) { this.password = password; }

}