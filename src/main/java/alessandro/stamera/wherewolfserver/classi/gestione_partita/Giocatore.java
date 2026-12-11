package alessandro.stamera.wherewolfserver.classi.gestione_partita;

import alessandro.stamera.wherewolfserver.classi.attributi_ruolo.*;
import alessandro.stamera.wherewolfserver.classi.fazioni.Criminale;
import alessandro.stamera.wherewolfserver.classi.fazioni.Lupo;
import alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche.Ruolo;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Aura.NERA;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoAttacco.*;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita.*;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Fazione.*;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Misticismo.MISTICO;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Misticismo.NON_MISTICO;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Tratto.*;
import static alessandro.stamera.wherewolfserver.classi.gestione_partita.Partita.FACTORY;

public final class Giocatore
{

    private int numeroVoti;

    private final Tratti tratti;

    private boolean amato, segnalatoAzzeccagarbugli, segnalatoInquisitore, romeo, stregato, lupoExNonna, segnalatoBoia, segnalatoBorgomastro;
    private boolean segnalatoOratore, primoAttaccoLadraAvvenuto;

    private Ruolo ruolo;

    private Fazione fazione;

    public Giocatore(Ruolo ruolo)
    {
        annullaVoti();
        tratti = new Tratti();
        annullaProtezioneAngeloCustode();
        cambiaRuolo(ruolo);
        annullaSegnalazioneAzzeccagarbugli();
        annullaSegnalazioneInquisitore();
        annullaRomeizzazione();
        stregato = false;
        setLupoExNonna(false);
        segnalatoBoia = false;
        annullaSegnalazioneOratore();
        primoAttaccoLadraAvvenuto = false;
    }

    public void incrementaVoti(int numeroVoti) { setNumeroVoti(getNumeroVoti() + numeroVoti); }

    public int getNumeroVoti()
    {
        int risultato = numeroVoti;
        if(isMaledetto()) risultato++;
        if(isSegnalatoAzzeccagarbugli() && !isAccusabileAzzeccagarbugli()) risultato = 0;
        return risultato;
    }

    public void annullaVoti() { setNumeroVoti(0); }

    public void maledizione()
    {
        tratti.aggiungi(MALEDETTO);
        tratti.aggiungi(CREATURA_OMBRA);
    }

    public Aura controlloVeggente()
    {
        Aura aura = ruolo.controlloVeggente();
        if(isGiocatoreAuraNera()) aura = NERA;
        return aura;
    }

    public boolean isMaledetto() { return tratti.isMaledetto(); }

    public boolean isAmato() { return amato; }

    public void protezioneAngeloCustode() { setAmato(true); }

    public void annullaProtezioneAngeloCustode() { setAmato(false); }

    public Ruolo getRuolo() { return ruolo; }

    public boolean isOratore() { return ruolo.isOratore(); }

    public boolean isCitta() { return ruolo.isCitta(); }

    public boolean isContadinoMostro() { return ruolo.isContadinoMostro(); }

    public boolean isAngeloCustode() { return ruolo.isAngeloCustode(); }

    public boolean isNosferatu() { return ruolo.isNosferatu(); }

    public void cambiaRuolo(Ruolo ruolo)
    {
        this.ruolo = ruolo;
        cambiaFazione(ruolo.getFazione());
        if(ruolo.isMaledetto()) tratti.aggiungi(CREATURA_OMBRA);
    }

    public EsitoAttacco progenizzazioneNosferatu()
    {
        EsitoAttacco esito = ruolo.attaccoNosferatu();
        if(tratti.isProtezioneNosferatuPresente() && !isAmato()) esito = getEsitoFallimentoAttacco();
        if(esito == RIUSCITO) nosferatizzazione();
        return esito;
    }

    public EsitoAttacco attaccoAssassino()
    {
        EsitoAttacco esito = ruolo.attaccoAssassino();
        if(isAmato()) esito = ANGELO_CUSTODE_MORTO;
        else if(isRomeo()) esito = ROMEO_BECCATO;
        else if(isProgenieVampiro()) esito = RIUSCITO;
        return esito;
    }

    public void perdiProtezioni() { tratti.perdiProtezioni(); }

    public void segnalazioneInquisitore() { if(ruolo.isMistico()) setSegnalazioneInquisitore(true); }

    public EsitoAttacco criminalizzazione()
    {
        setFazione(CRIMINALI);
        return RIUSCITO;
    }

    public Fazione getFazione() { return fazione; }

    public boolean isCriminale() { return getFazione() == CRIMINALI; }

    public boolean isGuardia() { return ruolo.isGuardia(); }

    public boolean isLupo() { return ruolo.isLupo(); }

    public boolean isBracconiere() { return ruolo.isBracconiere(); }

    public void segnalazioneAzzeccagarbugli() { setSegnalatoAzzeccagarbugli(true); }

    public boolean isAccusabile() { return isAccusabileAzzeccagarbugli() || isAccusabileInquisizione(); }

    public void annullaSegnalazioneInquisitore() { setSegnalazioneInquisitore(false); }

    public void annullaSegnalazioneAzzeccagarbugli() { setSegnalatoAzzeccagarbugli(false); }

    public boolean isCacciatore() { return ruolo.isCacciatore(); }

    public boolean isLupoSolitario() { return ruolo.isLupoSolitario(); }

    public boolean isNegromante() { return ruolo.isNegromante(); }

    public boolean isCapoGilda() { return ruolo.isCapoGilda(); }

    public boolean isNonna() { return ruolo.isNonna(); }

    public boolean isCappuccettoRosso() { return ruolo.isCappuccettoRosso(); }

    public void aggiungiProtezione(Ruolo... ruoli) { tratti.aggiungiProtezione(ruoli); }

    public boolean isProtezionePresente(Ruolo attaccante)
    {
        return isGiocatoreProtetto(attaccante) || ruolo.isProtezionePresente(attaccante);
    }

    public EsitoAttacco attaccoLupi(Ruolo lupo)
    {
        EsitoAttacco esito = ruolo.attaccoLupi(lupo);
        if(esito != ULTIMO_LUPO_UCCIDE_CAPPUCCETTO_ROSSO && esito != TRADITORE_BECCATO && isGiocatoreProtetto(lupo))
            esito = gestioneAttaccoVittimaProtetta();
        esito = verificaEsitoAttaccoLupi(lupo, esito);
        return esito;
    }

    public boolean isEremita() { return ruolo.isEremita(); }

    public boolean isStrega() { return ruolo.isStrega(); }

    private EsitoAttacco gestioneAttaccoVittimaProtetta()
    {
        EsitoAttacco esito = FALLITO;
        if(!isEremita())
        {
            if(isLadra() && !primoAttaccoLadraAvvenuto)
            {
                primoAttaccoLadraAvvenuto = true;
                esito = LADRA_BECCATA;
            }
            else if(isRomeo()) esito = ROMEO_BECCATO;
            else if(isContadinoLupo()) esito = CONTADINO_LUPO_BECCATO;
            else if(isStregato()) esito = STREGATO_BECCATO;
            else if(isAmato()) esito = ANGELO_CUSTODE_MORTO;
        }
        return esito;
    }

    public boolean isGuaritore() { return ruolo.isGuaritore(); }

    public void annullaMaledizione() { tratti.eliminaTratti(MALEDETTO); }

    public EsitoAttacco gildata()
    {
        EsitoAttacco esito = eseguiGildata();
        if(esito == RIUSCITO) fazione = CRIMINALI;
        return esito;
    }

    public void riconosciNegromante() { cambiaFazione(NEGROMANTE); }

    public EsitoAttacco vampirizzazione()
    {
        EsitoAttacco esito = getRisultatoVampirizzazione();
        if(esito == RIUSCITO || esito == GIULIETTA_BECCATA) trasformaVampiro();
        return esito;
    }

    public EsitoAttacco passaPosseduto()
    {
        EsitoAttacco esito = ruolo.passaPosseduto();
        if(esito != FALLITO) esito = getEsitoPassaggioPosseduto(esito);
        return esito;
    }

    public boolean isNonMorto() { return tratti.isPresente(NON_MORTO); }

    public void romeizzazione()
    {
        setRomeo(true);
        cambiaFazione(AMANTI);
    }

    public boolean isRomeo() { return romeo; }

    public boolean isContadino() { return ruolo.isContadino(); }

    public boolean isContadinoEroe() { return ruolo.isContadinoEroe(); }

    public boolean isContadinoLupo() { return ruolo.isContadinoLupo(); }

    public boolean isMegera() { return ruolo.isMegera(); }

    public String getNomeRuolo() { return ruolo.getNome(); }

    public void aggiungiTratto(Tratto tratto) { tratti.aggiungi(tratto); }

    public boolean isTrattoPresente(Tratto tratto) { return tratti.isPresente(tratto); }

    public boolean isStregato() { return stregato; }

    public void protezioneStrega() { stregato = true; }

    public boolean isCreaturaOmbra() { return ruolo.isCreaturaOmbra() || isTrattoPresente(CREATURA_OMBRA); }

    public boolean isVampiro() { return ruolo.isVampiro(); }

    public void perdiProtezione(Ruolo ruolo) { tratti.perdiProtezione(ruolo); }

    public boolean isLupoExNonna() { return lupoExNonna; }

    public void segnalazioneBoia() { if(isSegnalabileDaBoia()) segnalatoBoia = true; }

    public boolean isSegnalatoBoia() { return segnalatoBoia; }

    public void segnalazioneBorgomastro() { segnalatoBorgomastro = true; }

    public boolean isSegnalatoBorgomastro() { return segnalatoBorgomastro; }

    public boolean isProgenieVampiro() { return isNonMorto() || getFazione() == VAMPIRO; }

    public void annullaRomeizzazione()
    {
        setRomeo(false);
        perdiProtezioni();
    }

    public boolean isLadra() { return ruolo.isLadra(); }

    public EsitoPartita getEsitoPartita(Partita partita)
    {
        EsitoPartita esito;
        if(isRomeo()) esito = getPartitaRomeo(partita);
        else if(isNonMorto()) esito = getEsitoPartitaNonMorto(partita);
        else esito = getEsitoPartitaFazioniRimaste(partita);
        return esito;
    }

    public boolean isGiulietta() { return ruolo.isGiulietta(); }

    public Aura controlloMedium()
    {
        Aura aura = ruolo.controlloMedium();
        if(isFazioneLupo()) aura = NERA;
        return aura;
    }

    public boolean isPosseduto() { return ruolo.isPosseduto(); }

    public boolean isProtetto() { return isTrattoPresente(PROTETTO); }

    public boolean isPeccatore() { return ruolo.isPeccatore(); }

    public void cambiaFazione(Fazione fazione) { this.fazione = fazione; }

    public boolean isTraditore() { return ruolo.isTraditore(); }

    public void segnalazioneOratore() { setSegnalatoOratore(true); }

    public boolean isSegnalatoOratore() { return segnalatoOratore; }

    public void annullaSegnalazioneOratore() { setSegnalatoOratore(false); }

    public Misticismo controlloMago()
    {
        Misticismo esito = NON_MISTICO;
        if(ruolo.isMistico()) esito = MISTICO;
        return esito;
    }

    private EsitoPartita getEsitoPartitaFazioniRimaste(Partita partita)
    {
        EsitoPartita esito;
        switch(fazione)
        {
            case LUPO_BRANCO -> esito = new Lupo(null, null, 0, null).getEsitoPartita(partita);
            case AMANTI -> esito = getEsitoPartitaAmanti(partita);
            case CRIMINALI -> esito = new Criminale(null, null, null, null).getEsitoPartita(partita);
            default -> esito = ruolo.getEsitoPartita(partita);
        }
        return esito;
    }

    private EsitoPartita getEsitoPartitaAmanti(Partita partita)
    {
        EsitoPartita esito;
        if(partita.isAngeloCustodePresente() && partita.isAmatoVivo()) esito = VITTORIA;
        else if(partita.isRomeoPresente() && partita.isGiuliettaPresente()) esito = getEsitoPartitaRomeoGiulietta(partita);
        else esito = ruolo.getEsitoPartita(partita);
        return esito;
    }

    private EsitoPartita getEsitoPartitaRomeoGiulietta(Partita partita)
    {
        EsitoPartita esito = NON_FINITO;
        if(partita.getNumeroGiocatoriVivi() == 2) esito = VITTORIA;
        return esito;
    }

    private EsitoAttacco getEsitoPassaggioPosseduto(EsitoAttacco esito)
    {
        esito = eseguiPassaggioPosseduto(esito);
        if(esito != RIUSCITO) esito = getEsitoPassaggioPossedutoNonRiuscito(esito);
        return esito;
    }

    private EsitoAttacco eseguiPassaggioPosseduto(EsitoAttacco esito)
    {
        if(tratti.isProtezionePossedutoPresente()) esito = FALLITO;
        else trasformaPosseduto();
        return esito;
    }

    private EsitoAttacco getEsitoPassaggioPossedutoNonRiuscito(EsitoAttacco esito)
    {
        if(isRomeo()) esito = ROMEO_BECCATO;
        else if(isStregato()) esito = STREGATO_BECCATO;
        else if(isNonMorto() || isAmato()) esito = RIUSCITO;
        else if(isLadra()) esito = LADRA_BECCATA;
        return esito;
    }

    private void setSegnalatoOratore(boolean segnalatoOratore) { this.segnalatoOratore = segnalatoOratore; }

    private EsitoAttacco eseguiGildata()
    {
        EsitoAttacco esito = ruolo.gildata();
        if(esito == RIUSCITO || isProgenieVampiro()) esito = verificaEsitoGildata(esito);
        return esito;
    }

    private EsitoAttacco verificaEsitoGildata(EsitoAttacco esito)
    {
        switch(fazione)
        {
            case LUPO_BRANCO, LUPO_SOLITARIO -> esito = MORTO;
            case VAMPIRO, NEGROMANTE -> esito = FALLITO;
        }
        return esito;
    }

    private EsitoPartita getPartitaRomeo(Partita partita)
    {
        EsitoPartita esito = SCONFITTA;
        if(isAngeloCustode()) esito = getEsitoPartitaFazioniRimaste(partita);
        else if(partita.isGiuliettaPresente()) esito = VITTORIA;
        return esito;
    }

    private EsitoAttacco getRisultatoVampirizzazione()
    {
        EsitoAttacco esito = ruolo.vampirizzazione();
        if(isStregato()) esito = FALLITO;
        else if(esito != GIULIETTA_BECCATA) esito = getEsitoVampirizzazioneNonGiulietta(esito);
        return esito;
    }

    private EsitoAttacco getEsitoVampirizzazioneNonGiulietta(EsitoAttacco esito)
    {
        if(isGiocatoreLupizzato()) esito = MORTO;
        else if(tratti.isProtezioneVampiroPresente()) esito = FALLITO;
        return esito;
    }

    private boolean isSegnalabileDaBoia() { return (isCreaturaOmbra() || ruolo.isMistico()) && !isContadinoMostro(); }

    private void trasformaPosseduto() { cambiaRuolo(getPosseduto()); }

    private Ruolo getPosseduto() { return FACTORY.getRuolo("Posseduto"); }

    private void trasformaVampiro()
    {
        trasformaNonMorto();
        setFazione(VAMPIRO);
    }

    private void nosferatizzazione()
    {
        setFazione(NOSFERATU);
        trasformaNonMorto();
    }

    private void setFazione(Fazione fazione) { this.fazione = fazione; }

    private void trasformaNonMorto()
    {
        for(Tratto tratto : new Tratto[] { CREATURA_OMBRA, NON_MORTO } ) tratti.aggiungi(tratto);
        tratti.perdiProtezioni();
    }

    private boolean isGiocatoreAuraNera() { return isMaledetto() || isGiocatoreLupizzato() || isFazione(NEGROMANTE); }

    private void setRomeo(boolean romeo) { this.romeo = romeo; }

    private boolean isGiocatoreLupizzato() { return isFazione(LUPO_BRANCO) || isFazione(LUPO_SOLITARIO); }

    private boolean isFazione(Fazione fazione) { return this.fazione == fazione; }

    private EsitoAttacco verificaEsitoAttaccoLupi(Ruolo lupo, EsitoAttacco esito)
    {
        switch(esito)
        {
            case CONTADINO_LUPO_BECCATO -> lupizzazioneContadinoLupo(lupo);
            case FALLITO ->
            {
                if(lupo.isLupoSolitario() && isCappuccettoRosso()) esito = ULTIMO_LUPO_SVEGLIA_CAPPUCCETTO_ROSSO;
                else if(isRomeo()) esito = ROMEO_BECCATO;
            }
            case NONNA_BECCATA -> lupizzazioneNonna(lupo);
            case ULTIMO_LUPO_UCCIDE_CAPPUCCETTO_ROSSO -> { if(isProtetto(lupo)) esito = ULTIMO_LUPO_SVEGLIA_CAPPUCCETTO_ROSSO; }
            case GIULIETTA_BECCATA -> { if(isProgenieVampiro()) esito = RIUSCITO; }
        }
        return esito;
    }

    private void lupizzazioneContadinoLupo(Ruolo lupo)
    {
        cambiaFazione(lupo.getFazione());
        aggiungiTratto(CREATURA_OMBRA);
    }

    private void lupizzazioneNonna(Ruolo lupo)
    {
        cambiaRuolo(lupo);
        setLupoExNonna(true);
    }

    private void setLupoExNonna(boolean lupoExNonna) { this.lupoExNonna = lupoExNonna; }

    private boolean isProtetto(Ruolo lupo) { return isAmato() || isProtezionePresente(lupo); }

    private boolean isGiocatoreProtetto(Ruolo lupo) { return tratti.isProtezionePresente(lupo); }

    private boolean isAccusabileInquisizione() { return isInquisito() && ruolo.isMistico(); }

    private boolean isAccusabileAzzeccagarbugli()
    {
        Fazione fazione = getFazione();
        return fazione != CITTA && fazione != CRIMINALI && isSegnalatoAzzeccagarbugli();
    }

    public boolean isSegnalatoAzzeccagarbugli() { return segnalatoAzzeccagarbugli; }

    public boolean isInquisito() { return segnalatoInquisitore; }

    public EsitoAttacco attaccoNegromante()
    {
        EsitoAttacco esito = ruolo.attaccoNegromante();
        if(tratti.isProtezioneNegromantePresente()) esito = getEsitoFallimentoAttacco();
        if(esito == RIUSCITO || esito == MEGERA_BECCATA) maledizione();
        return esito;
    }

    public boolean isCacciatoreDiVampiri() { return ruolo.isCacciatoreDiVampiri(); }

    public boolean isSensitiva() { return ruolo.isSensitiva(); }

    public boolean isInquisitore() { return ruolo.isInquisitore(); }

    public EsitoControlloSensitiva controlloSensitiva() { return ruolo.controlloSensitiva(); }

    public boolean isViaggiatore() { return ruolo.isViaggiatore(); }

    public EsitoGuarigione guarigione() { return ruolo.guarigione(); }

    public boolean isFazioneVampiro() { return ruolo.isFazioneVampiro() || (fazione == VAMPIRO); }

    public boolean isFazioneNosferatu() { return ruolo.isFazioneNosferatu() || (fazione == NOSFERATU); }

    private EsitoAttacco getEsitoFallimentoAttacco()
    {
        EsitoAttacco esito = FALLITO;
        if(isRomeo()) esito = ROMEO_BECCATO;
        else if(isStregato()) esito = STREGATO_BECCATO;
        return esito;
    }

    private void setSegnalazioneInquisitore(boolean segnalatoInquisitore)
    {
        this.segnalatoInquisitore = segnalatoInquisitore;
    }

    private void setNumeroVoti(int numeroVoti) { this.numeroVoti = numeroVoti; }

    private void setAmato(boolean amato) { this.amato = amato; }

    private void setSegnalatoAzzeccagarbugli(boolean segnalatoAzzeccagarbugli)
    {
        this.segnalatoAzzeccagarbugli = segnalatoAzzeccagarbugli;
    }

    private boolean isFazioneLupo()
    {
        Fazione risultato = getFazione();
        return risultato == LUPO_BRANCO || risultato == LUPO_SOLITARIO;
    }

    private EsitoPartita getEsitoPartitaNonMorto(Partita partita)
    {
        EsitoPartita esito = NON_FINITO;
        switch(fazione)
        {
            case NOSFERATU -> esito = getEsitoPartitaNosferatu(partita);
            case VAMPIRO -> esito = getEsitoPartitaVampiro(partita);
        }
        return esito;
    }

    private EsitoPartita getEsitoPartitaNosferatu(Partita partita)
    {
        EsitoPartita esito = NON_FINITO;
        if(partita.isNosferatuVincitore()) esito = VITTORIA;
        else if(partita.isNosferatuSconfitto()) esito = SCONFITTA;
        return esito;
    }

    private EsitoPartita getEsitoPartitaVampiro(Partita partita)
    {
        EsitoPartita esito = NON_FINITO;
        if(partita.isVampiroVincitore()) esito = VITTORIA;
        else if(partita.isVampiroSconfitto()) esito = SCONFITTA;
        return esito;
    }

}