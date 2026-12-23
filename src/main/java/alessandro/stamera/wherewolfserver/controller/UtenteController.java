package alessandro.stamera.wherewolfserver.controller;

import alessandro.stamera.wherewolfserver.classi.Utenti;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.ResponseEntity.ok;
import static org.springframework.http.ResponseEntity.status;

@RestController @RequestMapping("/utenti")
public final class UtenteController
{

    private final Utenti utenti;

    public UtenteController(Utenti utenti) { this.utenti = utenti; }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String username, @RequestParam String password, HttpSession session)
    {
        if(utenti.login(username, password))
        {
            session.setAttribute("username", username);
            return ResponseEntity.ok("Login eseguito correttamente");
        }
        System.out.println("Sessione creata: " + session.getId());
        System.out.println("Sessione nuova: " + session.isNew());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("ERRORE!!! Username o password errate");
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