package alessandro.stamera.wherewolfserver.controller;

import alessandro.stamera.wherewolfserver.classi.gestione_partita.Partita;
import alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche.Ruolo;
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
    public String getDescrizione(@RequestParam String nomeRuolo) { return getRuolo(nomeRuolo).getDescrizione(); }

    @GetMapping("/fazione")
    public String getFazione(@RequestParam String nomeRuolo) { return getRuolo(nomeRuolo).getFazione().toString(); }

    @GetMapping("/aura")
    public String getAura(@RequestParam String nomeRuolo) { return getRuolo(nomeRuolo).getAura().toString(); }

    private Ruolo getRuolo(String nomeRuolo) { return Partita.FACTORY.getRuolo(nomeRuolo); }

}
