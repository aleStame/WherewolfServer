package alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche;

import alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Aura;
import alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita;
import alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Fazione;
import alessandro.stamera.wherewolfserver.classi.gestione_partita.Partita;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Categoria.UOMINI;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita.*;

public class Uomini extends Ruolo
{

    public Uomini(String nome, Fazione fazione, Aura aura, String descrizione, int lune, boolean mistico, String consigli)
    {
        super(nome, fazione, aura, descrizione, lune, mistico, UOMINI, consigli);
    }

    @Override public EsitoPartita getEsitoPartita(Partita partita)
    {
        EsitoPartita esito = super.getEsitoPartita(partita);
        if(esito == VITTORIA) esito = getEsitoPartitaConGiocatori(partita);
        return esito;
    }

    private EsitoPartita getEsitoPartitaConGiocatori(Partita partita)
    {
        EsitoPartita esito = VITTORIA;
        if(partita.isNoUomini()) esito = SCONFITTA;
        else if(!partita.isNoCreatureOmbra()) esito = getEsitoPartitaConCreatureOmbra(partita);
        return esito;
    }

    private EsitoPartita getEsitoPartitaConCreatureOmbra(Partita partita)
    {
        EsitoPartita esito = NON_FINITO;
        if(partita.getNumeroGiocatoriVivi() == 2) esito = SCONFITTA;
        return esito;
    }

}