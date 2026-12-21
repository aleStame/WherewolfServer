package alessandro.stamera.wherewolfserver.controller;

import alessandro.stamera.wherewolfserver.classi.gestione_partita.Partita;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "*") @RestController @RequestMapping("/ruoli") public final class RuoliController
{

    @GetMapping("/getRuoli") public String[] getRuoli()
    {
        String[] risultato = new String[Partita.FACTORY.getNumeroRuoli()];
        for(int i = 0; i < risultato.length; i++) risultato[i] = Partita.FACTORY.getNome(i);
        return risultato;
    }

}
