package alessandro.stamera.wherewolfserver.classi;

import alessandro.stamera.wherewolfserver.entity.Utente;
import alessandro.stamera.wherewolfserver.repository.UtenteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

public final class Utenti
{

    private final UtenteRepository repo;
    private final PasswordEncoder encoder;

    public Utenti(UtenteRepository repo, PasswordEncoder encoder)
    {
        this.repo = repo;
        this.encoder = encoder;
    }

    public boolean login(String username, String password)
    {
        Optional<Utente> utente = repo.findById(username);
        return utente.isPresent() && encoder.matches(password, utente.get().getPassword());
    }

    public void registrazione(String username, String password)
    {
        if(isUtentePresente(username)) throw new IllegalArgumentException("ERRORE!!! Nome utente già inserito");
        salvaDatiUtente(username, encoder.encode(password));
    }

    public void cambioPassword(String username, String vecchiaPassword, String nuovaPassword)
    {
        Utente utente = cercaUtente(username);
        if(!encoder.matches(vecchiaPassword, utente.getPassword()))
            throw new IllegalArgumentException("ERRORE!!! Inserire la password attuale corretta");
        utente.cambiaPassword(encoder.encode(nuovaPassword));
        repo.save(utente);
    }

    public void disiscrizione(String username, String password)
    {
        if(controlloPasswordErrata(username, password)) throw new IllegalArgumentException("ERRORE!!! Inserire la password corretta");
        eliminaUtente(username);
    }

    private boolean controlloPasswordErrata(String username, String password) { return !cercaUtente(username).controlloPassword(password); }

    private void eseguiCambioPassword(String username, String password) { cercaUtente(username).cambiaPassword(password); }

    private Utente cercaUtente(String username)
    {
        if(isUtenteAssente(username)) throw new IllegalArgumentException("ERRORE!!! Utente non esistente");
        return getUtente(username).get();
    }

    private boolean isUtentePresente(String username) { return getUtente(username).isPresent(); }

    private boolean isUtenteAssente(String username) { return getUtente(username).isEmpty(); }

    private void eliminaUtente(String username) { repo.delete(cercaUtente(username)); }

    private Optional<Utente> getUtente(String username) { return repo.findById(username); }

    private void salvaDatiUtente(String username, String password) { repo.save(new Utente(username, password)); }

}