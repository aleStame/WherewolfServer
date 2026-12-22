package alessandro.stamera.wherewolfserver.controller;

import alessandro.stamera.wherewolfserver.classi.gestione_partita.Partita;
import alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche.RuoliFactory;
import alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche.Ruolo;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*") @RestController @RequestMapping("/ruoli") public final class RuoliController
{

    private final RuoliFactory factory;

    public RuoliController() { factory = Partita.FACTORY; }

    @GetMapping("/getRuoli") public String[] getRuoli()
    {
        String[] risultato = new String[factory.getNumeroRuoli()];
        for(int i = 0; i < risultato.length; i++) risultato[i] = factory.getNome(i);
        return risultato;
    }

    @GetMapping("/getDescrizione")
    public String getDescrizione(@RequestParam String nomeRuolo) { return getRuolo(nomeRuolo).getDescrizione(); }

    @GetMapping("/fazione")
    public String getFazione(@RequestParam String nomeRuolo) { return getRuolo(nomeRuolo).getFazione().toString(); }

    @GetMapping("/aura") public String getAura(@RequestParam String nomeRuolo) { return factory.getAura(nomeRuolo).toString(); }

    @GetMapping("/lune") public int getLune(@RequestParam String nomeRuolo) { return factory.getLune(nomeRuolo); }

    @GetMapping("/mistico") public boolean isMistico(@RequestParam String nomeRuolo) { return factory.isMistico(nomeRuolo); }

    private Ruolo getRuolo(String nomeRuolo) { return factory.getRuolo(nomeRuolo); }

}
