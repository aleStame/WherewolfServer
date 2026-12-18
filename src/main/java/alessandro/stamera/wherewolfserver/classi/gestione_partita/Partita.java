package alessandro.stamera.wherewolfserver.classi.gestione_partita;

import alessandro.stamera.wherewolfserver.classi.attributi_ruolo.*;
import alessandro.stamera.wherewolfserver.classi.eccezioni.*;
import alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche.RuoliFactory;
import alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche.Ruolo;
import alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche.RuoloNullo;
import java.util.ArrayList;
import java.util.List;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Aura.BIANCA;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoAttacco.*;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoControlloSensitiva.VILLAGGIO;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita.*;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Misticismo.NON_MISTICO;
import static java.util.Arrays.stream;

public final class Partita
{

    public static final RuoliFactory FACTORY = new RuoliFactory();

    private final GiocatoriVivi vivi;

    private final Ballottaggio ballottaggio;

    private final GiocatoriEliminati eliminati;

    private final GiocatoriMortiNotte mortiNotte;

    private final List<String> votantiContadinoMostro;

    private final String[] maledettiNegromante;

    private boolean pazzoUcciso, crociataAvviata, viaggioPartito, giullareEliminato, cantoBardo, avvisoEliminazioneMaledetto;

    private int numeroNotte;

    public Partita(String[][] giocatori)
    {
        vivi = new GiocatoriVivi();
        eliminati = new GiocatoriEliminati();
        inizializzaGiocatori(giocatori);
        cantoBardo = false;
        ballottaggio = new Ballottaggio();
        mortiNotte = new GiocatoriMortiNotte();
        setPazzoUcciso(false);
        perdiProtezioniCappuccettoRosso();
        votantiContadinoMostro = new ArrayList<>();
        numeroNotte = 1;
        maledettiNegromante = new String[2];
        crociataAvviata = false;
        setViaggioPartito(false);
        controlloViaggio();
        giullareEliminato = false;
        avvisoEliminazioneMaledetto = false;
    }

    public void incrementaVoti(String nome, int numeroVoti)
    {
        if(isVivo(nome)) vivi.incrementaVoti(nome, numeroVoti);
        else incrementaVotiBallottaggio(nome, numeroVoti);
    }

    public void terminaVotazioni()
    {
        Ballottaggio temp = vivi.getBallottaggio();
        for(int i = 0; i < temp.getNumeroGiocatori(); i++)
        {
            String nome = temp.getNomeGiocatore(i);
            ballottaggio.aggiungiGiocatore(nome, temp.getGiocatore(nome));
        }
    }

    public void terminaBallottaggio()
    {
        terminaConteggioVoti();
        eliminaPerdenteBallottaggio();
        perdiProtezioniCappuccettoRosso();
    }

    public boolean isSegnalazioneBorgomastroAvvenuta()
    {
        boolean avvenuta = false;
        for(int i= 0; i < ballottaggio.getNumeroGiocatori() && !avvenuta; i++)
            avvenuta = ballottaggio.isSegnalatoBorgomastro(ballottaggio.getNomeGiocatore(i));
        return avvenuta;
    }

    public boolean isAccusato(String nome) { return ballottaggio.isPresente(nome); }

    public void segnalazioneAngeloCustode(String nome) { vivi.segnalazioneAngeloCustode(nome); }

    public void attaccoAssassino(String nome)
    {
        switch(vivi.attaccoAssassino(nome))
        {
            case RIUSCITO -> assassinioGiocatore(nome);
            case ANGELO_CUSTODE_MORTO -> gestisciAssassinioAmato();
            case MORTO -> assassinioContadinoMostro(nome);
            case ROMEO_BECCATO -> assassinioRomeoGiulietta();
            case GHOUL_MORTO -> eliminaGiocatore(getNomeGhoul());
            case GIULIETTA_BECCATA -> eliminaGiocatori(nome, getNomeRomeo());
        }
    }

    private void assassinioGiocatore(String nome)
    {
        eliminaGiocatore(nome);
        if(mortiNotte.isViaggiatore(nome)) setViaggioPartito(false);
    }

    private void assassinioRomeoGiulietta()
    {
        String nomeRomeo = getNomeRomeo(), nomeGiulietta = vivi.getNomeGiulietta();
        eliminaGiocatori(nomeGiulietta, nomeRomeo);
        throw new EccezioneAttaccoRomeoGiulietta(nomeRomeo, nomeGiulietta);
    }

    private void gestisciAssassinioAmato()
    {
        String nomeAngeloCustode = getNomeAngeloCustodeVivo();
        eliminazioneAngeloCustode();
        throw new EccezioneAssassinoAmato(vivi.getNomeAmato(), vivi.getNomeAssassino(), nomeAngeloCustode);
    }

    public boolean isEliminato(String nome) { return eliminati.isPresente(nome); }

    public boolean isVivo(String nome) { return vivi.isPresente(nome); }

    public void attaccoLupi(String tipoLupo, String nome)
    {
        gestisciEccezioniAttaccoLupi();
        String nomeLupo = getNomeGiocatoreLupo(tipoLupo);
        switch(attaccoLupi(getGiocatore(nomeLupo).getRuolo(), nome))
        {
            case LADRA_BECCATA -> throw new EccezioneRuoloProtetto("Ladra", nome);
            case RIUSCITO, TROVATO_POSSEDUTO -> uccisioneGiocatore(nome);
            case MORTO -> doppiaEliminazione(nomeLupo, nome);
            case FALLITO, STREGATO_BECCATO -> nessunaEliminazione(nomeLupo, nome);
            case NONNA_BECCATA -> lupizzazioneNonna(nome, nomeLupo, tipoLupo);
            case CONTADINO_LUPO_BECCATO -> throw new EccezioneContadinoLupo(nome, getFazione(nomeLupo).toString());
            case ANGELO_CUSTODE_MORTO -> eccezioneMorteAngeloCustode(tipoLupo, nome, nomeLupo);
            case ULTIMO_LUPO_SVEGLIA_CAPPUCCETTO_ROSSO -> gestioneCappuccettoRosso(tipoLupo, nome, nomeLupo);
            case ULTIMO_LUPO_UCCIDE_CAPPUCCETTO_ROSSO -> eccezioneEliminazioneCappuccettoRosso(tipoLupo, nome, nomeLupo);
            case GIULIETTA_BECCATA -> doppiaEliminazione(nome, getNomeRomeo());
            case ROMEO_BECCATO -> throw new EccezioneAttaccoGiocatoreProtetto(true, nome);
            case EREMITA_BECCATO -> throw new EccezioneRuoloProtetto(tipoLupo, nomeLupo, "Eremita", nome);
            case TRADITORE_BECCATO -> throw new EccezioneTraditoreColpito(nome);
        }
    }

    private void uccisioneGiocatore(String nome)
    {
        eliminaGiocatore(nome);
        if(mortiNotte.isPazzo(nome)) setPazzoUcciso(true);
    }

    public void segnalazioneInquisitore(String nome) { vivi.segnalazioneInquisitore(nome); }

    public boolean isViaggioPartito() { return viaggioPartito; }

    public boolean isViaggiatoreAmato() { return false; }

    public boolean isSoloGuardie() { return controllaNumeroGuardie(getNumeroGiocatoriVivi()); }

    public boolean isNoGuardie() { return controllaNumeroGuardie(0); }

    public boolean isNoCreatureOmbra() { return getNumeroCreatureOmbraVive() == 0; }

    public boolean isNoUomini()
    {
        return getNumeroCreatureOmbraVive() + getNumeroSenzaFazioneVivi() == getNumeroGiocatoriVivi();
    }

    public int getNumeroCreatureOmbraVive() { return vivi.getNumeroCreatureOmbra(); }

    public Aura controlloVeggente(String nome)
    {
        Aura risultato = vivi.controlloVeggente(nome);
        cantoBardo = (vivi.isBardoPresente() && risultato == BIANCA);
        return risultato;
    }

    public boolean getCantoBardo()
    {
        boolean risultato = cantoBardo;
        cantoBardo = false;
        return risultato;
    }

    public int getNumeroCriminali() { return vivi.getNumeroCriminali(); }

    public boolean isNoGiocatoriVivi() { return confrontaValori(getNumeroGiocatoriVivi(), 0); }

    public boolean isNegromantePresente() { return vivi.isNegromantePresente(); }

    public EsitoPartita isNegromanteVincitore()
    {
        EsitoPartita esito = SCONFITTA;
        if(vivi.isNegromantePresente()) esito = getEsitoPartitaNegromante();
        return esito;
    }

    public boolean isMisticiPresenti() { return vivi.getNumeroMistici() > 0; }

    public void segnalazioneOratore(String nome) { ballottaggio.segnalazioneOratore(nome); }

    public void segnalazioneBorgomastro(String nome) { ballottaggio.segnalazioneBorgomastro(nome); }

    public void segnalazioneBracconiere() { vivi.utilizzaPotereBracconiere(); }

    public void progenizzazioneNosferatu(String nome)
    {
        String nomeNosferatu = vivi.getNomeNosferatu();
        switch(attaccoNosferatu(nome))
        {
            case RIUSCITO -> nosferatizzazione(nome);
            case MORTO -> morteNosferatu(nome);
            case GHOUL_MORTO -> gestioneMorteGhoul(nome, nomeNosferatu);
            case TROVATO_POSSEDUTO -> gestionePosseduto(nome, nomeNosferatu);
            case ROMEO_BECCATO -> throw new EccezioneProgenizzazioneGiocatoreProtetto(nome, "Giulietta", nomeNosferatu);
            case STREGATO_BECCATO -> throw new EccezioneProgenizzazioneGiocatoreProtetto(nome, "Strega", nomeNosferatu);
            case ANGELO_CUSTODE_MORTO -> morteAngeloCustodeDopoProgenizzazione(nome, "Nosferatu", nomeNosferatu);
        }
    }

    public int getNumeroSenzaFazioneVivi() { return vivi.getNumeroSenzaFazione(); }

    public int getNumeroLupiBrancoVivi() { return vivi.getNumeroLupiBranco(); }

    public void gildata(String nome)
    {
        EsitoAttacco esito = vivi.gildata(nome);
        if(esito != RIUSCITO) gestioneAttaccoNonRiuscito(nome, esito);
    }

    public int getNumeroGiocatoriVivi() { return vivi.getNumeroGiocatori(); }

    public void riconosciNegromante() { vivi.riconosciNegromante(); }

    public boolean isCrociataAvviata() { return crociataAvviata; }

    public void guarisci(String nome)
    {
        switch(guarigione(nome))
        {
            case GUARITORE_MALEDETTO -> maledizioneGuaritore();
            case GUARITORE_MORTO -> eliminaGuaritore();
            case VIAGGIATORE_GUARITO -> controlloViaggio();
        }
    }

    public void incrementaVotiContadinoMostro(String nome)
    {
        votantiContadinoMostro.add(nome);
        String nomeContadino = ballottaggio.getNomeContadinoMostro();
        ballottaggio.annullaVoti(nomeContadino);
        incrementaVoti(nomeContadino, votantiContadinoMostro.size());
    }

    public String[] getVotatiContadinoMostro() { return votantiContadinoMostro.toArray(new String[0]); }

    public void segnalazioneBoia(String nome) { ballottaggio.segnalazioneBoia(nome); }

    public void contrattaccoContadinoMostro(String nome)
    {
        eliminazioneGiocatoriContrattaccoContadinoMostro(nome);
        votantiContadinoMostro.clear();
        confermaEliminazioneMortiNotte();
    }

    private void eliminazioneGiocatoriContrattaccoContadinoMostro(String nome)
    {
        if(vivi.isGiulietta(nome)) eliminaGiocatori(nome, getNomeRomeo());
        else if(isRomeo(nome)) eliminaGiocatori(nome, vivi.getNomeGiulietta());
        else eliminazioneSingoloGiocatoreContrattaccoContadinoMostro(nome);
    }

    private void eliminazioneSingoloGiocatoreContrattaccoContadinoMostro(String nome)
    {
        if(vivi.isViaggiatore(nome)) setViaggioPartito(false);
        eliminaGiocatore(nome);
    }

    public int getNumeroNotte() { return numeroNotte; }

    public void terminaNotte()
    {
        controlloViaggiatore();
        confermaEliminazioneMortiNotte();
        controlloAngeloCustodeAmato();
        numeroNotte++;
        controlloViaggio();
    }

    public boolean isRomeoGiuliettaPresenti() { return isRomeoPresente() && isGiuliettaPresente(); }

    public boolean isPazzoUcciso() { return pazzoUcciso; }

    public boolean isAngeloCustodePresente() { return vivi.isAngeloCustodePresente(); }

    public boolean isPossedutoPresente() { return vivi.isPossedutoPresente(); }

    private EsitoGuarigione guarigione(String nome)
    {
        EsitoGuarigione esito = mortiNotte.guarigione(nome);
        aggiungiGiocatoreVivo(nome, getGiocatore(nome));
        mortiNotte.eliminaGiocatore(nome);
        return esito;
    }

    private void controlloViaggio() { if(isViaggioPronto()) setViaggioPartito(true); }

    private void controlloAngeloCustodeAmato() { if(isAmatoSenzaAngelo()) perditaProtezioniAmato(); }

    private void controlloViaggiatore() { if(isViaggioPartito()) eliminaViaggiatore(); }

    private boolean isViaggioPronto() { return getNumeroGiocatoriVivi() <= 6 && isViaggiatorePresente(); }

    private boolean isViaggiatorePresente() { return getPosizioneViaggiatore() != -1; }

    private void eliminaViaggiatore() { eliminaGiocatore(getNomeViaggiatore()); }

    private void setViaggioPartito(boolean viaggioPartito) { this.viaggioPartito = viaggioPartito; }

    private String getNomeViaggiatore() { return getNomeGiocatoreVivo(getPosizioneViaggiatore()); }

    private int getPosizioneViaggiatore()
    {
        int posizione = -1;
        for(int i = 0; i < getNumeroGiocatoriVivi() && posizione == -1; i++) if(vivi.isViaggiatore(getNomeGiocatoreVivo(i))) posizione = i;
        return posizione;
    }

    private void gestioneCappuccettoRosso(String tipoLupo, String nome, String nomeLupo)
    {
        if(isProtettoDaAngeloCustode(nome)) gestisciCappuccettoRossoAmato(tipoLupo, nome, nomeLupo);
        else throw new EccezioneCappuccettoRosso(tipoLupo, nomeLupo, nome);
    }

    private boolean isProtettoDaAngeloCustode(String nome) { return isAmato(nome) && vivi.isAngeloCustodePresente(); }

    private void gestisciCappuccettoRossoAmato(String tipoLupo, String nome, String nomeLupo)
    {
        String nomeAngeloCustode = getNomeAngeloCustodeVivo();
        eliminaGiocatore(nomeAngeloCustode);
        throw new EccezioneCappuccettoRosso(tipoLupo, nomeLupo, nome, nomeAngeloCustode);
    }

    private String getNomeRomeo() { return vivi.getNomeRomeo(); }

    private void eliminaPerdenteBallottaggio() { try { eliminaPerdente(); } finally { svuotaBallottaggio(); } }

    private void terminaConteggioVoti()
    {
        for(int i = 0; i < ballottaggio.getNumeroGiocatori(); i++) terminaConteggioVoti(ballottaggio.getNomeGiocatore(i));
    }

    private void terminaConteggioVoti(String nome)
    {
        if(ballottaggio.isSegnalatoBorgomastro(nome)) gestisciSegnalazioneBorgomastro(nome);
    }

    private void gestisciSegnalazioneBorgomastro(String nome)
    {
        int numeroVoti = getNumeroRuoliCittaPresenti();
        if(ballottaggio.isContadinoMostro(nome)) numeroVoti = 1;
        ballottaggio.incrementaVoti(nome, numeroVoti);
    }

    private void perditaProtezioniAmato() { getGiocatoreAmato().perdiProtezioni(); }

    private boolean isAmatoSenzaAngelo() { return eliminati.isAngeloCustodePresente() && isAmatoVivo(); }

    private Giocatore getGiocatoreAmato() { return getGiocatore(vivi.getNomeAmato()); }

    public Misticismo controlloMago(String nome)
    {
        Misticismo misticismo = eseguiControlloMago(nome);
        gestisciInterazioniMago(nome);
        return misticismo;
    }

    public void attaccoNegromante(String nome)
    {
        String nomeNegromante = getNomeNegromante();
        switch(vivi.attaccoNegromante(nome))
        {
            case MORTO -> eliminaGiocatore(nomeNegromante);
            case FALLITO -> throw new IllegalStateException("Scegli un'altra persona da attaccare.");
            case ROMEO_BECCATO -> throw new EccezioneNegromanteControRomeo(nome);
            case RIUSCITO, MEGERA_BECCATA -> maledettiNegromante[getPosizioneLiberaMaledettiNegromante()] = nome;
            case EREMITA_BECCATO -> throw new EccezioneNegromanteControEremita(nome, nomeNegromante);
        }
    }

    public void segnalazioneAzzeccagarbugli(String nome) { vivi.segnalazioneAzzeccagarbugli(nome); }

    public boolean isLupoBranco(String nome) { return vivi.isLupoBranco(nome); }

    public boolean isLupoReietto(String nome) { return getGiocatore(nome).getRuolo().isLupoReietto(); }

    public boolean isLupoSolitario(String nome) { return getGiocatore(nome).getRuolo().isLupoSolitario(); }

    private void eccezioneEliminazioneCappuccettoRosso(String tipoLupo, String nome, String nomeLupo)
    {
        eliminaGiocatore(nome);
        throw new EccezioneCappuccettoRosso(tipoLupo, nomeLupo, nome);
    }

    private void eccezioneMorteAngeloCustode(String tipoLupo, String nome, String nomeLupo)
    {
        eliminazioneAngeloCustode();
        String nomeRuolo = getNomeRuolo(nome), nomeAngelo = mortiNotte.getNomeAngeloCustode();
        if(nomeRuolo.equals(tipoLupo)) throw new EccezioneAttaccoAmato(tipoLupo, nomeLupo, nomeAngelo);
        else throw new EccezioneAttaccoAmato(tipoLupo, nomeLupo, nomeRuolo, nome, nomeAngelo);
    }

    private void gestisciEccezioniAttaccoLupi()
    {
        if(pazzoUcciso) throw new IllegalStateException("Il Pazzo è morto. L'attacco dei lupi non può essere eseguito.");
    }

    private void nosferatizzazione(String nome)
    {
        boolean esito = mortiNotte.isAngeloCustode(nome);
        risorgiGiocatore(nome);
        if(esito) vivi.resettaAmato();
    }

    private EsitoAttacco attaccoNosferatu(String nomeVittima)
    {
        EsitoAttacco esito = mortiNotte.progenizzazioneNosferatu(nomeVittima);
        if(esito == MORTO)
        {
            if(isGhoulPresente()) esito = GHOUL_MORTO;
            else if(mortiNotte.isCacciatoreDiVampiri(nomeVittima) && isAngeloCustodePresente() && isAmato(getNomeNosferatu()))
                esito = ANGELO_CUSTODE_MORTO;
        }
        return esito;
    }

    private void lupizzazioneNonna(String nomeNonna, String nomeLupo, String tipoLupo)
    {
        vivi.eliminaGiocatore(nomeLupo);
        eliminati.aggiungiGiocatore(nomeLupo, new Giocatore(RuoloNullo.getInstance()));
        if(vivi.isCacciatorePresente()) getGiocatoreCacciatore().aggiungiProtezione(getGiocatore(nomeNonna).getRuolo());
        throw new EccezioneNonnaBeccata(nomeLupo, tipoLupo, nomeNonna);
    }

    private Giocatore getGiocatoreCacciatore() { return getGiocatore(vivi.getNomeCacciatore()); }

    private void nessunaEliminazione(String nomeLupo, String nome)
    {
        if(!vivi.isStregato(nome)) gestisciEccezioniCacciatoreNonProtetto(nomeLupo, nome);
        else throw new EccezioneAttaccoGiocatoreProtetto(false, nome);
    }

    private void gestisciEccezioniCacciatoreNonProtetto(String nomeLupo, String nome)
    {
        if(isPotereBracconiereUtilizzato()) gestisciPotereBracconiere(nome);
        else if(vivi.isCacciatore(nome)) gestisciEccezioneCacciatore(nomeLupo, nome);
        else if(vivi.isLupo(nome)) throw new EccezioneRuoloProtetto(getNomeRuolo(nomeLupo), nomeLupo, getNomeRuolo(nome), nome);
        else if(vivi.isCappuccettoRosso(nome)) throw new EccezioneCappuccettoRossoNonna(vivi.getNomeNonna(), vivi.getNomeCappuccettoRosso());
    }

    private void gestisciPotereBracconiere(String nome)
    {
        riabilitaPotereBracconiere();
        throw new EccezioneBracconiere(vivi.getNomeBracconiere(), nome);
    }

    private void gestisciEccezioneCacciatore(String nomeLupo, String nome)
    {
        if(vivi.isLupoExNonna(nomeLupo)) throw new EccezioneCacciatore(nome);
        else if(isRimastoUltimoLupoBranco()) throw new EccezioneCacciatore(nomeLupo, nome);
        else throw new EccezioneAttaccoGiocatoreProtetto(isRomeo(nome), nome);
    }

    private void gestisciInterazioniMago(String nome)
    {
        if(vivi.isMegera(nome)) malediciMago();
        else if(morteMagoConContadinoMostro(nome)) eliminaMago();
    }

    private void eliminaMago() { eliminaGiocatore(getNomeMagoVivo()); }

    private boolean morteMagoConContadinoMostro(String nome) { return vivi.isContadinoMostro(nome) && !isPrimaNotte(); }

    private boolean isPrimaNotte() { return getNumeroNotte() == 1; }

    private String getNomeMagoVivo() { return vivi.getNomeMago(); }

    private int getPosizioneLiberaMaledettiNegromante()
    {
        int posizione = 0;
        if(maledettiNegromante[posizione] != null) posizione = 1;
        return posizione;
    }

    public void romeizzazione(String nome)
    {
        vivi.romeizzazione(nome);
        if(isRomeo(nome)) vivi.aggiungiProtezioneCreatureOmbra(nome);
    }

    public EsitoControlloSensitiva controlloSensitiva(String nome)
    {
        EsitoControlloSensitiva esito = vivi.controlloSensitiva(nome);
        if(esito == VILLAGGIO)
        {
            cantoBardo = (vivi.isBardoPresente());
            conseguenzeControlloMegera(nome);
        }
        return esito;
    }

    private void conseguenzeControlloMegera(String nome)
    {
        if(vivi.isMegera(nome)) maledizioneSensitiva();
        if(isSensitivaEliminabile(nome)) eliminaSensitiva();
    }

    private void maledizioneSensitiva() { maledizione(vivi.getNomeSensitiva()); }

    private boolean isSensitivaEliminabile(String nome) { return isPrimaNotte() || vivi.isContadinoMostro(nome); }

    private void eliminaSensitiva() { eliminaGiocatore(vivi.getNomeSensitiva()); }

    public String getNomeGiocatoreVivo(int posizione) { return vivi.getNomeGiocatore(posizione); }

    public boolean isGhoulVivo(String nome) { return vivi.isGhoul(nome); }

    public boolean isNosferatuVivo(String nome) { return vivi.isNosferatu(nome); }

    public boolean isProgenieNosferatuViva(String nome) { return vivi.isProgenieNosferatu(nome); }

    public boolean isProgenieVampiroViva(String nome) { return vivi.isProgenieVampiro(nome); }

    public boolean isLupoReiettoVivo() { return vivi.isLupoReiettoPresente(); }

    public boolean isLupoAttaccanteVivo() { return vivi.isCapoBrancoPresente() || vivi.isLupoBrancoPresente(); }

    public boolean isCriminaliPresenti() { return getNumeroCriminali() > 0; }

    public boolean isAmatoVivo() { return vivi.isAmatoPresente(); }

    public boolean isFazioneNosferatu(String nome)
    {
        boolean esito = false;
        if(isVivo(nome)) esito = vivi.isFazioneNosferatu(nome);
        return esito;
    }

    public boolean isFazioneVampiro(String nome)
    {
        boolean esito = false;
        if(isVivo(nome)) esito = vivi.isFazioneVampiro(nome);
        return esito;
    }

    public boolean isNosferatuVincitore()
    {
        boolean esito = false;
        if(isNosferatuPresente()) esito = verificaVittoriaNosferatu();
        return esito;
    }

    public boolean isVampiroVincitore()
    {
        boolean esito = false;
        if(isVampiroPresente()) esito = verificaVittoriaVampiro();
        return esito;
    }

    private boolean isNosferatuPresente() { return vivi.isNosferatuPresente() || eliminati.isNosferatuPresente(); }

    private boolean isVampiroPresente() { return vivi.isVampiroPresente() || eliminati.isVampiroPresente(); }

    public Aura controlloMedium(String nome) { return eliminati.controlloMedium(nome); }

    public void attaccoVampiro(String nome)
    {
        String nomeVampiro = getNomeVampiroVivo(), nomeRomeo = "";
        if(isGiuliettaConRomeo(nome)) nomeRomeo = getNomeRomeo();
        switch(vivi.attaccoVampiro(nome))
        {
            case FALLITO -> gestioneVampirizzazioneFallita(nome, nomeVampiro);
            case MORTO -> gestioneMorteVampiro(nome);
            case TROVATO_POSSEDUTO -> gestionePosseduto(nome, nomeVampiro);
            case GHOUL_MORTO -> gestioneMorteGhoul(nome, nomeVampiro);
            case GIULIETTA_BECCATA -> vampirizzazioneGiulietta(nomeRomeo);
            case ANGELO_CUSTODE_MORTO -> morteAngeloCustodeDopoProgenizzazione(nome, "Vampiro", nomeVampiro);
        }
    }

    public boolean isMaledetto(String nome) { return vivi.isMaledetto(nome); }

    public void passaPosseduto(String nome)
    {
        String nomePosseduto = mortiNotte.getNomePosseduto();
        switch(vivi.passaPosseduto(nome))
        {
            case STREGATO_BECCATO ->
                throw new EccezioneAttaccoPossedutoNonRiuscito("Strega", nome, getNomeRuolo(nome), nomePosseduto);
            case LADRA_BECCATA -> throw new IllegalArgumentException("Impossibile possedere " + nome + ".");
            case ROMEO_BECCATO ->
                throw new EccezioneAttaccoPossedutoNonRiuscito("Giulietta", nome, getNomeRuolo(nome), nomePosseduto);
            case PRETE_BECCATO -> throw new IllegalArgumentException("Impossibile possedere il Prete.");
            case RIUSCITO -> gestionePassaggioPossedutoRiuscito(nome);
        }
    }

    public boolean isPosseduto(String nome) { return getGiocatore(nome).getRuolo().isPosseduto(); }

    public void protezioneStrega(String nome)
    {
        vivi.protezioneStrega(nome);
        if(vivi.isContadinoMostro(nome)) protezioneContadinoMostroStrega();
        else if(vivi.isMegera(nome)) maledizione(getNomeStrega());
    }

    public boolean isProgenieNosferatuAssenti()
    {
        boolean assente = true;
        for(int i = 0; i < getNumeroGiocatoriVivi() && assente; i++) assente = !isProgenieNosferatuViva(getNomeGiocatoreVivo(i));
        return assente;
    }

    public boolean isProgenieVampiroAssenti()
    {
        boolean assente = true;
        for(int i = 0; i < getNumeroGiocatoriVivi() && assente; i++) assente = !isProgenieVampiroViva(getNomeGiocatoreVivo(i));
        return assente;
    }

    public boolean isNosferatuAssente() { return !vivi.isNosferatuPresente(); }

    public boolean isVampiroAssente() { return !vivi.isVampiroPresente(); }

    public boolean isCapoBranco(String nome) { return vivi.getGiocatore(nome).getRuolo().isCapoBranco(); }

    public Aura getAura(String nome) { return getGiocatore(nome).controlloVeggente(); }

    public Fazione getFazione(String nome) { return getGiocatore(nome).getFazione(); }

    public boolean isAmato(String nome) { return getGiocatore(nome).isAmato(); }

    public boolean isPotereBracconiereUtilizzato() { return vivi.isPotereBracconiereUtilizzato(); }

    public void utilizzaPotereBracconiere() { vivi.utilizzaPotereBracconiere(); }

    public void riabilitaPotereBracconiere() { vivi.riabilitaPotereBracconiere(); }

    public boolean isGiuliettaPresente() { return vivi.isGiuliettaPresente(); }

    public EsitoPartita getEsitoPartitaGiocatore(String nome)
    {
        EsitoPartita esito;
        if(isVivo(nome)) esito = vivi.getEsitoPartita(nome, this);
        else if(isEliminato(nome)) esito = eliminati.getEsitoPartita(nome, this);
        else esito = mortiNotte.getEsitoPartita(nome, this);
        return esito;
    }

    public boolean isRomeoPresente() { return vivi.isRomeoPresente(); }

    public boolean isVampiroSconfitto() { return isVampiroAssente() && isProgenieVampiroAssenti(); }

    public boolean isNosferatuSconfitto() { return isNosferatuAssente() && isProgenieNosferatuAssenti(); }

    public boolean isGiullareVincitore() { return giullareEliminato; }

    public boolean isAmantiPresenti() { return isGiuliettaPresente() || isAngeloCustodePresente() || isAmatoVivo(); }

    public boolean isRomeo(String nome) { return vivi.isRomeo(nome); }

    public boolean getAvvisoEliminazioneMaledetto()
    {
        boolean risultato = avvisoEliminazioneMaledetto;
        avvisoEliminazioneMaledetto = false;
        return risultato;
    }

    private void morteAngeloCustodeDopoProgenizzazione(String nome, String nomeRuoloProgenizzatore, String nomeProgenizzatore)
    {
        String nomeAngeloCustode = getNomeAngeloCustodeVivo();
        eliminazioneAngeloCustode();
        throw new EccezioneMorteProgenizzatoreConAngeloCustode
        (
            getNomeRuolo(nome), nome, nomeAngeloCustode, nomeRuoloProgenizzatore, nomeProgenizzatore
        );
    }

    private void vampirizzazioneGiulietta(String nomeRomeo)
    {
        if(vivi.isStregato(nomeRomeo)) vivi.aggiungiProtezioneCreatureOmbra(nomeRomeo);
        throw new EccezioneVampirizzazioneGiulietta(vivi.getNomeGiulietta(), nomeRomeo);
    }

    private void protezioneContadinoMostroStrega()
    {
        String nomeStrega = getNomeStrega();
        eliminaGiocatore(nomeStrega);
        throw new EccezioneProtezioneContadinoMostro(nomeStrega, vivi.getNomeContadinoMostro());
    }

    private String getNomeStrega() { return vivi.getNomeStrega(); }

    private void gestionePassaggioPossedutoRiuscito(String nome)
    {
        if(vivi.isAngeloCustode(nome)) annullaProtezioneAngeloCustode();
        possessione(nome);
    }

    private void gestioneVampirizzazioneFallita(String nome, String nomeVampiro)
    {
        if(isRomeo(nome)) throw new EccezioneVampirizzazioneFallita(nome, nomeVampiro, "Giulietta");
        else if(vivi.isStregato(nome)) throw new EccezioneVampirizzazioneFallita(nome, nomeVampiro, "Strega");
        else throw new EccezioneVampirizzazioneFallita(nome, nomeVampiro);
    }

    private void possessione(String nome) { getGiocatore(nome).cambiaRuolo(getPossedutoMortoNotte()); }

    private void annullaProtezioneAngeloCustode() { getGiocatoreAmato().annullaProtezioneAngeloCustode(); }

    private Ruolo getPossedutoMortoNotte() { return getGiocatorePossedutoMorto().getRuolo(); }

    private Giocatore getGiocatorePossedutoMorto() { return getGiocatore(mortiNotte.getNomePosseduto()); }

    private void gestionePosseduto(String nomePosseduto, String nomeProgenizzatore)
    {
        if(vivi.isVampiro(nomeProgenizzatore)) eliminaGiocatori(nomePosseduto);
        eccezioneProgenizzazionePosseduto(nomePosseduto, nomeProgenizzatore);
    }

    private void eccezioneProgenizzazionePosseduto(String nomePosseduto, String nomeProgenizzatore)
    {
        String ruoloProgenizzatore = getNomeRuolo(nomeProgenizzatore);
        possessione(nomeProgenizzatore);
        confermaEliminazioneMortiNotte();
        throw new EccezioneProgenizzazionePosseduto(ruoloProgenizzatore, nomeProgenizzatore, nomePosseduto);
    }

    private boolean verificaVittoriaNosferatu() { return isPartitaVinta(getNosferatu()); }

    private boolean verificaVittoriaVampiro() { return isPartitaVinta(getVampiro()); }

    private Ruolo getNosferatu() { return getGiocatoreNosferatu().getRuolo(); }

    private Ruolo getVampiro() { return getGiocatoreVampiro().getRuolo(); }

    private Giocatore getGiocatoreNosferatu() { return getGiocatore(getNomeNosferatu()); }

    private Giocatore getGiocatoreVampiro() { return getGiocatore(getNomeVampiroVivo()); }

    private String getNomeNosferatu()
    {
        String risultato;
        if(vivi.isNosferatuPresente()) risultato = vivi.getNomeNosferatu();
        else risultato = eliminati.getNomeNosferatu();
        return risultato;
    }

    private void malediciMago() { maledizione(getNomeMagoVivo()); }

    private Misticismo eseguiControlloMago(String nome)
    {
        Misticismo misticismo = vivi.controlloMago(nome);
        String nomeMago = getNomeMagoVivo();
        if(isMaledetto(nomeMago)) misticismo = NON_MISTICO;
        return misticismo;
    }

    private void maledizioneGuaritore() { maledizione(vivi.getNomeGuaritore()); }

    private void maledizione(String nome) { vivi.maledizione(nome); }

    private void gestioneMorteGhoul(String nomeVittima, String nomeProgenizzatore)
    {
        String nomeGhoul = vivi.getNomeGhoul();
        eliminaGhoul();
        throw new EccezioneProgenizzazioneNonRiuscitaConGhoul(getNomeRuolo(nomeVittima), nomeVittima, getNomeRuolo(nomeProgenizzatore), nomeGhoul);
    }

    private void gestioneMorteVampiro(String nomeLupo)
    {
        String nomeVampiro = getNomeVampiroVivo();
        eliminaGiocatori(nomeVampiro);
        throw new EccezioneMorteProgenizzatore(getNomeRuolo(nomeVampiro), getNomeRuolo(nomeLupo), nomeLupo, nomeVampiro);
    }

    private String getNomeRuolo(String nome)
    {
        String risultato;
        if(isVivo(nome)) risultato = getNomeRuoloVivo(nome);
        else risultato = getNomeRuoloMorto(nome);
        return risultato;
    }

    private String getNomeVampiroVivo() { return vivi.getNomeVampiro(); }

    private String getNomeRuoloVivo(String nomeVittima) { return vivi.getNomeRuolo(nomeVittima); }

    private void gestioneAttaccoNonRiuscito(String nome, EsitoAttacco esito)
    {
        switch(esito)
        {
            case FALLITO -> throw new EccezioneGildata(nome);
            case MORTO -> gestioneMorteCapoGilda(nome);
        }
    }

    private void gestioneMorteCapoGilda(String nome)
    {
        String nomeCapoGilda = vivi.getNomeCapoGilda();
        eliminaGiocatore(nomeCapoGilda);
        throw new EccezioneGildata(nome, nomeCapoGilda);
    }

    private boolean isPartitaVinta(Ruolo ruolo) { return ruolo.getEsitoPartita(this) == VITTORIA; }

    private void eliminaGhoul() { eliminaGiocatore(getNomeGhoul()); }

    private void inizializzaGiocatori(String[][] giocatori)
    {
        stream(giocatori).forEach(giocatore -> aggiungiGiocatoreVivo(giocatore[0], new Giocatore(FACTORY.getRuolo(giocatore[1]))));
    }

    private void confermaEliminazioneMortiNotte()
    {
        for(String nome : getNomiMortiNotte()) confermaEliminazioneMortoNotte(nome);
        perdiProtezioniCappuccettoRosso();
    }

    private String[] getNomiMortiNotte()
    {
        String[] nomi = new String[mortiNotte.getNumeroGiocatori()];
        for(int i = 0; i < nomi.length; i++) nomi[i] = mortiNotte.getNomeGiocatore(i);
        return nomi;
    }

    private void confermaEliminazioneMortoNotte(String nome)
    {
        eliminazioneDefinitivaGiocatore(nome);
        conseguenzeEliminazioni(nome);
        eliminaGiocatoreMortoNotte(nome);
    }

    private void conseguenzeEliminazioni(String nome)
    {
        if(eliminati.isMegera(nome)) annullaMaledizioniMegera();
        else if(eliminati.isNegromante(nome)) annullaMaledizioniNegromante();
        else if(isCrociataPronta(nome)) crociataAvviata = true;
    }

    private boolean isCrociataPronta(String nome) { return eliminati.isInquisitore(nome) && vivi.isTemplarePresente(); }

    private void annullaMaledizioniMegera()
    {
        for(int i = 0; i < getNumeroGiocatoriVivi(); i++) annullaMaledizioneMegera(getNomeGiocatoreVivo(i));
    }

    private void annullaMaledizioneMegera(String nome)
    {
        if(isMaledettoNonNegromante(nome)) vivi.annullaMaledizione(nome);
    }

    private boolean isMaledettoNonNegromante(String nome) { return isMaledetto(nome) && !isMaledettoNegromante(nome); }

    private boolean isMaledettoNegromante(String nome) { return stream(maledettiNegromante).toList().contains(nome); }

    private void annullaMaledizioniNegromante()
    {
        for(String nomeMaledetto : maledettiNegromante) if(nomeMaledetto != null) vivi.annullaMaledizione(nomeMaledetto);
    }

    private void eliminaGuaritore() { eliminaGiocatore(vivi.getNomeGuaritore()); }

    private void morteNosferatu(String nomeVittima)
    {
        String nomeNosferatu = vivi.getNomeNosferatu(), ruoloProgenizzatore = getNomeRuolo(nomeNosferatu), ruoloMorto = getNomeRuolo(nomeVittima);
        controlliMorteNosferatu(nomeVittima, nomeNosferatu);
        throw new EccezioneMorteProgenizzatore(ruoloProgenizzatore, ruoloMorto, nomeVittima, nomeNosferatu);
    }

    private String getNomeRuoloMorto(String nomeVittima) { return mortiNotte.getNomeRuolo(nomeVittima); }

    private void controlliMorteNosferatu(String nome, String nomeVittima)
    {
        eliminaGiocatore(nomeVittima);
        if(isResurrezionePossibile(nome)) risorgiGiocatore(nome);
    }

    private boolean isResurrezionePossibile(String nome)
    {
        return isMortoContadinoMostroNonRomeo(nome) || mortiNotte.isLupo(nome);
    }

    private boolean isMortoContadinoMostroNonRomeo(String nome)
    {
        return mortiNotte.isContadinoMostro(nome) && !mortiNotte.isRomeo(nome);
    }

    private String getNomeGhoul() { return vivi.getNomeGhoul(); }

    private boolean isGhoulPresente() { return vivi.isGhoulPresente(); }

    private void perdiProtezioniCappuccettoRosso()
    {
        if(isCappuccettoRossoSenzaNonna()) vivi.annullaProtezioniCappuccettoRosso();
    }

    private boolean isCappuccettoRossoSenzaNonna()
    {
        return vivi.isCappuccettoRossoPresente() && !vivi.isNonnaPresente();
    }

    private void risorgiGiocatore(String nome)
    {
        aggiungiGiocatoreVivo(nome, getGiocatore(nome));
        eliminaGiocatoreMortoNotte(nome);
    }

    private EsitoAttacco attaccoLupi(Ruolo ruolo, String nome)
    {
        EsitoAttacco esito = vivi.attaccoLupi(ruolo, nome);
        if(isPotereBracconiereUtilizzato()) esito = FALLITO;
        if(esito == RIUSCITO && isProtezioneUltimoLupoAttiva()) esito = MORTO;
        return esito;
    }

    private boolean isProtezioneUltimoLupoAttiva() { return vivi.isCacciatorePresente() && isRimastoUltimoLupoBranco(); }

    private boolean isRimastoUltimoLupoBranco() { return vivi.getNumeroLupiBranco() == 1; }

    private void doppiaEliminazione(String nomeLupo, String nomeVittima)
    {
        eliminaGiocatori(nomeLupo, nomeVittima);
        if(mortiNotte.isContadino(nomeVittima))
            throw new EccezioneAttaccoContadino(mortiNotte.getTipoContadino(nomeVittima), nomeVittima, nomeLupo);
    }

    private String getNomeGiocatoreLupo(String tipoLupo) { return getNomeGiocatoreVivo(getPosizioneLupo(tipoLupo)); }

    private int getPosizioneLupo(String tipoLupo)
    {
        int posizione = -1;
        for(int i = 0; i < getNumeroGiocatoriVivi() && posizione == -1; i++) if(getNomeRuolo(getNomeGiocatoreVivo(i)).equals(tipoLupo))
            posizione = i;
        return posizione;
    }

    private void incrementaVotiBallottaggio(String nome, int numeroVoti)
    {
        ballottaggio.incrementaVoti(nome, numeroVoti);
    }

    private int getNumeroRuoliCittaPresenti() { return vivi.getNumeroRuoliCitta() + ballottaggio.getNumeroRuoliCitta(); }

    private void svuotaBallottaggio()
    {
        for(int i = 0; i < ballottaggio.getNumeroGiocatori(); i++) terminaBallottaggio(ballottaggio.getNomeGiocatore(i));
    }

    private void eliminaPerdente()
    {
        String nome = ballottaggio.getNomeGiocatorePerdente();
        if(isEccezioneOratore(nome))
            throw new EccezioneRogoSaltato();
        eliminaPerdente(nome);
    }

    private void eliminaPerdente(String nome)
    {
        terminaBallottaggio(nome);
        eliminazioneDefinitivaGiocatore(nome);
        sistemazioneEliminazioniRomeoGiulietta(nome);
        vivi.eliminaGiocatore(nome);
        perdiProtezioniCappuccettoRosso();
    }

    private void sistemazioneEliminazioniRomeoGiulietta(String nome)
    {
        if(isRomeoProtettoDaGiulietta(nome)) eliminaGiulietta();
        else if(isGiuliettaConRomeo(nome)) eliminaRomeo();
    }

    private boolean isGiuliettaConRomeo(String nome) { return vivi.isGiulietta(nome) && vivi.isRomeoPresente(); }

    private boolean isRomeoProtettoDaGiulietta(String nome) { return isRomeo(nome) && isGiuliettaPresente(); }

    private void eliminaRomeo() { eliminaGiocatore(getNomeRomeo()); }

    private void eliminaGiulietta() { eliminaGiocatore(vivi.getNomeGiulietta()); }

    private boolean isEccezioneOratore(String nome) { return ballottaggio.isCitta(nome) && isOratorePresente(); }

    private boolean isOratorePresente() { return vivi.isOratorePresente() || ballottaggio.isOratorePresente(); }

    private void terminaBallottaggio(String nome)
    {
        aggiungiGiocatoreVivo(nome, ballottaggio.getGiocatore(nome));
        ballottaggio.eliminaGiocatore(nome);
        perdiProtezioniCappuccettoRosso();
    }

    private void aggiungiGiocatoreVivo(String nome, Giocatore giocatore) { vivi.aggiungiGiocatore(nome, giocatore); }

    private EsitoPartita getEsitoPartitaNegromante() { return getNegromante().getEsitoPartita(this); }

    private Ruolo getNegromante() { return getGiocatore(getNomeNegromante()).getRuolo(); }

    private String getNomeNegromante() { return vivi.getNomeNegromante(); }

    private boolean controllaNumeroGuardie(int valore) { return confrontaValori(vivi.getNumeroGuardie(), valore); }

    private boolean confrontaValori(int valore1, int valore2) { return valore1 == valore2; }

    private void eliminaGiocatoreMortoNotte(String nome) { mortiNotte.eliminaGiocatore(nome); }

    private void assassinioContadinoMostro(String nome)
    {
        if(!isPrimaNotte()) eliminaGiocatori(nome, vivi.getNomeAssassino());
        else eliminaGiocatore(nome);
    }

    private void eliminazioneAngeloCustode() { eliminaGiocatore(getNomeAngeloCustodeVivo()); }

    private void eliminaGiocatori(String... nomi) { for(String nome : nomi) eliminaGiocatore(nome); }

    private void eliminaGiocatore(String nome)
    {
        mortiNotte.aggiungiGiocatore(nome, getGiocatore(nome));
        vivi.eliminaGiocatore(nome);
    }

    private void setPazzoUcciso(boolean pazzoUcciso) { this.pazzoUcciso = pazzoUcciso; }

    private String getNomeAngeloCustodeVivo() { return vivi.getNomeAngeloCustode(); }

    private Giocatore getGiocatore(String nome)
    {
        Giocatore giocatore;
        if(isVivo(nome)) giocatore = vivi.getGiocatore(nome);
        else if(mortiNotte.isPresente(nome)) giocatore = mortiNotte.getGiocatore(nome);
        else giocatore = eliminati.getGiocatore(nome);
        return giocatore;
    }

    private void eliminazioneDefinitivaGiocatore(String nome)
    {
        if(vivi.isBecchinoPresente()) avvisoEliminazioneMaledetto = getGiocatore(nome).isMaledetto();
        eliminati.aggiungiGiocatore(nome, getGiocatore(nome));
    }

}