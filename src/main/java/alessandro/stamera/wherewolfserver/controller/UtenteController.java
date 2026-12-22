package alessandro.stamera.wherewolfserver.controller;

import alessandro.stamera.wherewolfserver.classi.Utenti;
import alessandro.stamera.wherewolfserver.repository.UtenteRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.ResponseEntity.ok;
import static org.springframework.http.ResponseEntity.status;

@CrossOrigin(origins = "https://wherewolfserver.onrender.com/", allowCredentials = "true") @RestController @RequestMapping("/utenti")
public final class UtenteController
{

    private final Utenti utenti;

    public UtenteController(UtenteRepository repo) { utenti = new Utenti(repo); }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpServletRequest request)
    {
        if(!utenti.login(username, password)) return "ERRORE!!! Username o password errate";
        HttpSession session = request.getSession(true);
        session.setAttribute("username", username);
        return "Login eseguito correttamente";
    }

    @PostMapping("/registrazione") public String registrazione(@RequestParam String username, @RequestParam String password)
    {
        String risultato;
        try
        {
            utenti.registrazione(username, password);
            risultato = "Registrazione avvenuta correttamente";
        }
        catch(IllegalArgumentException ex) { risultato = ex.getMessage(); }
        return risultato;
    }

    @PostMapping("/cambioPassword")
    public String cambioPassword(@RequestParam String username, @RequestParam String vecchiaPassword, @RequestParam String nuovaPassword)
    {
        String risultato;
        try
        {
            utenti.cambioPassword(username, vecchiaPassword, nuovaPassword);
            risultato = "Password cambiata correttamente";
        }
        catch(IllegalArgumentException ex) { risultato = ex.getMessage(); }
        return risultato;
    }

    @PostMapping("/disiscrizione") public String disiscrizione(@RequestParam String username, @RequestParam String password)
    {
        String risultato;
        try
        {
            utenti.disiscrizione(username, password);
            risultato = "Disiscrizione avvenuta correttamente";
        }
        catch(IllegalArgumentException ex) { risultato = ex.getMessage(); }
        return risultato;
    }

    @GetMapping("/sessione") public ResponseEntity<String> verificaSessione(HttpServletRequest request)
    {
        HttpSession session = request.getSession(false);
        if(session == null || session.getAttribute("username") == null) return status(401).body("Utente non autenticato");
        return ok("Utente autenticato");
    }

    @PostMapping("/logout") public String logout(HttpServletRequest request)
    {
        HttpSession session = request.getSession(false);
        if(session != null) session.invalidate();
        return "Logout eseguito correttamente";
    }

}