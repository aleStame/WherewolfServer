package alessandro.stamera.wherewolfserver.classi.gestione_partita;

import alessandro.stamera.wherewolfserver.classi.attributi_ruolo.*;
import alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche.Ruolo;
import alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche.RuoloNullo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Aura.BIANCA;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Aura.NERA;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoAttacco.*;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita.*;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Fazione.*;
import static alessandro.stamera.wherewolfserver.classi.gestione_partita.Partita.FACTORY;
import static org.assertj.core.api.Assertions.assertThat;

public final class TestGiocatore
{

    private Giocatore giocatore;

   @BeforeEach public void setUp() { giocatore = new Giocatore(RuoloNullo.getInstance()); }

    private static final int ESEMPIO_VOTI = 3;

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, BIANCA", "Angelo custode, BIANCA", "Assassino, NERA", "Azzeccagarbugli, BIANCA", "Bardo, BIANCA", "Becchino, BIANCA",
            "Bocca di rosa, NERA", "Boia, NERA", "Borgomastro, BIANCA", "Bracconiere, BIANCA", "Cacciatore, BIANCA",
            "Cacciatore di vampiri, BIANCA", "Capo branco, NERA", "Capo gilda, BIANCA", "Cappuccetto rosso, BIANCA", "Contadino eroe, BIANCA",
            "Contadino discendente dei lupi, BIANCA", "Contadino mostro, NERA", "Contadino normale, BIANCA", "Eremita, BIANCA", "Ghoul, BIANCA",
            "Giovane lupo, NERA", "Giulietta, BIANCA", "Giullare, BIANCA", "Goblin, NERA", "Guardia, BIANCA", "Guardia corrotta, NERA",
            "Guaritore, BIANCA", "Inquisitore, BIANCA", "Ladra, BIANCA", "Leprecauno, BIANCA", "Lupo del branco, NERA", "Lupo reietto, NERA",
            "Lupo solitario, NERA", "Mago, BIANCA", "Medium, BIANCA", "Megera, NERA", "Mercante, BIANCA", "Monaco, BIANCA", "Negromante, NERA",
            "Nonna, BIANCA", "Nosferatu, NERA", "Oratore, BIANCA", "Oste, BIANCA", "Pazzo, BIANCA", "Peccatore, NERA", "Posseduto, NERA",
            "Prete, BIANCA", "Sidhe, BIANCA", "Spia, BIANCA", "Sensitiva, BIANCA", "Templare, BIANCA", "Vampiro, NERA", "Veggente, BIANCA",
            "Viaggiatore, BIANCA"
        }
    )
    public void testVoti(String nomeRuolo, Aura aura)
    {
        cambiaRuolo(nomeRuolo);
        incrementaVoti();
        verificaNumeroVoti(ESEMPIO_VOTI);
        giocatore.annullaVoti();
        verificaNumeroVoti(0);
        giocatore.maledizione();
        verificaNumeroVoti(1);
        verificaMaledetto();
        verificaControlloVeggente(NERA);
        annullaMaledizione();
        verificaControlloVeggente(aura);
        verificaNonMaledetto();

    }

    @Test public void testAmato()
    {
        verificaNonAmato();
        protezioneAngeloCustode();
        verificaVero(isAmato());
        giocatore.annullaProtezioneAngeloCustode();
        verificaNonAmato();
    }

    @Test public void testOratore()
    {
        cambiaRuolo("Oratore");
        verificaVero(giocatore.isOratore());
    }

    @Test public void testAngeloCustode()
    {
        cambiaRuolo("Angelo custode");
        verificaVero(giocatore.isAngeloCustode());
    }

    @ParameterizedTest @CsvSource({ "Azzeccagarbugli", "Bocca di rosa", "Borgomastro", "Mercante", "Oratore" })
    public void testCitta(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaVero(giocatore.isCitta());
    }

    @Test public void testContadinoMostro()
    {
        cambiaRuolo("Contadino mostro");
        verificaVero(giocatore.isContadinoMostro());
    }

    @Test public void testNosferatu()
    {
        cambiaRuolo("Nosferatu");
        verificaVero(giocatore.isNosferatu());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino normale", "Ghoul", "Giulietta", "Giullare", "Guardia", "Guardia corrotta", "Inquisitore", "Ladra", "Mercante", "Monaco",
            "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Prete", "Spia", "Templare", "Vampiro", "Viaggiatore"
        }
    )
    public void testProgenieNosferatuRiuscita(String nomeRuolo)
    {
        verificaProgenizzazioneNosferatu(nomeRuolo, RIUSCITO);
        verificaFazione(NOSFERATU);
        verificaVero(giocatore.isNonMorto());
    }

    @Test public void testFallimentoProgenizzazioneNosferatuGiocatoreProtetto()
    {
        giocatore.aggiungiProtezione(getRuolo("Nosferatu"));
        verificaAttaccoFallito(giocatore.progenizzazioneNosferatu());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Cacciatore di vampiri, MORTO", "Capo branco, MORTO", "Contadino mostro, MORTO", "Eremita, EREMITA_BECCATO", "Giovane lupo, MORTO",
            "Goblin, FALLITO", "Guaritore, FALLITO", "Leprecauno, FALLITO", "Lupo del branco, MORTO", "Lupo reietto, MORTO",
            "Lupo solitario, MORTO", "Mago, FALLITO", "Medium, FALLITO", "Megera, FALLITO", "Negromante, FALLITO",
            "Posseduto, TROVATO_POSSEDUTO", "Sidhe, FALLITO", "Strega, FALLITO", "Sensitiva, FALLITO"
        }
    )
    public void testProgenieNosferatuFallita(String nomeRuolo, EsitoAttacco esito) { verificaProgenizzazioneNosferatu(nomeRuolo, esito); }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Angelo custode, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO", "Becchino, RIUSCITO",
            "Bocca di rosa, RIUSCITO", "Boia, RIUSCITO", "Borgomastro, RIUSCITO", "Bracconiere, RIUSCITO", "Cacciatore, RIUSCITO",
            "Cacciatore di vampiri, RIUSCITO", "Capo branco, RIUSCITO", "Capo gilda, RIUSCITO", "Cappuccetto rosso, RIUSCITO",
            "Contadino discendente dei lupi, RIUSCITO", "Contadino eroe, RIUSCITO", "Contadino mostro, MORTO", "Eremita, RIUSCITO",
            "Ghoul, RIUSCITO", "Giovane lupo, RIUSCITO", "Giulietta, GIULIETTA_BECCATA", "Giullare, RIUSCITO", "Goblin, RIUSCITO",
            "Guardia, RIUSCITO", "Guardia corrotta, RIUSCITO", "Guaritore, RIUSCITO", "Inquisitore, RIUSCITO", "Ladra, RIUSCITO",
            "Leprecauno, RIUSCITO", "Lupo del branco, RIUSCITO", "Lupo reietto, RIUSCITO", "Lupo solitario, RIUSCITO", "Mago, RIUSCITO",
            "Medium, RIUSCITO", "Megera, RIUSCITO", "Mercante, RIUSCITO", "Monaco, RIUSCITO", "Negromante, RIUSCITO", "Nonna, RIUSCITO",
            "Nosferatu, RIUSCITO", "Oratore, RIUSCITO", "Oste, RIUSCITO", "Pazzo, RIUSCITO", "Posseduto, RIUSCITO", "Prete, RIUSCITO",
            "Sensitiva, RIUSCITO", "Sidhe, RIUSCITO", "Spia, RIUSCITO", "Strega, RIUSCITO", "Templare, RIUSCITO", "Traditore, RIUSCITO",
            "Vampiro, RIUSCITO", "Veggente, RIUSCITO", "Viaggiatore, RIUSCITO"
        }
    )
    public void testAttaccoAssassino(String nomeRuolo, EsitoAttacco esito)
    {
        cambiaRuolo(nomeRuolo);
        verificaAttaccoAssassino(esito);
    }

    @ParameterizedTest @CsvSource({ "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Giullare" })
    public void testAttaccoAssassinoVittimaAmata(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        protezioneAngeloCustode();
        verificaAttaccoAssassino(ANGELO_CUSTODE_MORTO);
    }

    @ParameterizedTest
    @CsvSource({ "Goblin", "Guaritore", "Leprecauno", "Mago", "Medium", "Megera", "Sensitiva", "Sidhe", "Strega", "Veggente" })
    public void testSegnalazioneInquisitoreRiuscita(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        segnalazioneInquisitore();
        verificaAccusabile();
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Guardia", "Guardia corrotta", "Inquisitore", "Ladra", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mercante",
            "Monaco", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia", "Templare", "Vampiro",
            "Viaggiatore"
        }
    )
    public void testSegnalazioneInquisitoreNonRiuscita(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        segnalazioneInquisitore();
        verificaNonAccusabile();
    }

    @ParameterizedTest @CsvSource({ "Becchino" }) public void testCriminalizzazioneBecchino(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaAttacco(giocatore.criminalizzazione(), RIUSCITO);
        verificaCriminale();
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Giovane lupo", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testLupo(String tipoLupo)
    {
        cambiaRuolo(tipoLupo);
        verificaVero(isLupo());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Bracconiere",
            "Borgomastro", "Cacciatore", "Cacciatore di vampiri", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giulietta", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Mago", "Medium", "Megera", "Mercante", "Monaco",
            "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega",
            "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNonLupo(String nomeLupo)
    {
        cambiaRuolo(nomeLupo);
        verificaFalso(isLupo());
    }

    @Test public void testBracconiere()
    {
        cambiaRuolo("Bracconiere");
        verificaVero(isBracconiere());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore",
            "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente",
            "Viaggiatore"
        }
    )
    public void testNonBracconiere(String nomeLupo)
    {
        cambiaRuolo(nomeLupo);
        verificaFalso(isBracconiere());
    }

    @ParameterizedTest
    @CsvSource({ "Assassino", "Bocca di rosa", "Borgomastro", "Capo gilda", "Guardia corrotta", "Ladra", "Mercante", "Oratore", "Spia" } )
    public void testAnnullamentoVotiDopoSegnalazioneAzzeccagarbugli(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        incrementaVoti();
        verificaNumeroVoti(ESEMPIO_VOTI);
        segnalazioneAzzeccagarbugli();
        assertThat(giocatore.getNumeroVoti()).isZero();
        verificaNonAccusabile();
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Bardo", "Becchino", "Boia", "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco",
            "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita",
            "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guaritore", "Inquisitore", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Strega", "Sensitiva", "Strega", "Templare", "Traditore", "Vampiro", "Veggente",
            "Viaggiatore"
        }
    )
    public void testAccusaDopoSegnalazioneAzzeccagarbugli(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        incrementaVoti();
        verificaNumeroVoti(ESEMPIO_VOTI);
        segnalazioneAzzeccagarbugli();
        verificaNumeroVoti(ESEMPIO_VOTI);
        verificaAccusabile();
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore",
            "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente",
            "Viaggiatore"
        }
    )
    public void testNonCacciatore(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isCacciatore());
    }

    @Test public void testCacciatore()
    {
        cambiaRuolo("Cacciatore");
        verificaVero(isCacciatore());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNonLupoSolitario(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isLupoSolitario());
    }

    @Test public void testLupoSolitario()
    {
        cambiaRuolo("Lupo solitario");
        verificaVero(isLupoSolitario());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Nonna", "Nosferatu", "Oratore", "Oste",
            "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNonNegromante(String nome)
    {
        cambiaRuolo(nome);
        verificaFalso(isNegromante());
    }

    @Test public void testNegromante()
    {
        cambiaRuolo("Negromante");
        verificaVero(isNegromante());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore",
            "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente",
            "Viaggiatore"
        }
    )
    public void testNoCapoGilda(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isCapoGilda());
    }

    @Test public void testCapoGilda()
    {
        cambiaRuolo("Capo gilda");
        verificaVero(isCapoGilda());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nosferatu", "Oratore", "Oste",
            "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNoNonna(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isNonna());
    }

    @Test public void testNonna()
    {
        cambiaRuolo("Nonna");
        verificaVero(isNonna());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore",
            "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente",
            "Viaggiatore"
        }
    )
    public void testNoCappuccettoRosso(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isCappuccettoRosso());
    }

    @Test public void testCappuccettoRosso()
    {
        utilizzaCappuccettoRosso();
        verificaVero(isCappuccettoRosso());
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRosso()
    {
        utilizzaCappuccettoRosso();
        verificaAttaccoLupoSolitario(ULTIMO_LUPO_UCCIDE_CAPPUCCETTO_ROSSO);
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRossoAmato()
    {
        utilizzaCappuccettoRosso();
        protezioneAngeloCustode();
        verificaLupoSolitarioSvegliaCappuccettoRosso();
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRossoProtetto()
    {
        utilizzaCappuccettoRosso();
        giocatore.aggiungiProtezione(getRuolo("Lupo solitario"));
        verificaLupoSolitarioSvegliaCappuccettoRosso();
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNoGuaritore(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isGuaritore());
    }

    @Test public void testGuaritore()
    {
        cambiaRuolo("Guaritore");
        verificaVero(isGuaritore());
    }

    @ParameterizedTest
    @CsvSource({ "Capo branco, LUPO_BRANCO", "Lupo del branco, LUPO_BRANCO", "Lupo reietto, LUPO_BRANCO", "Lupo solitario, LUPO_SOLITARIO" })
    public void testGildataContadinoDopoLupizzazione(String tipoLupo, Fazione fazione)
    {
        lupizzazioneContadino(tipoLupo);
        verificaEsitoGildata(MORTO);
        verificaFazione(fazione);
    }

    @Test public void testCriminalizzazioneBecchinoDopoRiconoscimentoNegromante()
    {
        cambiaRuolo("Becchino");
        riconosciNegromante();
        verificaEsitoGildata(FALLITO);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testVampirizzazioneContadinoDopoLupizzazione(String tipoLupo)
    {
        lupizzazioneContadino(tipoLupo);
        verificaAttaccoVampiro(MORTO);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Cacciatore di vampiri, MORTO", "Capo branco, MORTO", "Contadino mostro, MORTO", "Eremita, EREMITA_BECCATO", "Giovane lupo, MORTO",
            "Goblin, FALLITO", "Guaritore, FALLITO", "Leprecauno, FALLITO", "Lupo del branco, MORTO", "Lupo reietto, MORTO",
            "Lupo solitario, MORTO", "Mago, FALLITO", "Medium, FALLITO", "Megera, FALLITO", "Negromante, FALLITO", "Nosferatu, FALLITO",
            "Posseduto, TROVATO_POSSEDUTO", "Sidhe, FALLITO", "Strega, FALLITO", "Sensitiva, FALLITO"
        }
    )
    public void testVampirizzazioneFallita(String nomeRuolo, EsitoAttacco esito)
    {
        verificaEsitoVampirizzazione(nomeRuolo, esito);
        verificaFalso(giocatore.isProgenieVampiro());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Angelo custode, RIUSCITO", "Assassino, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO",
            "Becchino, RIUSCITO", "Bocca di rosa, RIUSCITO", "Boia, RIUSCITO", "Borgomastro, RIUSCITO", "Bracconiere, RIUSCITO",
            "Cacciatore, RIUSCITO", "Capo gilda, RIUSCITO", "Cappuccetto rosso, RIUSCITO", "Contadino eroe, RIUSCITO",
            "Contadino discendente dei lupi, RIUSCITO", "Contadino normale, RIUSCITO", "Ghoul, RIUSCITO", "Giulietta, GIULIETTA_BECCATA",
            "Giullare, RIUSCITO", "Guardia, RIUSCITO", "Guardia corrotta, RIUSCITO", "Inquisitore, RIUSCITO", "Mercante, RIUSCITO",
            "Monaco, RIUSCITO", "Nonna, RIUSCITO", "Oratore, RIUSCITO", "Oste, RIUSCITO", "Pazzo, RIUSCITO", "Peccatore, RIUSCITO",
            "Prete, RIUSCITO", "Spia, RIUSCITO", "Templare, RIUSCITO", "Viaggiatore, RIUSCITO"
        }
    )
    public void testVampirizzazioneRiuscita(String nomeRuolo, EsitoAttacco esito)
    {
        verificaEsitoVampirizzazione(nomeRuolo, esito);
        verificaVero(giocatore.isProgenieVampiro());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino normale", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Mercante",
            "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia", "Sensitiva",
            "Strega", "Templare", "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testFunzionamentoNegromante(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaAttacco(giocatore.attaccoNegromante(), RIUSCITO);
        verificaMaledetto();
        annullaMaledizione();
        verificaNonMaledetto();
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testRomeizzazione(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        romeizzazione();
        verificaVero(giocatore.isRomeo());
        verificaFazione(AMANTI);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testSconfittaRomeo(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaEsitoPartitaRomeo(new String[][] { {"Angelo", nomeRuolo } });
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario",
            "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore",
            "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testVittoriaRomeo(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        Partita partita = new Partita(new String[][] { { "Angelo", nomeRuolo }, { "Pina", "Giulietta" } });
        romeizzazione();
        assertThat(giocatore.getEsitoPartita(partita)).isEqualTo(VITTORIA);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Eremita", "Ghoul",
            "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno",
            "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna",
            "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare",
            "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNonContadino(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isContadino());
    }

    @ParameterizedTest
    @CsvSource({ "Contadino eroe", "Contadino discendente dei lupi", "Contadino normale", "Contadino mostro" })
    public void testContadino(String tipoContadino)
    {
        cambiaRuolo(tipoContadino);
        verificaVero(isContadino());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNoContadinoEroe(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isContadinoEroe());
    }

    @Test public void testContadinoEroe()
    {
        cambiaRuolo("Contadino eroe");
        verificaVero(isContadinoEroe());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe",
            "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNoContadinoLupo(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isContadinoLupo());
    }

    @Test public void testContadinoLupo()
    {
        cambiaRuolo("Contadino discendente dei lupi");
        verificaVero(isContadinoLupo());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso",
            "Contadino discendente dei lupi", "Contadino eroe", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste",
            "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNoMegera(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isMegera());
    }

    @Test public void testMegera()
    {
        cambiaRuolo("Megera");
        verificaVero(isMegera());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Eremita", "Ghoul",
            "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno",
            "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna",
            "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare",
            "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNomeRuolo(String nomeRuolo) { verificaNomeRuolo(nomeRuolo, nomeRuolo); }

    @ParameterizedTest
    @CsvSource({ "Contadino discendente dei lupi", "Contadino eroe", "Contadino mostro", "Contadino normale" })
    public void testNomeContadino(String tipoContadino) { verificaNomeRuolo(tipoContadino, "Contadino"); }

    @ParameterizedTest @EnumSource(Tratto.class) public void testTrattoPresente(Tratto tratto)
    {
        giocatore.aggiungiTratto(tratto);
        verificaVero(giocatore.isTrattoPresente(tratto));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe",
            "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNoCacciatoreDiVampiri(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isCacciatoreDiVampiri());
    }

    @Test public void testCacciatoreDiVampiri()
    {
        cambiaRuolo("Cacciatore di vampiri");
        verificaVero(isCacciatoreDiVampiri());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe",
            "Spia", "Strega", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNoSensitiva(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isSensitiva());
    }

    @Test public void testSensitiva()
    {
        cambiaRuolo("Sensitiva");
        verificaVero(isSensitiva());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete",
            "Sensitiva", "Sidhe", "Spia", "Strega", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNoGiulietta(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isGiulietta());
    }

    @Test public void testGiulietta()
    {
        cambiaRuolo("Giulietta");
        verificaVero(isGiulietta());
    }

    @Test public void testGiocatoreStregato()
    {
        verificaFalso(giocatore.isStregato());
        giocatore.protezioneStrega();
        verificaVero(giocatore.isStregato());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Contadino normale", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore",
            "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sensitiva", "Sidhe",
            "Spia", "Strega", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNoEremita(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isEremita());
    }

    @Test public void testEremita()
    {
        cambiaRuolo("Eremita");
        verificaVero(isEremita());
    }

    @Test public void testIsVampiro()
    {
        cambiaRuolo("Vampiro");
        verificaVero(isVampiro());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete",
            "Sensitiva", "Sidhe", "Spia", "Strega", "Templare", "Veggente", "Viaggiatore"
        }
    )
    public void testNoVampiro(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isVampiro());
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto" })
    public void testPerditaProtezioniCacciatore(String tipoLupo)
    {
        cambiaRuolo("Cacciatore");
        Ruolo lupo = getRuolo(tipoLupo);
        giocatore.aggiungiProtezione(lupo);
        giocatore.perdiProtezione(lupo);
        verificaFalso(giocatore.isProtezionePresente(lupo));
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testLupoExNonna(String tipoLupo)
    {
        cambiaRuolo("Nonna");
        verificaAttaccoLupi(tipoLupo, NONNA_BECCATA);
        verificaVero(isLupoExNonna());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete",
            "Sensitiva", "Sidhe", "Spia", "Strega", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNoLupoExNonna(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isLupoExNonna());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino normale", "Eremita", "Ghoul", "Giulietta", "Giullare", "Guardia", "Guardia corrotta",
            "Inquisitore", "Ladra", "Mercante", "Monaco", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Prete", "Spia", "Templare",
            "Viaggiatore"
        }
    )
    public void testSegnalazioneBoiaNonRiuscita(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        giocatore.segnalazioneBoia();
        verificaFalso(giocatore.isSegnalatoBoia());
    }

    @Test public void testSuicidioCapoBranco()
    {
        cambiaRuolo("Capo branco");
        verificaAttaccoLupi("Capo branco", RIUSCITO);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testNoLadra(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isLadra());
    }

    @Test public void testLadra()
    {
        cambiaRuolo("Ladra");
        verificaVero(isLadra());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Borgomastro", "Bracconiere", "Cacciatore", "Cacciatore di vampiri",
            "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi", "Contadino normale", "Eremita", "Guaritore", "Mago",
            "Medium", "Mercante", "Monaco", "Nonna", "Oratore", "Oste", "Peccatore", "Prete", "Sensitiva"
        }
    )
    public void testCriminalizzazioneCapoGildaRiuscita(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaEsitoGildata(RIUSCITO);
        verificaCriminale();
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Borgomastro", "Bracconiere", "Cacciatore", "Cacciatore di vampiri",
            "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi", "Contadino normale", "Eremita", "Guaritore", "Mago",
            "Medium", "Mercante", "Monaco", "Nonna", "Oratore", "Oste", "Peccatore", "Prete", "Sensitiva"
        }
    )
    public void testVittoriaGiocatoreCriminalizzato(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaEsitoPartitaGiocatoreCriminalizzato(new String[][] { { "Mike", "Capo gilda" }, { "Susan", "Prete" } }, VITTORIA);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Borgomastro", "Bracconiere", "Cacciatore", "Cacciatore di vampiri",
            "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi", "Contadino normale", "Eremita", "Guaritore", "Mago",
            "Medium", "Mercante", "Monaco", "Nonna", "Oratore", "Oste", "Peccatore", "Prete", "Sensitiva"
        }
    )
    public void testSconfittaGiocatoreCriminalizzatoControGuardie(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaSconfittaGiocatoreCriminalizzato(new String[][] { { "Matteo", "Guardia" }, { "Marghe", "Altra guardia" } });
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Borgomastro", "Bracconiere", "Cacciatore", "Cacciatore di vampiri",
            "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi", "Contadino normale", "Eremita", "Guaritore", "Mago",
            "Medium", "Mercante", "Monaco", "Nonna", "Oratore", "Oste", "Peccatore", "Prete", "Sensitiva"
        }
    )
    public void testSconfittaGiocatoreCriminalizzatoNienteCriminali(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        String[][] giocatori = new String[][] { { "Giuseppe", "Prete" }, { "Salvatore", "Peccatore" }, { "Marino", "Bocca di rosa" } };
        verificaSconfittaGiocatoreCriminalizzato(giocatori);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto" })
    public void testLupizzazioneLupiBranco(String nomeRuolo)
    {
        lupizzazioneContadino(nomeRuolo, LUPO_BRANCO);
        verificaEsitoPartita(new String[][] { { "Noemi", "Capo branco" }, { "Elisa", "Lupo del branco" }, { "Damiano", "Pazzo" } }, VITTORIA);
    }

    @Test public void testLupizzazioneLupoSolitario() { lupizzazioneContadino("Lupo solitario", LUPO_SOLITARIO); }

    private void lupizzazioneContadino(String tipoLupo, Fazione fazione)
    {
        cambiaRuolo("Contadino discendente dei lupi");
        verificaAttaccoLupi(tipoLupo, CONTADINO_LUPO_BECCATO);
        verificaFazione(fazione);
        verificaControlloVeggente(NERA);
        controlloMediumAuraNera();
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testAttaccoAssassinoRomeo(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        romeizzazione();
        verificaAttaccoAssassino(ROMEO_BECCATO);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Cacciatore", "Capo branco", "Cappuccetto rosso",
            "Contadino discendente dei lupi"
        }
    )
    public void testPassaPossedutoCorretto(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaCorrettoPassaggioPosseduto();
    }

    @Test public void testFallimentoPassaggioPosseduto()
    {
        giocatore.aggiungiProtezione(getRuolo("Posseduto"));
        verificaAttaccoFallito(giocatore.passaPosseduto());
    }

    @Test public void testCapoBrancoControEremita()
    {
        cambiaRuolo("Eremita");
        verificaAttaccoLupi("Capo branco", EREMITA_BECCATO);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, BIANCA", "Angelo custode, BIANCA", "Assassino, NERA", "Azzeccagarbugli, BIANCA", "Bardo, BIANCA",
            "Becchino, BIANCA", "Bocca di rosa, NERA", "Boia, NERA", "Borgomastro, BIANCA", "Bracconiere, BIANCA", "Cacciatore, BIANCA",
            "Cacciatore di vampiri, BIANCA", "Capo branco, NERA", "Capo gilda, BIANCA", "Cappuccetto rosso, BIANCA", "Contadino eroe, BIANCA",
            "Contadino discendente dei lupi, BIANCA", "Contadino mostro, BIANCA", "Contadino normale, BIANCA", "Eremita, BIANCA",
            "Ghoul, BIANCA", "Giovane lupo, NERA", "Giulietta, BIANCA", "Giullare, BIANCA", "Goblin, NERA", "Guardia, BIANCA",
            "Guardia corrotta, NERA", "Guaritore, BIANCA", "Inquisitore, BIANCA", "Ladra, BIANCA", "Leprecauno, BIANCA",
            "Lupo del branco, NERA", "Lupo reietto, NERA", "Lupo solitario, NERA", "Mago, BIANCA", "Medium, BIANCA", "Megera, NERA",
            "Mercante, BIANCA", "Monaco, BIANCA", "Negromante, NERA", "Nonna, BIANCA", "Nosferatu, NERA", "Oratore, BIANCA", "Oste, BIANCA",
            "Pazzo, BIANCA", "Peccatore, NERA", "Posseduto, NERA", "Prete, BIANCA", "Sidhe, BIANCA", "Spia, BIANCA", "Sensitiva, BIANCA",
            "Strega, BIANCA", "Templare, BIANCA", "Traditore, BIANCA", "Vampiro, NERA", "Veggente, BIANCA", "Viaggiatore, BIANCA"
        }
    )
    public void testControlloMedium(String nomeRuolo, Aura aura)
    {
        cambiaRuolo(nomeRuolo);
        verificaAura(giocatore.controlloMedium(), aura);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, BIANCA", "Assassino, NERA", "Angelo custode, BIANCA", "Azzeccagarbugli, BIANCA", "Bardo, BIANCA",
            "Bocca di rosa, NERA", "Borgomastro, BIANCA", "Becchino, BIANCA", "Bracconiere, BIANCA", "Cacciatore, BIANCA",
            "Cacciatore di vampiri, BIANCA", "Capo branco, NERA", "Capo gilda, BIANCA", "Cappuccetto rosso, BIANCA", "Contadino eroe, BIANCA",
            "Contadino mostro, NERA", "Contadino normale, BIANCA", "Eremita, BIANCA", "Ghoul, BIANCA", "Giovane lupo, NERA",
            "Giulietta, BIANCA", "Giullare, BIANCA", "Guardia, BIANCA", "Guardia corrotta, NERA", "Guaritore, BIANCA", "Inquisitore, BIANCA",
            "Ladra, BIANCA", "Lupo del branco, NERA", "Lupo reietto, NERA", "Lupo solitario, NERA", "Mago, BIANCA", "Medium, BIANCA",
            "Megera, NERA", "Mercante, BIANCA", "Monaco, BIANCA", "Negromante, NERA", "Nosferatu, NERA", "Nonna, BIANCA", "Oratore, BIANCA",
            "Oste, BIANCA", "Pazzo, BIANCA", "Peccatore, NERA", "Posseduto, NERA", "Prete, BIANCA", "Spia, BIANCA", "Strega, BIANCA",
            "Templare, BIANCA", "Traditore, BIANCA", "Vampiro, NERA", "Veggente, BIANCA", "Viaggiatore, BIANCA"
        }
    )
    public void testControlloVeggente(String nomeRuolo, Aura aura)
    {
        cambiaRuolo(nomeRuolo);
        verificaControlloVeggente(aura);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, VILLAGGIO", "Assassino, NON_VILLAGGIO", "Angelo custode, NON_VILLAGGIO", "Azzeccagarbugli, NON_VILLAGGIO",
            "Bardo, VILLAGGIO", "Bocca di rosa, NON_VILLAGGIO", "Borgomastro, NON_VILLAGGIO", "Becchino, VILLAGGIO", "Bracconiere, VILLAGGIO",
            "Cacciatore, VILLAGGIO", "Cacciatore di vampiri, VILLAGGIO", "Capo branco, NON_VILLAGGIO", "Capo gilda, NON_VILLAGGIO",
            "Cappuccetto rosso, VILLAGGIO", "Contadino eroe, VILLAGGIO", "Contadino mostro, VILLAGGIO", "Contadino normale, VILLAGGIO",
            "Eremita, VILLAGGIO", "Ghoul, NON_VILLAGGIO", "Giovane lupo, NON_VILLAGGIO", "Giulietta, NON_VILLAGGIO", "Giullare, NON_VILLAGGIO",
            "Guardia, VILLAGGIO", "Guardia corrotta, NON_VILLAGGIO", "Guaritore, VILLAGGIO", "Inquisitore, NON_VILLAGGIO",
            "Ladra, NON_VILLAGGIO", "Lupo del branco, NON_VILLAGGIO", "Lupo reietto, NON_VILLAGGIO", "Lupo solitario, NON_VILLAGGIO",
            "Mago, VILLAGGIO", "Medium, VILLAGGIO", "Megera, NON_VILLAGGIO", "Mercante, NON_VILLAGGIO", "Monaco, VILLAGGIO",
            "Negromante, NON_VILLAGGIO", "Nosferatu, NON_VILLAGGIO", "Nonna, VILLAGGIO", "Oratore, NON_VILLAGGIO", "Oste, VILLAGGIO",
            "Pazzo, NON_VILLAGGIO", "Peccatore, VILLAGGIO", "Posseduto, NON_VILLAGGIO", "Prete, VILLAGGIO", "Spia, NON_VILLAGGIO",
            "Strega, VILLAGGIO", "Templare, NON_VILLAGGIO", "Traditore, NON_VILLAGGIO", "Vampiro, NON_VILLAGGIO", "Viaggiatore, NON_VILLAGGIO"
        }
    )
    public void testControlloSensitiva(String nomeRuolo, EsitoControlloSensitiva esito)
    {
        cambiaRuolo(nomeRuolo);
        assertThat(giocatore.controlloSensitiva()).isEqualTo(esito);
    }

    private void verificaCorrettoPassaggioPosseduto()
    {
        verificaPassaggioPossedutoRiuscito();
        verificaFazione(POSSEDUTO);
        verificaControlloVeggente(NERA);
        controlloMediumAuraNera();
        verificaVero(isPosseduto());
    }

    @ParameterizedTest @MethodSource("getAbbinamentiPartiteNosferatu")
    public void testVittoriaProgenieNosferatu(String tipoLupo, String nomeRuolo)
    {
        String nomeLupo = "Lucio";
        String[][] giocatori = new String[][] { { nomeLupo, tipoLupo }, { "Werner", "Nosferatu" }, { "Alex", "Ghoul" } };
        verificaPartitaNosferatu(nomeRuolo, giocatori, nomeLupo, VITTORIA);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi", "Contadino normale", "Ghoul",
            "Giullare", "Guardia", "Guardia corrotta", "Inquisitore", "Mercante", "Monaco", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore",
            "Prete", "Spia", "Templare", "Viaggiatore"
        }
    )
    public void testVittoriaProgenieVampiro(String nomeRuolo)
    {
        Partita partita = new Partita(new String[][] { { "Angel", "Vampiro" }, { "Doyle", "Ghoul" } });
        cambiaRuolo(nomeRuolo);
        verificaAttaccoVampiro(RIUSCITO);
        assertThat(giocatore.getEsitoPartita(partita)).isEqualTo(VITTORIA);
    }

    @ParameterizedTest @MethodSource("getAbbinamentiPartiteNosferatu")
    public void testSconfittaProgenieNosferatu(String tipoLupo, String nomeRuolo)
    {
        String nomeNosferatu = "Werner";
        String[][] giocatori = new String[][] { { "Lucio", tipoLupo }, { nomeNosferatu, "Nosferatu" }, { "Alex", "Ghoul" } };
        verificaPartitaNosferatu(nomeRuolo, giocatori, nomeNosferatu, SCONFITTA);
    }

    @ParameterizedTest @CsvSource({ "Altra guardia" }) public void testMortePostGildata(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaEsitoGildata(MORTO);
    }

    @ParameterizedTest
    @CsvSource({ "Altra guardia, RIUSCITO", "Angelo custode, RIUSCITO", "Assassino, RIUSCITO", "Azzeccagarbugli, RIUSCITO" })
    public void testGuarigione(String nome, EsitoGuarigione esito)
    {
        cambiaRuolo(nome);
        assertThat(giocatore.guarigione()).isEqualTo(esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Assassino, RIUSCITO", "Angelo custode, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO",
            "Becchino, RIUSCITO", "Giulietta, GIULIETTA_BECCATA"
        }
    )
    public void testAttaccoCapoBranco(String nomeRuolo, EsitoAttacco esito)
    {
        verificaAttaccoLupo(nomeRuolo, "Capo branco", esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Angelo custode, RIUSCITO", "Assassino, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO",
            "Giulietta, GIULIETTA_BECCATA"
        }
    )
    public void testAttaccoLupoBranco(String nomeRuolo, EsitoAttacco esito)
    {
        verificaAttaccoLupo(nomeRuolo, "Lupo del branco", esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Angelo custode, RIUSCITO", "Assassino, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO",
            "Giulietta, GIULIETTA_BECCATA"
        }
    )
    public void testAttaccoLupoReietto(String nomeRuolo, EsitoAttacco esito)
    {
        verificaAttaccoLupo(nomeRuolo, "Lupo reietto", esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Angelo custode, RIUSCITO", "Assassino, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO",
            "Giulietta, GIULIETTA_BECCATA"
        }
    )
    public void testAttaccoLupoSolitario(String nomeRuolo, EsitoAttacco esito)
    {
        verificaAttaccoLupo(nomeRuolo, "Lupo solitario", esito);
    }

    @Test public void testSegnalazioneOratore()
    {
        giocatore.segnalazioneOratore();
        verificaVero(isSegnalatoOratore());
        giocatore.annullaSegnalazioneOratore();
        verificaFalso(isSegnalatoOratore());
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoLupiFallitoPerProtezione(String tipoLupo)
    {
        Ruolo ruolo = getRuolo(tipoLupo);
        giocatore.aggiungiProtezione(ruolo);
        verificaAttaccoLupi(tipoLupo, FALLITO);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, NON_MISTICO", "Angelo custode, NON_MISTICO", "Assassino, NON_MISTICO", "Azzeccagarbugli, NON_MISTICO",
            "Bardo, NON_MISTICO", "Becchino, NON_MISTICO", "Bocca di rosa, NON_MISTICO", "Boia, NON_MISTICO", "Borgomastro, NON_MISTICO",
            "Bracconiere, NON_MISTICO", "Cacciatore, NON_MISTICO", "Cacciatore di vampiri, NON_MISTICO", "Capo branco, NON_MISTICO",
            "Capo gilda, NON_MISTICO", "Cappuccetto rosso, NON_MISTICO", "Contadino eroe, NON_MISTICO",
            "Contadino discendente dei lupi, NON_MISTICO", "Contadino mostro, NON_MISTICO", "Contadino normale, NON_MISTICO",
            "Eremita, NON_MISTICO", "Ghoul, NON_MISTICO", "Giovane lupo, NON_MISTICO", "Giulietta, NON_MISTICO", "Giullare, NON_MISTICO",
            "Goblin, MISTICO", "Guardia, NON_MISTICO", "Guardia corrotta, NON_MISTICO", "Guaritore, MISTICO", "Inquisitore, NON_MISTICO",
            "Ladra, NON_MISTICO", "Leprecauno, MISTICO", "Lupo del branco, NON_MISTICO", "Lupo reietto, NON_MISTICO",
            "Lupo solitario, NON_MISTICO", "Medium, MISTICO", "Megera, MISTICO", "Mercante, NON_MISTICO", "Monaco, NON_MISTICO",
            "Negromante, MISTICO", "Nonna, NON_MISTICO", "Nosferatu, NON_MISTICO", "Oratore, NON_MISTICO", "Oste, NON_MISTICO",
            "Pazzo, NON_MISTICO", "Peccatore, NON_MISTICO", "Posseduto, NON_MISTICO", "Prete, NON_MISTICO", "Sidhe, MISTICO",
            "Spia, NON_MISTICO", "Sensitiva, MISTICO", "Strega, MISTICO", "Templare, NON_MISTICO", "Traditore, NON_MISTICO",
            "Vampiro, NON_MISTICO", "Veggente, MISTICO", "Viaggiatore, NON_MISTICO"
        }
    )
    public void testControlloMago(String nomeRuolo, Misticismo misticismo)
    {
        cambiaRuolo(nomeRuolo);
        assertThat(giocatore.controlloMago()).isEqualTo(misticismo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Mago", "Medium", "Megera", "Mercante", "Monaco",
            "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva",
            "Strega", "Templare", "Traditore", "Veggente", "Viaggiatore"
        }
    )
    public void testVampirizzazioneFallitaGiocatoreProtetto(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        giocatore.aggiungiProtezione(getRuolo("Vampiro"));
        verificaAttaccoVampiro(FALLITO);
    }

    @Test public void testRiconoscimentoNegromante()
    {
        cambiaRuolo("Becchino");
        riconosciNegromante();
        verificaFazione(NEGROMANTE);
        verificaAuraMedium(BIANCA);
        verificaControlloVeggente(BIANCA);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare",
            "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Traditore", "Vampiro", "Veggente",
            "Viaggiatore"
        }
    )
    public void testNonBecchino(String nomeRuolo)
    {
        cambiaRuolo(nomeRuolo);
        verificaFalso(isBecchino());
    }

    @Test public void testBecchino()
    {
        cambiaRuolo("Becchino");
        verificaVero(isBecchino());
    }

    private boolean isBecchino() { return giocatore.isBecchino(); }

    private void riconosciNegromante() { giocatore.riconosciNegromante(); }

    private void verificaAttaccoFallito(EsitoAttacco valore) { verificaAttacco(valore, FALLITO); }

    private boolean isSegnalatoOratore() { return giocatore.isSegnalatoOratore(); }

    private void verificaProgenizzazioneNosferatu(String nomeRuolo, EsitoAttacco esito)
    {
        cambiaRuolo(nomeRuolo);
        verificaAttacco(giocatore.progenizzazioneNosferatu(), esito);
    }

    private void verificaAttaccoLupo(String nomeRuolo, String tipoLupo, EsitoAttacco esito)
    {
        cambiaRuolo(nomeRuolo);
        verificaAttaccoLupi(tipoLupo, esito);
    }

    private void verificaPartitaNosferatu
    (
        String nomeRuolo, String[][] giocatori, String nomeEliminato, EsitoPartita esito
    )
    {
        cambiaRuolo(nomeRuolo);
        giocatore.progenizzazioneNosferatu();
        Partita partita = new Partita(giocatori);
        assertThat(giocatore.getEsitoPartita(partita)).isEqualTo(NON_FINITO);
        int numeroVoti = 2;
        partita.incrementaVoti(nomeEliminato, numeroVoti);
        partita.terminaVotazioni();
        partita.incrementaVoti(nomeEliminato, numeroVoti);
        partita.terminaBallottaggio();
        partita.terminaNotte();
        assertThat(giocatore.getEsitoPartita(partita)).isEqualTo(esito);
    }

    private static Stream<Arguments> getAbbinamentiPartiteNosferatu()
    {
        return Stream.of
        (
            Arguments.of("Capo branco", "Assassino"), Arguments.of("Lupo del branco", "Assassino"),
            Arguments.of("Lupo reietto", "Assassino"), Arguments.of("Lupo solitario", "Assassino")
        );
    }

    private void controlloMediumAuraNera() { verificaAuraMedium(NERA); }

    private void verificaAuraMedium(Aura aura) { verificaAura(giocatore.controlloMedium(), aura); }

    private boolean isPosseduto() { return giocatore.isPosseduto(); }

    private void romeizzazione() { giocatore.romeizzazione(); }

    private boolean isGiulietta() { return giocatore.isGiulietta(); }

    private void verificaSconfittaGiocatoreCriminalizzato(String[][] giocatori)
    {
        verificaEsitoPartitaGiocatoreCriminalizzato(giocatori, SCONFITTA);
    }

    private void verificaEsitoPartitaGiocatoreCriminalizzato(String[][] giocatori, EsitoPartita esito)
    {
        verificaEsitoGildata(RIUSCITO);
        verificaCriminale();
        verificaEsitoPartita(giocatori, esito);
    }

    private void verificaEsitoPartitaRomeo(String[][] giocatori)
    {
        romeizzazione();
        verificaEsitoPartita(giocatori, SCONFITTA);
    }

    private void verificaEsitoPartita(String[][] giocatori, EsitoPartita sconfitta)
    {
        assertThat(giocatore.getEsitoPartita(new Partita(giocatori))).isEqualTo(sconfitta);
    }

    private void verificaCriminale()
    {
        verificaFazione(CRIMINALI);
        verificaVero(giocatore.isCriminale());
    }

    private boolean isLadra() { return giocatore.isLadra(); }

    private boolean isLupoExNonna() { return giocatore.isLupoExNonna(); }

    private boolean isVampiro() { return giocatore.isVampiro(); }

    private boolean isEremita() { return giocatore.isEremita(); }

    private boolean isSensitiva() { return giocatore.isSensitiva(); }

    private boolean isCacciatoreDiVampiri() { return giocatore.isCacciatoreDiVampiri(); }

    private void verificaNomeRuolo(String nomeRuolo, String soluzione)
    {
        cambiaRuolo(nomeRuolo);
        assertThat(giocatore.getNomeRuolo()).isEqualTo(soluzione);
    }

    private boolean isMegera() { return giocatore.isMegera(); }

    private boolean isContadinoLupo() { return giocatore.isContadinoLupo(); }

    private boolean isContadinoEroe() { return giocatore.isContadinoEroe(); }

    private boolean isContadino() { return giocatore.isContadino(); }

    private void verificaPassaggioPossedutoRiuscito() { verificaAttacco(giocatore.passaPosseduto(), RIUSCITO); }

    private void verificaEsitoVampirizzazione(String nomeRuolo, EsitoAttacco esito)
    {
        cambiaRuolo(nomeRuolo);
        verificaAttaccoVampiro(esito);
    }

    private void verificaAttaccoVampiro(EsitoAttacco esito) { verificaAttacco(giocatore.vampirizzazione(), esito); }

    private boolean isLupoSolitario() { return giocatore.isLupoSolitario(); }

    private void verificaControlloVeggente(Aura aura) { verificaAura(giocatore.controlloVeggente(), aura); }

    private void verificaNonMaledetto() { verificaFalso(isMaledetto()); }

    private void verificaMaledetto() { verificaVero(isMaledetto()); }

    private boolean isMaledetto() { return giocatore.isMaledetto(); }

    private void annullaMaledizione() { giocatore.annullaMaledizione(); }

    private void verificaEsitoGildata(EsitoAttacco esito) { verificaAttacco(giocatore.gildata(), esito); }

    private void lupizzazioneContadino(String tipoLupo)
    {
        cambiaRuolo("Contadino discendente dei lupi");
        verificaAttaccoLupi(tipoLupo, CONTADINO_LUPO_BECCATO);
        verificaAura(giocatore.controlloVeggente(), NERA);
    }

    private void verificaLupoSolitarioSvegliaCappuccettoRosso()
    {
        verificaAttaccoLupoSolitario(ULTIMO_LUPO_SVEGLIA_CAPPUCCETTO_ROSSO);
    }

    private boolean isGuaritore() { return giocatore.isGuaritore(); }

    private void utilizzaCappuccettoRosso() { cambiaRuolo("Cappuccetto rosso"); }

    private void verificaAttaccoLupoSolitario(EsitoAttacco esito)
    {
        verificaAttaccoLupi("Lupo solitario", esito);
    }

    private void verificaAttaccoLupi(String tipoLupo, EsitoAttacco esito)
    {
        assertThat(giocatore.attaccoLupi(getRuolo(tipoLupo))).isEqualTo(esito);
    }

    private boolean isCappuccettoRosso() { return giocatore.isCappuccettoRosso(); }

    private boolean isNonna() { return giocatore.isNonna(); }

    private boolean isCapoGilda() { return giocatore.isCapoGilda(); }

    private boolean isNegromante() { return giocatore.isNegromante(); }

    private void verificaAccusabile() { verificaVero(isAccusabile()); }

    private boolean isCacciatore() { return giocatore.isCacciatore(); }

    private void verificaNonAccusabile() { verificaFalso(isAccusabile()); }

    private void segnalazioneInquisitore() { giocatore.segnalazioneInquisitore(); }

    private boolean isAccusabile() { return giocatore.isAccusabile(); }

    private void segnalazioneAzzeccagarbugli() { giocatore.segnalazioneAzzeccagarbugli(); }

    private void incrementaVoti() { giocatore.incrementaVoti(ESEMPIO_VOTI); }

    private boolean isLupo() { return giocatore.isLupo(); }

    private boolean isBracconiere() { return giocatore.isBracconiere(); }

    private void verificaFalso(boolean valore) { assertThat(valore).isFalse(); }

    private void verificaAttaccoAssassino(EsitoAttacco esito) { verificaAttacco(giocatore.attaccoAssassino(), esito); }

    private void verificaAttacco(EsitoAttacco valore, EsitoAttacco risultato)
    {
        assertThat(valore).isEqualTo(risultato);
    }

    private void protezioneAngeloCustode() { giocatore.protezioneAngeloCustode(); }

    private void verificaNumeroVoti(int numeroVoti) { assertThat(giocatore.getNumeroVoti()).isEqualTo(numeroVoti); }

    private void verificaNonAmato() { assertThat(isAmato()).isFalse(); }

    private void cambiaRuolo(String nomeRuolo) { giocatore.cambiaRuolo(getRuolo(nomeRuolo)); }

    private Ruolo getRuolo(String nomeRuolo) { return FACTORY.getRuolo(nomeRuolo); }

    private void verificaVero(boolean valore) { assertThat(valore).isTrue(); }

    private boolean isAmato() { return giocatore.isAmato(); }

    private void verificaFazione(Fazione fazione) { assertThat(giocatore.getFazione()).isEqualTo(fazione); }

    private void verificaAura(Aura aura, Aura risultato) { assertThat(aura).isEqualTo(risultato); }

}