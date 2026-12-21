package alessandro.stamera.wherewolfserver.controller;

import alessandro.stamera.wherewolfserver.classi.gestione_partita.Partita;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*") @RestController @RequestMapping("/ruoli") public final class RuoliController
{

    @GetMapping("/getRuoli") public String[] getRuoli()
    {
        String[] risultato = new String[Partita.FACTORY.getNumeroRuoli()];
        for(int i = 0; i < risultato.length; i++) risultato[i] = Partita.FACTORY.getNome(i);
        return risultato;
    }

    @GetMapping("/getDescrizione")
    public String getDescrizione(@RequestParam String nomeRuolo) { return Partita.FACTORY.getRuolo(nomeRuolo).getDescrizione(); }

    @GetMapping("/fazione")
    public String getFazione(@RequestParam String nomeRuolo) { return Partita.FACTORY.getRuolo(nomeRuolo).getFazione().toString(); }

}
