package alessandro.stamera.wherewolfserver.classi.gestione_partita;

import alessandro.stamera.wherewolfserver.classi.attributi_ruolo.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Aura.BIANCA;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Aura.NERA;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoControlloSensitiva.NON_VILLAGGIO;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoControlloSensitiva.VILLAGGIO;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita.*;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Fazione.NEGROMANTE;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Fazione.POSSEDUTO;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Misticismo.MISTICO;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Misticismo.NON_MISTICO;
import static java.util.Arrays.stream;
import static org.assertj.core.api.Assertions.*;

public final class TestPartita
{

    private static final String ERRORE_ROGO_SALTATO =
        "Il Villaggio non ha trovato accordo su chi mandare al rogo: non viene bruciato nessuno!";

    private Partita partita;

    @Test public void testBallottaggioPuro()
    {
        String[][] giocatori = new String[][] { { "Giulio", "Pazzo" }, { "Cesare", "Peccatore" }, { "Augusto", "Prete" } };
        inizializzaPartita(giocatori);
        int[] numeroVoti = new int[] { 2, 1 };
        for(int i = 0; i < numeroVoti.length; i++) incrementaVoti(giocatori[i][0], numeroVoti[i]);
        terminaVotazioni();
        verificaAccusati(giocatori[0][0], giocatori[1][0]);
    }

    @Test public void testUnanimita()
    {
        String[][] giocatori = new String[][] { { "Annibale", "Guaritore" }, { "Rodolfo", "Assassino" } };
        inizializzaPartita(giocatori);
        int posizione = 0;
        incrementaVoti(giocatori[posizione][0], 3);
        terminaVotazioni();
        verificaAccusati(giocatori[posizione][0]);
    }

    @Test public void testPareggioPrimoPosto()
    {
        String[][] soluzioni = new String[][] { { "Gabriella", "Capo branco" }, { "Ezio", "Giullare" }, { "Marta", "Prete" } };
        inizializzaPartita(soluzioni);
        for(String[] soluzione : soluzioni) incrementaVoti(soluzione[0], 1);
        terminaVotazioni();
        verificaAccusati(soluzioni[0][0], soluzioni[1][0], soluzioni[2][0]);
    }

    @Test public void testPareggioSecondoPosto()
    {
        String[][] soluzioni = new String[][] { { "Aldo", "Pazzo" }, { "Giovanni", "Guaritore" }, { "Giacomo", "Leprecauno" } };
        inizializzaPartita(soluzioni);
        int[] numeroVoti = new int[]{ 2, 1, 1 };
        for(int i = 0; i < numeroVoti.length; i++) incrementaVoti(soluzioni[i][0], numeroVoti[i]);
        terminaVotazioni();
        verificaAccusati(soluzioni[0][0], soluzioni[1][0], soluzioni[2][0]);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore",
            "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Traditore", "Vampiro",
            "Veggente", "Viaggiatore"
        }
    )
    public void testAngeloCustodeAccusatoNonPresente(String nomeRuolo)
    {
        String nomeAngelo = "Domenico", nome = "Pamela";
        inizializzaPartita(new String[][] { { nomeAngelo, "Angelo custode" }, { nome, nomeRuolo } });
        segnalazioneAngeloCustode(nome);
        incrementaVoti(nome, 3);
        terminaVotazioni();
        verificaAccusati(nomeAngelo);
        verificaNonAccusato(nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore",
            "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Traditore", "Vampiro",
            "Veggente", "Viaggiatore"
        }
    )
    public void testAngeloCustodeAccusatoPresente(String nomeRuolo)
    {
        String nomeAngelo = "Michelle", nomeAmato = "Fiona", nomeAccusato = "Biagio";
        String[][] giocatori = new String[][] { { nomeAngelo, "Angelo custode" }, { nomeAmato, nomeRuolo }, { nomeAccusato, "Ladra" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeAmato);
        for(String[] giocatore : giocatori) incrementaVoti(giocatore[0], 2);
        terminaVotazioni();
        verificaAccusati(nomeAccusato, nomeAngelo);
        verificaNonAccusato(nomeAmato);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi",
            "Contadino eroe", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore",
            "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco",
            "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Spia", "Strega",
            "Templare", "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAttaccoAssassino(String nomeRuolo)
    {
        String nomeVittima = "Federico";
        inizializzaPartita(new String[][] { { "Giovanni", "Assassino" }, { nomeVittima, nomeRuolo } });
        verificaAttaccoAssassino(nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto",
            "Prete", "Sidhe", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testAttaccoStregatoAssassino(String nomeRuolo)
    {
        String nomeVittima = "Maddalena";
        inizializzaPartita(new String[][] { { "Barbara", "Assassino" }, { nomeVittima, nomeRuolo }, { "Giuseppe", "Strega" } });
        protezioneStrega(nomeVittima);
        verificaAttaccoAssassino(nomeVittima);
    }

    @Test public void testAttaccoGiuliettaStregataAssassino()
    {
        String nomeVittima = "Maddalena", nomeStrega = "Giuseppe";
        inizializzaPartita(new String[][] { { "Barbara", "Assassino" }, { nomeVittima, "Giulietta" }, { nomeStrega, "Strega" } });
        romeizzazione(nomeStrega);
        protezioneStrega(nomeVittima);
        verificaAttaccoAssassino(nomeVittima);
    }

    @Test public void testAttaccoContadinoMostroStregatoAssassino()
    {
        String nomeVittima = "Maddalena";
        inizializzaPartita(new String[][] { { "Barbara", "Assassino" }, { nomeVittima, "Contadino mostro" }, { "Giuseppe", "Strega" } });
        String messaggio = "La Strega (Giuseppe) ha cercato di proteggere il Contadino Mostro (Maddalena).\nAvvisa Giuseppe della sua morte.";
        assertThatIllegalArgumentException().isThrownBy(() -> protezioneStrega(nomeVittima)).withMessage(messaggio);
        verificaAttaccoAssassino(nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi",
            "Contadino eroe", "Contadino mostro", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Posseduto", "Prete", "Sensitiva", "Sidhe",
            "Spia", "Strega", "Templare", "Traditore", "Vampiro", "Veggente"
        }
    )
    public void testAttaccoAssassinoRomeo(String nomeRuolo)
    {
        String nomeVittima = "Federico", nomeGiulietta = "Giulia";
        inizializzaPartita(new String[][] { { "Giovanni", "Assassino" }, { nomeVittima, nomeRuolo }, { nomeGiulietta, "Giulietta" } });
        romeizzazione(nomeVittima);
        String messaggio = "Federico è Romeo.\nAvvisa anche Giulia (Giulietta) del fatto che deve morire.";
        verificaEccezioneAttaccoAssassino(nomeVittima, messaggio);
        terminaNotte();
        verificaEliminati(nomeVittima, nomeGiulietta);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi",
            "Contadino eroe", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore",
            "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco",
            "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Spia", "Templare",
            "Traditore", "Vampiro", "Veggente"
        }
    )
    public void testAttaccoAssassinoStregato(String nomeRuolo)
    {
        String nomeVittima = "Federico";
        inizializzaPartita(new String[][] { { "Giovanni", "Assassino" }, { nomeVittima, nomeRuolo }, { "Giulia", "Strega" } });
        protezioneStrega(nomeVittima);
        attaccoAssassino(nomeVittima);
        terminaNotte();
        verificaEliminati(nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra",
            "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante",
            "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Spia", "Templare", "Traditore",
            "Vampiro", "Veggente"
        }
    )
    public void testAttaccoAssassinoStregatoAmato(String nomeRuolo)
    {
        String nomeVittima = "Federico", nomeAngelo = "Pino";
        String[][] giocatori =
            new String[][] { { "Giovanni", "Assassino" }, { nomeVittima, nomeRuolo }, { "Giulia", "Strega" }, { nomeAngelo, "Angelo custode" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeVittima);
        protezioneStrega(nomeVittima);
        String messaggio =
            "L'attacco dell'amato (Federico) da parte dell'Assassino (Giovanni) causa la morte del suo Angelo custode (Pino).\nAvvisa Pino " +
            "dell'attacco subito.";
        verificaEccezioneAttaccoAssassino(nomeVittima, messaggio);
        terminaNotte();
        verificaEliminati(nomeAngelo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra",
            "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante",
            "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Spia", "Strega", "Templare",
            "Traditore", "Vampiro", "Veggente"
        }
    )
    public void testAttaccoAssassinoAmato(String nomeRuolo)
    {
        String nomeVittima = "Federico", nomeAngelo = "Giulia";
        inizializzaPartita(new String[][] { { "Giovanni", "Assassino" }, { nomeVittima, nomeRuolo }, { nomeAngelo, "Angelo custode" } });
        segnalazioneAngeloCustode(nomeVittima);
        String messaggio =
            "L'attacco dell'amato (Federico) da parte dell'Assassino (Giovanni) causa la morte del suo Angelo custode (Giulia).\nAvvisa Giulia " +
            "dell'attacco subito.";
        verificaEccezioneAttaccoAssassino(nomeVittima, messaggio);
        terminaNotte();
        verificaEliminati(nomeAngelo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi",
            "Contadino eroe", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore",
            "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco",
            "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Spia", "Strega",
            "Templare", "Traditore", "Vampiro", "Veggente"
        }
    )
    public void testAttaccoAmatoAssassino(String nomeRuolo)
    {
        String nomeAngelo = "Enzo", nomeAssassino = "Barbara", nomeVittima = "Maddalena";
        inizializzaPartita(new String[][] { { nomeAngelo, "Angelo custode" }, { nomeAssassino, "Assassino" }, { nomeVittima, nomeRuolo } });
        verificaAttaccoAssassinoAmato(nomeVittima, nomeAssassino, nomeAngelo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto",
            "Prete", "Sidhe", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testGuarigioneAngeloPostAttaccoAmato(String nomeRuolo)
    {
        String nomeAngelo = "Enzo", nomeAssassino = "Barbara", nomeVittima = "Maddalena";
        inizializzaPartita(new String[][] { { nomeAngelo, "Angelo custode" }, { nomeAssassino, "Assassino" }, { nomeVittima, nomeRuolo } });
        segnalazioneAngeloCustode(nomeVittima);
        String messaggio =
            "L'attacco dell'amato (Maddalena) da parte dell'Assassino (Barbara) causa la morte del suo Angelo custode (Enzo).\nAvvisa Enzo " +
            "dell'attacco subito.";
        verificaEccezioneAttaccoAssassino(nomeVittima, messaggio);
        guarisci(nomeAngelo);
        terminaNotte();
        verificaNonEliminati(nomeAngelo, nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto",
            "Prete", "Sidhe", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testAttaccoAmatoRomeoAssassino(String nomeRuolo)
    {
        String nomeAngelo = "Enzo", nomeAssassino = "Barbara", nomeVittima = "Maddalena";
        inizializzaPartita(new String[][] { { nomeAngelo, "Angelo custode" }, { nomeAssassino, "Assassino" }, { nomeVittima, nomeRuolo } });
        romeizzazione(nomeVittima);
        verificaAttaccoAssassinoAmato(nomeVittima, nomeAssassino, nomeAngelo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore",
            "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia",
            "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testAttaccoAmatoStregatoAssassino(String nomeRuolo)
    {
        String nomeAngelo = "Enzo", nomeAssassino = "Barbara", nomeVittima = "Maddalena";
        String[][] giocatori =
            new String[][] { { "Willow", "Strega" }, { nomeAngelo, "Angelo custode" }, { nomeAssassino, "Assassino" }, { nomeVittima, nomeRuolo } };
        inizializzaPartita(giocatori);
        protezioneStrega(nomeVittima);
        verificaAttaccoAssassinoAmato(nomeVittima, nomeAssassino, nomeAngelo);
    }

    @Test public void testAttaccoContadinoMostroAmatoStregatoAssassino()
    {
        String nomeAngelo = "Enzo", nomeAssassino = "Barbara", nomeVittima = "Maddalena";
        String[][] giocatori = new String[][]
        {
            { "Willow", "Strega" }, { nomeAngelo, "Angelo custode" }, { nomeAssassino, "Assassino" }, { nomeVittima, "Contadino mostro" }
        };
        inizializzaPartita(giocatori);
        String messaggio = "La Strega (Willow) ha cercato di proteggere il Contadino Mostro (Maddalena).\nAvvisa Willow della sua morte.";
        assertThatIllegalArgumentException().isThrownBy(() -> protezioneStrega(nomeVittima)).withMessage(messaggio);
        verificaAttaccoAssassinoAmato(nomeVittima, nomeAssassino, nomeAngelo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto",
            "Prete", "Sidhe", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testAttaccoAmatoAssassinoAngeloCustodeRomeo(String nomeRuolo)
    {
        String nomeAngelo = "Enzo", nomeAssassino = "Barbara", nomeVittima = "Maddalena";
        inizializzaPartita(new String[][] { { nomeAngelo, "Angelo custode" }, { nomeAssassino, "Assassino" }, { nomeVittima, nomeRuolo } });
        romeizzazione(nomeAngelo);
        verificaAttaccoAssassinoAmato(nomeVittima, nomeAssassino, nomeAngelo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore",
            "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia",
            "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testAttaccoAmatoAssassinoAngeloCustodeStregato(String nomeRuolo)
    {
        String nomeAngelo = "Enzo", nomeAssassino = "Barbara", nomeVittima = "Maddalena";
        String[][] giocatori = new String[][]
        {
            { "Willow", "Strega" }, { nomeAngelo, "Angelo custode" }, { nomeAssassino, "Assassino" }, { nomeVittima, nomeRuolo }
        };
        inizializzaPartita(giocatori);
        protezioneStrega(nomeVittima);
        verificaAttaccoAssassinoAmato(nomeVittima, nomeAssassino, nomeAngelo);
    }

    @Test public void testAttaccoContadinoMostroAmatoAssassinoAngeloCustodeStregato()
    {
        String nomeAngelo = "Enzo", nomeAssassino = "Barbara", nomeVittima = "Maddalena";
        String[][] giocatori = new String[][]
        {
            { "Willow", "Strega" }, { nomeAngelo, "Angelo custode" }, { nomeAssassino, "Assassino" }, { nomeVittima, "Contadino mostro" }
        };
        inizializzaPartita(giocatori);
        String messaggio = "La Strega (Willow) ha cercato di proteggere il Contadino Mostro (Maddalena).\nAvvisa Willow della sua morte.";
        assertThatIllegalArgumentException().isThrownBy(() -> protezioneStrega(nomeVittima)).withMessage(messaggio);
        verificaAttaccoAssassinoAmato(nomeVittima, nomeAssassino, nomeAngelo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Bardo", "Becchino", "Boia", "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco",
            "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul",
            "Giulietta", "Giullare", "Goblin", "Guardia", "Guaritore", "Giovane lupo", "Inquisitore", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Strega", "Templare", "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAccusaSegnalazioneAzzeccagarbugli(String ruolo)
    {
        String nome = "Matteo";
        String[][] giocatori = new String[][] { { nome, ruolo }, { "Ivan", "Oratore" }, { "Miriam", "Assassino" } };
        inizializzaPartita(giocatori);
        segnalazioneAzzeccagarbugli(nome);
        for(int i = 1; i < giocatori.length; i++) incrementaVoti(giocatori[i][0], 1);
        terminaVotazioni();
        verificaAccusati(nome, giocatori[1][0], giocatori[2][0]);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Bardo", "Becchino", "Boia", "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco",
            "Cappuccetto rosso", "Contadino eroe", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giulietta", "Giullare", "Goblin",
            "Guardia", "Guaritore", "Giovane lupo", "Inquisitore", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Monaco", "Negromante", "Nonna", "Nosferatu", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sensitiva", "Sidhe",
            "Templare"
        }
    )
    public void testSegnalazioneAzzeccagarbugliAmato(String nomeRuolo)
    {
        String nomeAmato = "Carmela", nomeAzzeccagarbugli = "Matteo", nomeAngelo = "Carmine";
        String[][] giocatori =
            new String[][] { { nomeAngelo, "Angelo custode" }, { nomeAmato, nomeRuolo }, { nomeAzzeccagarbugli, "Azzeccagarbugli" } };
        inizializzaPartita(giocatori);
        segnalazioneAzzeccagarbugli(nomeAmato);
        segnalazioneAngeloCustode(nomeAmato);
        incrementaVoti(nomeAzzeccagarbugli, 2);
        terminaVotazioni();
        verificaAccusati(nomeAngelo, nomeAzzeccagarbugli);
        verificaNonAccusato(nomeAmato);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoLupiAngeloCustode(String nomeLupo)
    {
        String nomeAngeloCustode = "Walter";
        inizializzaPartita(new String[][] { { nomeAngeloCustode, "Angelo custode" }, { "Amelia", "Spia" }, { "Tony", nomeLupo } });
        attaccoLupi(nomeLupo, nomeAngeloCustode);
        terminaNotte();
        verificaEliminazione(nomeAngeloCustode);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoLupiAngeloCustodeRomeizzato(String tipoLupo)
    {
        String nome = "Luca", nomeLupo = "Mario";
        inizializzaPartita(new String[][] { { nome, "Angelo custode" }, { nomeLupo, tipoLupo }, { "Lucio", "Giulietta" } });
        romeizzazione(nome);
        String messaggio = "Luca non muore perché Romeo.\nAvvisa i lupi della sua mancata morte.";
        verificaAttaccoLupiAngeloCustodeFallito(tipoLupo, nome, messaggio);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoLupiAngeloCustodeStregato(String tipoLupo)
    {
        String nome = "Gregorio";
        inizializzaPartita(new String[][] { { nome, "Angelo custode"}, { "Vinicio", "Strega" }, { "Francesca", tipoLupo } });
        protezioneStrega(nome);
        String messaggio = "Gregorio non muore perché protetto dalla Strega.\nAvvisa i lupi della sua mancata morte.";
        verificaAttaccoLupiAngeloCustodeFallito(tipoLupo, nome, messaggio);
    }

    @ParameterizedTest @MethodSource("getEsempioAttaccoAmato")
    public void testAttaccoLupiAmato(String tipoLupo, String nomeRuolo, String messaggio)
    {
        String nomeAngeloCustode = "Erode", nomeAmato = "Giuseppe";
        inizializzaPartita(new String[][] { { nomeAngeloCustode, "Angelo custode" }, { "Maria", tipoLupo }, { nomeAmato, nomeRuolo } });
        segnalazioneAngeloCustode(nomeAmato);
        verificaEliminazioneAngeloCustodeAttaccoAmato(tipoLupo, messaggio, nomeAmato, nomeAngeloCustode);
    }

    @Test public void testAttaccoGiovaneLupoAmatoCapoBranco()
    {
        String nomeAngeloCustode = "Erode", nomeAmato = "Giuseppe", tipoLupo = "Capo branco";
        inizializzaPartita(new String[][] { { nomeAngeloCustode, "Angelo custode" }, { "Maria", tipoLupo }, { nomeAmato, "Giovane lupo" } });
        segnalazioneAngeloCustode(nomeAmato);
        String messaggio =
            "Il Capo branco (Maria) non può attaccare il Giovane lupo amato (Giuseppe).\nAvvisa l'Angelo custode (Erode) della sua morte.";
        verificaEliminazioneAngeloCustodeAttaccoAmato(tipoLupo, messaggio, nomeAmato, nomeAngeloCustode);
    }

    @ParameterizedTest @MethodSource("getEsempioAttaccoAmato")
    public void testAttaccoLupiAmatoAngeloCustodeRomeizzato(String tipoLupo, String nomeRuolo, String messaggio)
    {
        String nomeAngeloCustode = "Erode", nomeAmato = "Giuseppe";
        inizializzaPartita(new String[][] { { nomeAngeloCustode, "Angelo custode" }, { "Maria", tipoLupo }, { nomeAmato, nomeRuolo } });
        segnalazioneAngeloCustode(nomeAmato);
        romeizzazione(nomeAngeloCustode);
        verificaEliminazioneAngeloCustodeAttaccoAmato(tipoLupo, messaggio, nomeAmato, nomeAngeloCustode);
    }

    @ParameterizedTest @MethodSource("getEsempioAttaccoAmato")
    public void testAttaccoLupiAmatoAngeloCustodeStregato(String tipoLupo, String nomeRuolo, String messaggio)
    {
        String nomeAngeloCustode = "Erode", nomeAmato = "Giuseppe";
        String[][] giocatori =
            new String[][] { { nomeAngeloCustode, "Angelo custode" }, { "Maria", tipoLupo }, { nomeAmato, nomeRuolo }, { "Wanda", "Strega" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeAmato);
        protezioneStrega(nomeAngeloCustode);
        verificaEliminazioneAngeloCustodeAttaccoAmato(tipoLupo, messaggio, nomeAmato, nomeAngeloCustode);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare",
            "Guardia", "Guardia corrotta", "Inquisitore", "Ladra", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mercante", "Monaco",
            "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia", "Templare", "Vampiro", "Viaggiatore"
        }
    )
    public void testSegnalazioneInquisitoreMisticoAssente(String nomeRuolo)
    {
        String nomeVittima = "Raffaele", nomeInquisitore = "Andrea";
        inizializzaPartita(new String[][] { { nomeInquisitore, "Inquisitore" }, { nomeVittima, nomeRuolo } });
        segnalazioneInquisitore(nomeVittima);
        incrementaVoti(nomeInquisitore, 2);
        terminaVotazioni();
        verificaAccusati(nomeInquisitore);
    }

    @ParameterizedTest
    @CsvSource({ "Goblin", "Guaritore", "Leprecauno", "Mago", "Medium", "Megera", "Negromante", "Sensitiva", "Sidhe", "Strega", "Veggente" })
    public void testSegnalazioneInquisitoreMisticoPresente(String nomeRuolo)
    {
        String nomeMistico = "Alberto";
        String[][] giocatori = new String[][] { { nomeMistico, nomeRuolo }, { "Tania", "Pazzo" } };
        inizializzaPartita(giocatori);
        segnalazioneInquisitore(nomeMistico);
        for(String[] giocatore : giocatori) incrementaVoti(giocatore[0], 2);
        terminaVotazioni();
        verificaAccusati(nomeMistico, giocatori[1][0]);
    }

    @ParameterizedTest
    @CsvSource({ "Goblin", "Guaritore", "Leprecauno", "Mago", "Medium", "Megera", "Negromante", "Sensitiva", "Sidhe", "Strega", "Veggente" })
    public void testSegnalazioneInquisitoreMisticoAssenteAmato(String nomeRuolo)
    {
        String nome = "Irvano";
        String[][] giocatori = new String[][] { { "Elena", "Angelo custode" }, { nome, nomeRuolo }, { "Luca", "Inquisitore" } };
        inizializzaPartita(giocatori);
        int posizioneVoto = 2;
        segnalazioneInquisitore(nome);
        segnalazioneAngeloCustode(nome);
        incrementaVoti(giocatori[posizioneVoto][0], 2);
        terminaVotazioni();
        verificaAccusati(giocatori[posizioneVoto][0], giocatori[0][0]);
    }

    @ParameterizedTest
    @CsvSource({ "Goblin", "Guaritore", "Leprecauno", "Mago", "Medium", "Megera", "Negromante", "Sensitiva", "Sidhe", "Strega", "Veggente" })
    public void testSegnalazioneInquisitoreMisticoPresenteAmato(String nomeRuolo)
    {
        String nomeSegnalato = "Davide";
        String[][] giocatori = new String[][] { { "Antonio", "Angelo custode" }, { nomeSegnalato, nomeRuolo }, { "Matteo", "Inquisitore" } };
        inizializzaPartita(giocatori);
        segnalazioneInquisitore(nomeSegnalato);
        segnalazioneAngeloCustode(nomeSegnalato);
        incrementaVoti(nomeSegnalato, 2);
        terminaVotazioni();
        verificaAccusati(giocatori[0][0]);
    }

    @Test public void testAttaccoAssassinoContadinoMostroNottiSuccessive()
    {
        String nomeVittima = "Mario";
        String[][] soluzioni = new String[][] { { "Pietro", "Assassino" }, { nomeVittima, "Contadino mostro" }, { "Maria", "Contadino eroe" } };
        inizializzaPartita(soluzioni);
        terminaNotte();
        attaccoAssassino(nomeVittima);
        terminaNotte();
        for(int i = 0; i < soluzioni.length - 1; i++) verificaEliminazione(soluzioni[i][0]);
    }

    @Test public void testSoloGuardie()
    {
        inizializzaPartita(new String[][] { { "Sara", "Guardia" }, { "Elisa", "Altra guardia" } });
        verificaVero(partita.isSoloGuardie());
    }

    @Test public void testNoGuardie()
    {
        inizializzaPartita(new String[][] { { "Cristian", "Pazzo" }, { "Alessio", "Capo gilda" } });
        verificaVero(partita.isNoGuardie());
    }

    @Test public void testNoCreatureOmbra()
    {
        inizializzaPartita(new String[][] { { "Clark", "Angelo custode" }, { "Lois", "Azzeccagarbugli" }, { "Jonathan", "Contadino eroe" } });
        verificaVero(partita.isNoCreatureOmbra());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Becchino", "Borgomastro", "Bracconiere", "Cacciatore", "Cacciatore di vampiri",
            "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe", "Contadino normale", "Eremita", "Ghoul",
            "Giulietta", "Giullare", "Guardia", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Mago", "Medium", "Mercante", "Monaco",
            "Nonna", "Oratore", "Oste", "Pazzo", "Prete", "Templare", "Traditore", "Sidhe", "Spia", "Strega", "Veggente", "Viaggiatore"
        }
    )
    public void testPotereBardoAuraChiara(String nomeRuolo)
    {
        String nome = "Otello";
        inizializzaPartita(new String[][] { { "Isabella", "Bardo" }, { nome, nomeRuolo } });
        verificaControlloVeggente(nome, BIANCA);
        verificaVero(getCantoBardo());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Becchino", "Borgomastro", "Bracconiere", "Cacciatore", "Cacciatore di vampiri",
            "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe", "Contadino normale", "Eremita", "Ghoul",
            "Giulietta", "Giullare", "Guardia", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Mago", "Medium", "Mercante", "Monaco",
            "Nonna", "Oratore", "Oste", "Pazzo", "Prete", "Templare", "Traditore", "Sidhe", "Spia", "Strega", "Veggente"
        }
    )
    public void testUltimoCantoBardoVeggenteAuraChiara(String nomeRuolo)
    {
        String nomeVeggente = "Sibilla", nome = "Otello";
        inizializzaPartita(new String[][] { { "Isabella", "Bardo" }, { nome, nomeRuolo }, { nomeVeggente, "Veggente" } });
        verificaControlloVeggente(nome, BIANCA);
        attaccoAssassino(nomeVeggente);
        terminaNotte();
        verificaVero(getCantoBardo());
        terminaNotte();
        verificaFalso(getCantoBardo());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Becchino", "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Cappuccetto rosso",
            "Contadino discendente dei lupi", "Contadino eroe", "Contadino normale", "Eremita", "Guardia", "Guaritore", "Mago", "Medium", "Monaco",
            "Nonna", "Oste", "Peccatore", "Prete", "Strega", "Veggente",
        }
    )
    public void testPotereBardoVillaggio(String nomeRuolo)
    {
        String nome = "Otello";
        inizializzaPartita(new String[][] { { "Isabella", "Bardo" }, { nome, nomeRuolo }, { "Pierfrancesco", "Sensitiva" } });
        verificaControlloSensitiva(nome, VILLAGGIO);
        verificaVero(getCantoBardo());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Becchino", "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Cappuccetto rosso",
            "Contadino discendente dei lupi", "Contadino eroe", "Contadino normale", "Eremita", "Guardia", "Guaritore", "Mago", "Medium",
            "Monaco", "Nonna", "Oste", "Peccatore", "Prete", "Strega", "Veggente"
        }
    )
    public void testPotereBardoVillaggioUltimoControlloSensitiva(String nomeRuolo)
    {
        String nome = "Otello";
        inizializzaPartita(new String[][] { { "Isabella", "Bardo" }, { nome, nomeRuolo }, { "Pierfrancesco", "Sensitiva" } });
        verificaControlloSensitiva(nome, VILLAGGIO);
        attaccoAssassino(nome);
        terminaNotte();
        verificaVero(getCantoBardo());
        terminaNotte();
        verificaNienteCantoBardo();
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Assassino", "Bocca di rosa", "Boia", "Capo branco", "Giovane lupo", "Guardia corrotta", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Megera", "Negromante", "Nosferatu", "Peccatore", "Posseduto", "Vampiro"
        }
    )
    public void testPotereBardoAuraOscura(String nomeRuolo)
    {
        String nome = "Ezio";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Virginio", "Bardo" } });
        verificaControlloVeggente(nome, NERA);
        verificaNienteCantoBardo();
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Assassino", "Bocca di rosa", "Boia", "Capo branco", "Giovane lupo", "Guardia corrotta", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Megera", "Negromante", "Nosferatu", "Peccatore", "Posseduto", "Vampiro"
        }
    )
    public void testUltimoCantoBardoVeggenteAuraOscura(String nomeRuolo)
    {
        String nomeVeggente = "Sibilla", nome = "Otello";
        inizializzaPartita(new String[][] { { "Isabella", "Bardo" }, { nome, nomeRuolo }, { nomeVeggente, "Veggente" } });
        verificaControlloVeggente(nome, NERA);
        attaccoAssassino(nomeVeggente);
        terminaNotte();
        verificaFalso(getCantoBardo());
        terminaNotte();
        verificaFalso(getCantoBardo());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Angelo custode", "Assassino", "Azzeccagarbugli", "Bocca di rosa", "Boia", "Borgomastro", "Capo branco", "Capo gilda", "Ghoul",
            "Giovane lupo", "Giulietta", "Giullare", "Guardia corrotta", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Megera", "Mercante", "Negromante", "Nosferatu", "Oratore", "Pazzo", "Posseduto", "Templare", "Traditore", "Sidhe",
            "Spia", "Vampiro", "Viaggiatore"
        }
    )
    public void testPotereBardoNonVillaggio(String nomeRuolo)
    {
        String nome = "Ezio";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Virginio", "Bardo" }, { "Odessa", "Sensitiva" } });
        verificaControlloSensitiva(nome, NON_VILLAGGIO);
        verificaNienteCantoBardo();
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Angelo custode", "Assassino", "Azzeccagarbugli", "Bocca di rosa", "Boia", "Borgomastro", "Capo branco", "Capo gilda", "Ghoul",
            "Giovane lupo", "Giullare", "Guardia corrotta", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Megera", "Mercante", "Negromante", "Nosferatu", "Oratore", "Pazzo", "Posseduto", "Templare", "Traditore", "Sidhe",
            "Spia", "Vampiro", "Viaggiatore"
        }
    )
    public void testPotereBardoNonVillaggioUltimoControlloSensitiva(String nomeRuolo)
    {
        String nome = "Ezio";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Virginio", "Bardo" }, { "Odessa", "Sensitiva" }, { "Jack", "Assassino" } });
        verificaControlloSensitiva(nome, NON_VILLAGGIO);
        attaccoAssassino(nome);
        terminaNotte();
        verificaNienteCantoBardo();
        terminaNotte();
        verificaNienteCantoBardo();
    }

    @Test public void testPerdenteBallottaggio()
    {
        String[][] giocatori = new String[][] { { "Davide", "Prete" }, { "Margherita", "Guardia" } };
        inizializzaPartita(giocatori);
        for(String[] giocatore : giocatori) incrementaVoti(giocatore[0], 1);
        terminaVotazioni();
        int[] numeroVoti = new int[] { 1, 2 };
        for(int i = 0; i < numeroVoti.length; i++) incrementaVoti(giocatori[i][0], numeroVoti[i]);
        terminaBallottaggio();
        terminaNotte();
        verificaEliminazione(giocatori[1][0]);
        verificaNonEliminati(giocatori[0][0]);
    }

    @Test public void testPareggioBallottaggio()
    {
        String[][] giocatori = new String[][]{ { "Francesco", "Capo branco" }, { "Luca", "Altra guardia" } };
        inizializzaPartita(giocatori);
        for(String[] giocatore : giocatori) incrementaVoti(giocatore[0], 2);
        terminaVotazioni();
        for(String[] giocatore : giocatori) incrementaVoti(giocatore[0], 1);
        assertThatIllegalArgumentException().isThrownBy(this::terminaBallottaggio).withMessage(ERRORE_ROGO_SALTATO);
        terminaNotte();
        verificaNonEliminati(estraiNomiGiocatori(giocatori));
    }

    @ParameterizedTest @CsvSource({ "Bocca di rosa", "Azzeccagarbugli" })
    public void testRogoAnnullatoOratore(String nomeRuolo)
    {
        String[][] giocatori = new String[][] { { "Mario", nomeRuolo }, { "Dina", "Negromante" }, { "Enrica", "Oratore" } };
        inizializzaPartita(giocatori);
        for(int i = 0; i < giocatori.length - 1; i++) incrementaVoti(giocatori[i][0], 2);
        terminaVotazioni();
        incrementaVoti(giocatori[0][0], 3);
        assertThatIllegalArgumentException().isThrownBy(this::terminaBallottaggio).withMessage(ERRORE_ROGO_SALTATO);
        terminaNotte();
        verificaNonEliminati(estraiNomiGiocatori(giocatori));
    }

    @Test public void testSegnalazioneOratore()
    {
        String[][] giocatori = new String[][] { { "Antonella", "Prete" }, { "Luca", "Peccatore" }, { "Margherita", "Azzeccagarbugli" } };
        inizializzaPartita(giocatori);
        for(String[] giocatore : giocatori) incrementaVoti(giocatore[0], 1);
        terminaVotazioni();
        for(int i = 0; i < giocatori.length - 1; i++) segnalazioneOratore(giocatori[i][0]);
        incrementaVoti(giocatori[1][0], 3);
        assertThatIllegalArgumentException().isThrownBy(this::terminaBallottaggio).withMessage(ERRORE_ROGO_SALTATO);
        terminaNotte();
        verificaNonEliminati(estraiNomiGiocatori(giocatori));
    }

    @Test public void testSegnalazioneOratoreNonRiuscita()
    {
        String[][] giocatori = new String[][] { { "Aldo", "Capo branco" }, { "Giovanni", "Lupo del branco" }, { "Giacomo", "Giovane lupo" } };
        inizializzaPartita(giocatori);
        for(String[] giocatore : giocatori) incrementaVoti(giocatore[0], 1);
        terminaVotazioni();
        int posizione = 2;
        segnalazioneOratore(giocatori[0][0]);
        incrementaVoti(giocatori[posizione][0], 3);
        terminaBallottaggio();
        terminaNotte();
        verificaEliminazione(giocatori[posizione][0]);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Bardo", "Becchino", "Boia", "Bracconiere", "Cacciatore", "Capo branco",
            "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe", "Contadino mostro", "Contadino normale",
            "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra",
            "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Monaco", "Negromante", "Nonna",
            "Nosferatu", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Spia", "Strega", "Templare", "Vampiro",
            "Veggente"
        }
    )
    public void testPotereBorgomastro(String ruolo)
    {
        String nome = "Tania", nomeBoccaRosa = "Francesco", tipoLupo = "Capo branco", nomeBorgomastro = "Jacopo";
        String[][] giocatori = new String[][]
        {
            { nomeBorgomastro, "Borgomastro" }, { "Isra", "Angelo custode" }, { nome, ruolo }, { nomeBoccaRosa, "Bocca di rosa" },
            { "Alex", tipoLupo }
        };
        inizializzaPartita(giocatori);
        attaccoLupi(tipoLupo, nomeBoccaRosa);
        incrementaVoti(nomeBorgomastro, 2);
        incrementaVoti(nome, 3);
        terminaVotazioni();
        verificaFalso(isSegnalazioneBorgomastroAvvenuta());
        partita.segnalazioneBorgomastro(nome);
        verificaVero(isSegnalazioneBorgomastroAvvenuta());
        incrementaVoti(nome, 1);
        incrementaVoti(nomeBorgomastro, 1);
        terminaBallottaggio();
        terminaNotte();
        verificaEliminati(nome);
    }

    @Test public void testPotereBracconiereDueLupi()
    {
        String[][] giocatori =
            new String[][] { { "Giulia", "Capo branco" }, { "Federico", "Giovane lupo" }, { "Carmine", "Bracconiere" }, { "Luisa", "Prete" } };
        inizializzaPartita(giocatori);
        segnalazioneBracconiere();
        int posizioneVittima = 3;
        attaccoLupi(giocatori[0][1], giocatori[posizioneVittima][0]);
        terminaNotte();
        verificaEliminazione(giocatori[posizioneVittima][0]);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto" })
    public void testAttaccoUltimoLupoBranco(String tipoLupo)
    {
        String nomeLupo = "Pasquale", nomeCacciatore = "Gregorio";
        inizializzaPartita(new String[][] { { nomeLupo, tipoLupo }, { nomeCacciatore, "Cacciatore" }, { "Cristina", "Leprecauno" } });
        String messaggio = "Pasquale è l'ultimo lupo rimasto in gioco.\nAvvisalo dell'attacco fallito al Cacciatore (Gregorio).";
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeCacciatore)).withMessage(messaggio);
        terminaNotte();
        verificaNonEliminati(nomeLupo, nomeCacciatore);
    }

    @Test public void testAttaccoNormaleCacciatore()
    {
        String lupo = "Lupo del branco", nomeLupo = "Biagio", nomeCacciatore = "Francesco";
        inizializzaPartita(new String[][] { { nomeLupo, lupo }, { nomeCacciatore, "Cacciatore" }, { "Cristina", "Giovane lupo" } });
        attaccoLupi(lupo, nomeCacciatore);
        terminaNotte();
        verificaEliminazione(nomeCacciatore);
        verificaNonEliminati(lupo);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Giovane lupo", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoNosferatuLupi(String nomeRuolo)
    {
        String nomeVittima = "Gianmaria", nomeNosferatu = "Augusta";
        inizializzaPartita(new String[][] { { "Augusta", "Nosferatu" }, { nomeVittima, nomeRuolo }, { "Raimondo", "Assassino" } });
        attaccoAssassino(nomeVittima);
        String messaggio = "Impossibile progenizzare il " + nomeRuolo + " (Gianmaria).\nAvvisa il Nosferatu (Augusta) della sua morte.";
        assertThatIllegalArgumentException().isThrownBy(() -> progenizzazioneNosferatu(nomeVittima)).withMessage(messaggio);
        terminaNotte();
        verificaEliminati(nomeNosferatu);
        verificaNonEliminati(nomeVittima);
    }

    @Test public void testAttaccoNosferatuContadinoMostro()
    {
        String nomeVittima = "Gianmaria", nomeNosferatu = "Augusta", tipoLupo = "Lupo del branco", nomeLupo = "Renato";
        inizializzaPartita(new String[][] { { "Augusta", "Nosferatu" }, { nomeVittima, "Contadino mostro" }, { nomeLupo, tipoLupo } });
        String messaggioLupo =
            "L'attacco al Contadino mostro (Gianmaria) causa la morte anche del lupo attaccante (Renato).\nAvvisa entrambi i giocatori della " +
            "loro morte.";
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeVittima)).withMessage(messaggioLupo);
        String messaggioNosferatu = "Impossibile progenizzare il Contadino mostro (Gianmaria).\nAvvisa il Nosferatu (Augusta) della sua morte.";
        assertThatIllegalArgumentException().isThrownBy(() -> progenizzazioneNosferatu(nomeVittima)).withMessage(messaggioNosferatu);
        terminaNotte();
        verificaEliminati(nomeNosferatu, nomeLupo);
        verificaNonEliminati(nomeVittima);
    }

    @Test public void testAttaccoNosferatuContadinoMostroRomeo()
    {
        String nomeVittima = "Gianmaria", nomeLupo = "Renato", nomeGiulietta = "Maria";
        inizializzaPartita
        (
            new String[][]
            {
                { "Augusta", "Nosferatu" }, { nomeVittima, "Contadino mostro" }, { nomeLupo, "Assassino" }, { nomeGiulietta, "Giulietta" }
            }
        );
        romeizzazione(nomeVittima);
        verificaAssassinioRomeo(nomeVittima, nomeGiulietta);
        String messaggioNosferatu = "Gianmaria è Romeo.\nAvvisa il Nosferatu (Augusta) della mancata progenizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> progenizzazioneNosferatu(nomeVittima)).withMessage(messaggioNosferatu);
        terminaNotte();
        verificaEliminati(nomeVittima);
    }

    @ParameterizedTest @CsvSource
    ({ "Eremita", "Guaritore", "Leprecauno", "Mago", "Medium", "Megera", "Negromante", "Sidhe", "Strega", "Sensitiva" })
    public void testAttaccoNosferatuFallito(String nomeRuolo)
    {
        String nomeVittima = "Paolo";
        inizializzaPartita(new String[][] { { "Assunta", "Nosferatu" }, { nomeVittima, nomeRuolo }, { "Franca", "Assassino" } });
        attaccoAssassino(nomeVittima);
        progenizzazioneNosferatu(nomeVittima);
        terminaNotte();
        verificaEliminati(nomeVittima);
    }

    @Test public void testNumeroSenzaFazione()
    {
        inizializzaPartita(new String[][] { { "Raffaello", "Ghoul" }, { "Mattia", "Peccatore" }, { "Leonardo", "Pazzo" } });
        verificaNumeroIntero(partita.getNumeroSenzaFazioneVivi(), 2);
    }

    @Test public void testNumeroLupi()
    {
        inizializzaPartita(new String[][] { { "Aurora", "Lupo del branco" }, { "Elisa", "Lupo reietto" }, { "Mohamed", "Capo branco" } });
        verificaNumeroIntero(partita.getNumeroLupiBrancoVivi(), 3);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino normale", "Ghoul", "Giullare", "Guardia", "Guardia corrotta", "Inquisitore", "Mercante", "Monaco", "Nonna", "Oratore",
            "Oste", "Pazzo", "Peccatore", "Prete", "Spia", "Templare, RIUSCITO", "Vampiro", "Viaggiatore"
        }
    )
    public void testAttaccoNosferatuRiuscito(String nomeRuolo)
    {
        String nome = "Marco", nomeAssassino = "Rolando";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Tina", "Nosferatu" }, { nomeAssassino, "Assassino" } });
        attaccoAssassino(nome);
        progenizzazioneNosferatu(nome);
        terminaNotte();
        verificaNonEliminati(nome);
        incrementaVoti(nomeAssassino, 2);
        terminaVotazioni();
        incrementaVoti(nomeAssassino, 2);
        terminaBallottaggio();
        verificaFazioneNosferatu(nome);
        verificaVittoriaGiocatore(nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino normale", "Giullare", "Guardia", "Guardia corrotta", "Inquisitore", "Mercante", "Monaco", "Nonna", "Oratore", "Oste",
            "Pazzo", "Peccatore", "Prete", "Spia", "Templare, RIUSCITO", "Viaggiatore"
        }
    )
    public void testAttaccoNosferatuConGhoulRiuscito(String nomeRuolo)
    {
        String nome = "Marco", nomeAssassino = "Rolando";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Tina", "Nosferatu" }, { nomeAssassino, "Assassino" }, { "Pino", "Ghoul" } });
        attaccoAssassino(nome);
        progenizzazioneNosferatu(nome);
        terminaNotte();
        verificaNonEliminati(nome);
        incrementaVoti(nomeAssassino, 2);
        terminaVotazioni();
        incrementaVoti(nomeAssassino, 2);
        terminaBallottaggio();
        verificaFazioneNosferatu(nome);
        verificaVittoriaGiocatore(nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "'Capo branco', 'Impossibile progenizzare il Capo branco (Marco).\nAvvisa il Nosferatu (Luca) della sua morte.'",
            "'Lupo del branco', 'Impossibile progenizzare il Lupo del branco (Marco).\nAvvisa il Nosferatu (Luca) della sua morte.'",
            "'Lupo reietto', 'Impossibile progenizzare il Lupo reietto (Marco).\nAvvisa il Nosferatu (Luca) della sua morte.'",
            "'Lupo solitario', 'Impossibile progenizzare il Lupo solitario (Marco).\nAvvisa il Nosferatu (Luca) della sua morte.'"
        }
    )
    public void testSuicidioLupo(String tipoLupo, String messaggioErrore)
    {
        String nomeVittima = "Marco", nomeNosferatu = "Luca";
        inizializzaPartita(new String[][] { { nomeVittima, tipoLupo }, { nomeNosferatu, "Nosferatu" } });
        verificaMorteGhoul(tipoLupo, nomeVittima, messaggioErrore, nomeNosferatu);
        verificaNonEliminati(nomeVittima);
    }

    @Test public void testBloccoAttaccoPazzo()
    {
        String tipoLupo = "Lupo reietto", nomePazzo = "Angel", nomeVittima = "Xander";
        inizializzaPartita(new String[][] { { "Spike", "Lupo reietto" }, { nomePazzo, "Pazzo" }, { "Xander", "Giullare" } });
        attaccoLupi(tipoLupo, nomePazzo);
        terminaNotte();
        verificaEliminazione(nomePazzo);
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeVittima))
            .withMessage("Il Pazzo è morto. L'attacco dei lupi non può essere eseguito.");
        verificaNonEliminati(nomeVittima);
    }

    @Test public void testInizioCrociata()
    {
        String tipoLupo = "Capo branco", nomeVittima = "Chloe";
        inizializzaPartita(new String[][] { { "Yorgos", tipoLupo }, { "James", "Templare" }, { nomeVittima, "Inquisitore" } });
        verificaAttaccoLupiRiuscito(tipoLupo, nomeVittima);
        verificaVero(isCrociataAvviata());
    }

    @Test public void testMancatoInizioCrociata()
    {
        String tipoLupo = "Capo branco", nomeVittima = "Eve";
        inizializzaPartita(new String[][] { { "Daniel", tipoLupo }, { "Wesley", "Inquisitore" }, { nomeVittima, "Goblin" } });
        verificaAttaccoLupiRiuscito(tipoLupo, nomeVittima);
        verificaFalso(isCrociataAvviata());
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
        String nomeVittima = "Antonio";
        inizializzaPartita(new String[][] { { nomeVittima, nomeRuolo }, { "Davide", "Capo gilda" } });
        assertThatNoException().isThrownBy(() -> gildata(nomeVittima));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Angelo custode", "Assassino", "Boia", "Ghoul", "Giulietta", "Giullare", "Goblin", "Guardia corrotta", "Inquisitore", "Ladra",
            "Leprecauno", "Megera", "Negromante", "Nosferatu", "Pazzo", "Posseduto", "Sidhe", "Spia", "Templare", "Vampiro"
        }
    )
    public void testCriminalizzazioneCapoGildaFallita(String nomeRuolo)
    {
        String nomeVittima = "Antonio";
        inizializzaPartita(new String[][] { { nomeVittima, nomeRuolo }, { "Davide", "Capo gilda" } });
        verificaFallimentoGildata(nomeVittima, "Impossibile criminalizzare " + nomeVittima + ".");
    }

    @ParameterizedTest @CsvSource
    (
        { "Altra guardia", "Capo branco", "Contadino mostro", "Giovane lupo", "Guardia", "Lupo del branco", "Lupo reietto", "Lupo solitario" }
    )
    public void testCriminalizzazioneCapoGildaMorto(String nomeRuolo)
    {
        String nomeVittima = "Arturo", nomeCapoGilda = "Raffaele";
        inizializzaPartita(new String[][] { { nomeVittima, nomeRuolo }, { nomeCapoGilda, "Capo gilda" } });
        verificaMorteCapoGilda(nomeVittima, "Impossibile criminalizzare Arturo.\nIl Capo gilda (Raffaele) muore.", nomeCapoGilda);
    }

    @ParameterizedTest @CsvSource
    (
        { "Altra guardia", "Capo branco", "Contadino mostro", "Giovane lupo", "Guardia", "Lupo del branco", "Lupo reietto", "Lupo solitario" }
    )
    public void testCriminalizzazioneCapoGildaAmatoMorto(String nomeRuolo)
    {
        String nomeVittima = "Arturo", nomeCapoGilda = "Raffaele";
        inizializzaPartita(new String[][] { { nomeVittima, nomeRuolo }, { nomeCapoGilda, "Capo gilda" } });
        segnalazioneAngeloCustode(nomeCapoGilda);
        verificaMorteCapoGilda(nomeVittima, "Impossibile criminalizzare Arturo.\nIl Capo gilda (Raffaele) muore.", nomeCapoGilda);
    }

    @ParameterizedTest @CsvSource
    (
        { "Altra guardia", "Capo branco", "Contadino mostro", "Giovane lupo", "Guardia", "Lupo del branco", "Lupo reietto", "Lupo solitario" }
    )
    public void testCriminalizzazioneCapoGildaRomeoMorto(String nomeRuolo)
    {
        String nomeVittima = "Arturo", nomeCapoGilda = "Raffaele";
        inizializzaPartita(new String[][] { { nomeVittima, nomeRuolo }, { nomeCapoGilda, "Capo gilda" }, { "Maria", "Giulietta" } });
        romeizzazione(nomeCapoGilda);
        verificaMorteCapoGilda(nomeVittima, "Impossibile criminalizzare Arturo.\nIl Capo gilda (Raffaele) muore.", nomeCapoGilda);
    }

    @ParameterizedTest @CsvSource
    (
        { "Altra guardia", "Capo branco", "Contadino mostro", "Giovane lupo", "Guardia", "Lupo del branco", "Lupo reietto", "Lupo solitario" }
    )
    public void testCriminalizzazioneCapoGildaStregatoMorto(String nomeRuolo)
    {
        String nomeVittima = "Arturo", nomeCapoGilda = "Raffaele";
        inizializzaPartita(new String[][] { { nomeVittima, nomeRuolo }, { nomeCapoGilda, "Capo gilda" }, { "Tullio", "Strega" } });
        protezioneStrega(nomeCapoGilda);
        verificaMorteCapoGilda(nomeVittima, "Impossibile criminalizzare Arturo.\nIl Capo gilda (Raffaele) muore.", nomeCapoGilda);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Capo branco, 'Il Contadino discendente dei lupi (Arturo) è stato attaccato dai Lupi del branco, pertanto adesso fa parte della " +
            "loro fazione.\nSveglia Arturo e fagli riconoscere gli altri lupi.'",
            "Lupo del branco, 'Il Contadino discendente dei lupi (Arturo) è stato attaccato dai Lupi del branco, pertanto adesso fa parte " +
            "della loro fazione.\nSveglia Arturo e fagli riconoscere gli altri lupi.'",
            "Lupo reietto, 'Il Contadino discendente dei lupi (Arturo) è stato attaccato dai Lupi del branco, pertanto adesso fa parte della " +
            "loro fazione.\nSveglia Arturo e fagli riconoscere gli altri lupi.'",
            "Lupo solitario, 'Il Contadino discendente dei lupi (Arturo) è stato attaccato dal Lupo solitario, pertanto anche lui diventa tale" +
            ".\nSveglia Arturo e fagli riconoscere il Lupo solitario che lo ha attaccato.'"
        }
    )
    public void testCriminalizzazioneCapoGildaMortoContadinoLupizzato(String tipoLupo, String messaggio)
    {
        String nomeVittima = "Arturo", nomeCapoGilda = "Raffaele", nomeLupo = "Ale";
        String[][] giocatori =
            new String[][] { { nomeVittima, "Contadino discendente dei lupi" }, { nomeCapoGilda, "Capo gilda" }, { nomeLupo, tipoLupo } };
        inizializzaPartita(giocatori);
        verificaVittimaSbagliata(tipoLupo, nomeVittima, messaggio);
        verificaMorteCapoGilda(nomeVittima, "Impossibile criminalizzare Arturo.\nIl Capo gilda (Raffaele) muore.", nomeCapoGilda);
    }

    @Test public void testCriminalizzazioneBecchino()
    {
        String nomeVittima = "Giulia";
        inizializzaPartita(new String[][] { { nomeVittima, "Becchino" }, { "Tania", "Capo gilda" } });
        riconosciNegromante();
        verificaFallimentoGildata(nomeVittima, "Impossibile criminalizzare " + nomeVittima + ".");
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Capo branco, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dai Lupi del branco, pertanto adesso fa parte della " +
            "loro fazione.\nSveglia Mario e fagli riconoscere gli altri lupi.'",
            "Lupo del branco, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dai Lupi del branco, pertanto adesso fa parte della " +
            "loro fazione.\nSveglia Mario e fagli riconoscere gli altri lupi.'",
            "Lupo reietto, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dai Lupi del branco, pertanto adesso fa parte della " +
            "loro fazione.\nSveglia Mario e fagli riconoscere gli altri lupi.'",
            "Lupo solitario, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dal Lupo solitario, pertanto anche lui diventa tale" +
            ".\nSveglia Mario e fagli riconoscere il Lupo solitario che lo ha attaccato.'"
        }
    )
    public void testCriminalizzazioneContadinoLupo(String tipoLupo, String messaggio)
    {
        String nomeVittima = "Mario", nomeCapoGilda = "Andrea";
        inizializzaPartita
        (
            new String[][] { { "Sara", tipoLupo }, { nomeVittima, "Contadino discendente dei lupi" }, { nomeCapoGilda, "Capo gilda" } }
        );
        verificaVittimaSbagliata(tipoLupo, nomeVittima, messaggio);
        verificaMorteCapoGilda(nomeVittima, "Impossibile criminalizzare Mario.\nIl Capo gilda (Andrea) muore.", nomeCapoGilda);
    }

    @Test public void testCriminalizzazioneContadinoMostro()
    {
        String nomeVittima = "Alberto", nomeCapoGilda = "Andrea";
        inizializzaPartita(new String[][] { { nomeVittima, "Contadino mostro" }, { nomeCapoGilda, "Capo gilda" } });
        String messaggio = "Impossibile criminalizzare " + nomeVittima + ".\nIl Capo gilda (" + nomeCapoGilda + ") muore.";
        verificaMorteCapoGilda(nomeVittima, messaggio, nomeCapoGilda);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Capo branco, 'Dal momento che non ci sono altri lupi del branco, il Cappuccetto rosso (Elena) riconosce il Capo branco (Andrea).'",
            "Lupo del branco, 'Dal momento che non ci sono altri lupi del branco, il Cappuccetto rosso (Elena) riconosce il Lupo del branco " +
            "(Andrea).'",
            "Lupo reietto, 'Dal momento che non ci sono altri lupi del branco, il Cappuccetto rosso (Elena) riconosce il Lupo reietto (Andrea).'",
            "Lupo solitario, 'Andrea è il Lupo solitario. Cappuccetto rosso (Elena) si sveglia e lo riconosce.'"
        }
    )
    public void testNessunaProtezioneCappuccettoRosso(String tipoLupo, String messaggio)
    {
        String nomeVittima = "Elena";
        inizializzaPartita(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Andrea", tipoLupo } });
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeVittima)).withMessage(messaggio);
        terminaNotte();
        verificaEliminazione(nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto" })
    public void testNessunaProtezioneCappuccettoRossoMorteNonna(String tipoLupo)
    {
        String nomeNonna = "Manfredi", nomeCappuccettoRosso = "Pina";
        String[][] giocatori = new String[][]
        {
            { nomeNonna, "Nonna" }, { "Damiano", tipoLupo }, { nomeCappuccettoRosso, "Cappuccetto rosso" }, { "Tony", "Lupo solitario" }
        };
        inizializzaPartita(giocatori);
        incrementaVoti(nomeNonna, 3);
        terminaVotazioni();
        incrementaVoti(nomeNonna, 2);
        terminaBallottaggio();
        String messaggio =
            "Dal momento che non ci sono altri lupi del branco, il Cappuccetto rosso (Pina) riconosce il " + tipoLupo + " (Damiano).";
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeCappuccettoRosso)).withMessage(messaggio);
        terminaNotte();
        verificaEliminati(nomeNonna, nomeCappuccettoRosso);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testGuarigioneContadinoMostro(String tipoLupo)
    {
        String nomeContadino = "Graziano", nomeGuaritore = "Perla", nomeLupo = "Leonardo";
        inizializzaPartita(new String[][] { { nomeContadino, "Contadino mostro" }, { nomeLupo, tipoLupo }, { nomeGuaritore, "Guaritore" } });
        String messaggio =
            "L'attacco al Contadino mostro (Graziano) causa la morte anche del lupo attaccante (Leonardo).\nAvvisa entrambi i giocatori della " +
            "loro morte.";
        verificaVittimaSbagliata(tipoLupo, nomeContadino, messaggio);
        guarisci(nomeContadino);
        terminaNotte();
        verificaEliminati(nomeGuaritore, nomeLupo);
        verificaNonEliminati(nomeContadino);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Capo branco, 'Il Contadino discendente dei lupi (Graziano) è stato attaccato dai Lupi del branco, pertanto adesso fa parte della " +
            "loro fazione.\nSveglia Graziano e fagli riconoscere gli altri lupi.'",
            "Lupo del branco, 'Il Contadino discendente dei lupi (Graziano) è stato attaccato dai Lupi del branco, pertanto adesso fa parte " +
            "della loro fazione.\nSveglia Graziano e fagli riconoscere gli altri lupi.'",
            "Lupo reietto, 'Il Contadino discendente dei lupi (Graziano) è stato attaccato dai Lupi del branco, pertanto adesso fa parte della " +
            "loro fazione.\nSveglia Graziano e fagli riconoscere gli altri lupi.'",
            "Lupo solitario, 'Il Contadino discendente dei lupi (Graziano) è stato attaccato dal Lupo solitario, pertanto anche lui diventa " +
            "tale.\nSveglia Graziano e fagli riconoscere il Lupo solitario che lo ha attaccato.'"
        }
    )
    public void testGuarigioneContadinoLupo(String tipoLupo, String messaggio)
    {
        String nomeContadino = "Graziano", nomeLupo = "Leonardo";
        String[][] giocatori = new String[][]
        {
            { nomeContadino, "Contadino discendente dei lupi" }, { nomeLupo, tipoLupo }, { "Fabrizio", "Guaritore" }, { "Gea", "Assassino" }
        };
        inizializzaPartita(giocatori);
        verificaVittimaSbagliata(tipoLupo, nomeContadino, messaggio);
        attaccoAssassino(nomeContadino);
        guarisci(nomeContadino);
        terminaNotte();
        verificaNonEliminati(nomeContadino);
    }

    @ParameterizedTest @CsvSource({ "1, 2" }) public void testContrattaccoContadinoMostro(int posizioneVittima)
    {
        String nomeContadinoMostro = "Carmine";
        String[][] giocatori =
            new String[][] { { nomeContadinoMostro, "Contadino mostro" }, { "Carmela", "Peccatore" }, { "Giulia", "Posseduto" } };
        inizializzaPartita(giocatori);
        contrattaccoContadinoMostro(nomeContadinoMostro, giocatori, giocatori[posizioneVittima][0]);
        verificaEliminazione(giocatori[posizioneVittima][0]);
    }

    @ParameterizedTest @CsvSource({ "Assassino", "Altra guardia" })
    public void testRomeoGiuliettaMortiPerContrattaccoGiuliettaContadinoMostro(String nomeRuolo)
    {
        String nomeContadinoMostro = "Carmine", nomeGiulietta = "Carmela", nomeRomeo = "Giulia";
        String[][] giocatori =
            new String[][] { { nomeContadinoMostro, "Contadino mostro" }, { nomeGiulietta, "Giulietta" }, { nomeRomeo, nomeRuolo } };
        inizializzaPartita(giocatori);
        romeizzazione(nomeRomeo);
        contrattaccoContadinoMostro(nomeContadinoMostro, giocatori, nomeGiulietta);
        verificaPartitePerseRomeoGiulietta(nomeGiulietta, nomeRomeo);
    }

    @ParameterizedTest @CsvSource({ "Assassino", "Altra guardia" })
    public void testRomeoGiuliettaMortiPerContrattaccoRomeoContadinoMostro(String nomeRuolo)
    {
        String nomeContadinoMostro = "Carmine", nomeGiulietta = "Carmela", nomeRomeo = "Giulia";
        String[][] giocatori =
            new String[][] { { nomeContadinoMostro, "Contadino mostro" }, { nomeGiulietta, "Giulietta" }, { nomeRomeo, nomeRuolo } };
        inizializzaPartita(giocatori);
        romeizzazione(nomeRomeo);
        contrattaccoContadinoMostro(nomeContadinoMostro, giocatori, nomeRomeo);
        verificaPartitePerseRomeoGiulietta(nomeGiulietta, nomeRomeo);
    }

    private void contrattaccoContadinoMostro(String nomeContadinoMostro, String[][] giocatori, String nomeVittima)
    {
        incrementaVoti(nomeContadinoMostro, 2);
        terminaVotazioni();
        for(int i = 1; i < giocatori.length; i++) partita.incrementaVotiContadinoMostro(giocatori[i][0]);
        terminaBallottaggio();
        String[] votantiContadinoMostro = partita.getVotatiContadinoMostro();
        for(int i = 1; i < giocatori.length; i++) assertThat(votantiContadinoMostro).contains(giocatori[i][0]);
        partita.contrattaccoContadinoMostro(nomeVittima);
        assertThat(partita.getVotatiContadinoMostro()).isEmpty();
    }

    @Test public void testNumeroNotte()
    {
        inizializzaPartita(new String[][]{ });
        verificaNumeroNotte(1);
        terminaNotte();
        verificaNumeroNotte(2);
    }

    @Test public void testAssassinioContadinoMostroPrimaNotte()
    {
        String nomeAssassino = "Maria", nomeVittima = "Giuseppe";
        inizializzaPartita(new String[][] { { nomeAssassino, "Assassino" }, { nomeVittima, "Contadino mostro" } });
        attaccoAssassino(nomeVittima);
        terminaNotte();
        verificaEliminazione(nomeVittima);
        verificaNonEliminati(nomeAssassino);
    }

    @Test public void testControlloMagoContadinoMostroPrimaNotte()
    {
        String nomeMago = "Harry", nomeContadino = "Hagrid";
        inizializzaPartita(new String[][] { { nomeMago, "Mago" }, { nomeContadino, "Contadino mostro" } });
        verificaNonMistico(nomeContadino);
        verificaNonEliminati(nomeMago, nomeContadino);
    }

    @Test public void testControlloMagoContadinoMostro()
    {
        String nomeMago = "Harry", nomeContadino = "Hagrid";
        inizializzaPartita(new String[][] { { nomeMago, "Mago" }, { nomeContadino, "Contadino mostro" } });
        terminaNotte();
        verificaNonMistico(nomeContadino);
        terminaNotte();
        verificaEliminazione(nomeMago);
        verificaNonEliminati(nomeContadino);
    }

    @Test public void testMorteNegromante()
    {
        String[][] giocatori = new String[][] { { "Dina", "Contadino mostro" }, { "Giuseppe", "Negromante" } };
        inizializzaPartita(giocatori);
        int posizioneVittima = 0;
        attaccoNegromante(giocatori[posizioneVittima][0]);
        terminaNotte();
        verificaNonEliminati(giocatori[posizioneVittima][0]);
        verificaEliminazione(giocatori[1][0]);
    }

    @Test public void testNegromanteContadinoMostroRomeizzato()
    {
        String[][] giocatori = new String[][] { { "Lino", "Contadino mostro" }, { "Dino", "Negromante" }, { "Pino", "Giulietta" } };
        inizializzaPartita(giocatori);
        int posizioneVittima = 0;
        romeizzazione(giocatori[posizioneVittima][0]);
        String messaggio = "Lino non può essere maledetto perché Romeo.\nDì al Negromante di cambiare persona.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoNegromante(giocatori[posizioneVittima][0])).withMessage(messaggio);
        terminaNotte();
        verificaNonEliminati(estraiNomiGiocatori(giocatori));
    }

    @Test public void testControlloSensitivaContadinoMostroPrimaNotte()
    {
        String nomeContadino = "Elettra", nomeSensitiva = "Gianluca";
        inizializzaPartita(new String[][] { { nomeContadino, "Contadino mostro" }, { "Gianluca", "Sensitiva" } });
        verificaVillaggio(nomeContadino);
        verificaNonEliminati(nomeContadino, nomeSensitiva);
    }

    @Test public void testControlloSensitivaContadinoMostro()
    {
        String nomeContadinoMostro = "Antonio", nomeSensitiva = "Carlo";
        String[][] giocatori = new String[][] { { nomeContadinoMostro, "Contadino mostro" }, { "Carlo", "Sensitiva" } };
        inizializzaPartita(giocatori);
        terminaNotte();
        verificaVillaggio(nomeContadinoMostro);
        terminaNotte();
        verificaEliminazione(nomeSensitiva);
        verificaNonEliminati(nomeContadinoMostro);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Capo branco, 'Avvisa il Capo branco (Tony) che non può attaccare Margherita (Eremita).'",
            "Lupo del branco, 'Avvisa il Lupo del branco (Tony) che non può attaccare Margherita (Eremita).'",
            "Lupo reietto, 'Avvisa il Lupo reietto (Tony) che non può attaccare Margherita (Eremita).'",
            "Lupo solitario, 'Avvisa il Lupo solitario (Tony) che non può attaccare Margherita (Eremita).'"
        }
    )
    public void testAttaccoLupiEremita(String tipoLupo, String messaggio)
    {
        String nomeEremita = "Margherita";
        inizializzaPartita(new String[][] { { nomeEremita, "Eremita" }, { "Tony", tipoLupo } });
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeEremita)).withMessage(messaggio);
        terminaNotte();
        verificaNonEliminati(nomeEremita);
    }

    @Test public void testGhoulVivoPresente()
    {
        String nome = "Tony";
        inizializzaPartita(new String[][] { { nome, "Ghoul" } });
        verificaVero(isGhoulVivo(nome));
    }

    @Test public void testGhoulVivoAssente()
    {
        String nome = "Margherita";
        inizializzaPartita(new String[][] { { nome, "Cacciatore" } });
        verificaGhoulNonVivo(nome);
    }

    @Test public void testGhoulMorto()
    {
        String nomeGhoul = "Massimo", tipoLupo = "Capo branco";
        inizializzaPartita(new String[][] { { nomeGhoul, "Ghoul" }, { "Tullio", tipoLupo } });
        attaccoLupi(tipoLupo, nomeGhoul);
        terminaNotte();
        verificaGhoulNonVivo(nomeGhoul);
    }

    @Test public void testNosferatuVivoPresente()
    {
        String nome = "Matilde";
        inizializzaPartita(new String[][] { { nome, "Nosferatu" } });
        verificaVero(isNosferatuVivo(nome));
    }

    @Test public void testNosferatuVivoAssente()
    {
        String nome = "Pamela";
        inizializzaPartita(new String[][] { { nome, "Cacciatore di vampiri" } });
        verificaNosferatuNonVivo(nome);
    }

    @Test public void testProgenieNosferatuViva()
    {
        String nomeVittima = "Pina", tipoLupo = "Lupo solitario";
        inizializzaPartita(new String[][] { { nomeVittima, "Bocca di rosa" }, { "Ugo", tipoLupo }, { "Mariangela", "Nosferatu" } });
        attaccoLupi(tipoLupo, nomeVittima);
        progenizzazioneNosferatu(nomeVittima);
        terminaNotte();
        verificaVero(isProgenieNosferatuViva(nomeVittima));
    }

    @Test public void testNoProgenieNosferatu()
    {
        String nome = "Mark";
        inizializzaPartita(new String[][] { { nome, "Azzeccagarbugli" } });
        verificaProgenieNosferatuNonViva(nome);
    }

    @Test public void testProgenieNosferatuMorta()
    {
        String nomeVittima = "Clark", tipoLupo = "Lupo reietto";
        inizializzaPartita(new String[][] { { nomeVittima, "Prete" }, { "Lois", tipoLupo }, { "Luthor", "Nosferatu" } });
        attaccoLupi(tipoLupo, nomeVittima);
        progenizzazioneNosferatu(nomeVittima);
        terminaNotte();
        attaccoLupi(tipoLupo, nomeVittima);
        terminaNotte();
        verificaProgenieNosferatuNonViva(nomeVittima);
    }

    @Test public void testNessunGiocatoreVivo()
    {
        inizializzaPartita(new String[][] { });
        verificaVero(isNoGiocatoriVivi());
    }

    @Test public void testGiocatoriViviPresenti()
    {
        inizializzaPartita(new String[][] { { "Clark", "Guaritore" } });
        verificaFalso(isNoGiocatoriVivi());
    }

    @Test public void testLupoReiettoNonVivo()
    {
        inizializzaPartita(new String[][]{ });
        verificaFalso(isLupoReiettoVivo());
    }

    @Test public void testLupoReiettoVivo()
    {
        inizializzaPartita(new String[][]{ { "Camilla", "Lupo reietto" } });
        verificaVero(isLupoReiettoVivo());
    }

    @Test public void testLupoAttaccanteNonVivo()
    {
        inizializzaPartita(new String[][] { });
        verificaFalso(isLupoAttaccanteVivo());
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco" }) public void testLupoAttaccanteVivo(String tipoLupo)
    {
        inizializzaPartita(new String[][] { { "Adriana", tipoLupo } });
        verificaVero(isLupoAttaccanteVivo());
    }

    @Test public void testCriminaliAssenti()
    {
        inizializzaPartita(new String[][] { });
        verificaFalso(isCriminaliPresenti());
    }

    @ParameterizedTest @CsvSource({ "Assassino", "Capo gilda", "Guardia corrotta", "Ladra", "Spia" })
    public void testCriminaliPresenti(String tipoLupo)
    {
        inizializzaPartita(new String[][] { { "Herbert", tipoLupo } });
        verificaVero(isCriminaliPresenti());
    }

    @Test public void testAmatoNonPresente()
    {
        inizializzaPartita(new String[][] { });
        verificaAmatoNonVivo();
    }

    @Test public void testAmatoMorto()
    {
        String nome = "Maria", tipoLupo = "Capo branco";
        inizializzaPartita(new String[][] { { "Carlo", "Angelo custode" }, { nome, "Prete" }, { "Virginio", tipoLupo } });
        segnalazioneAngeloCustode(nome);
        String messaggio =
            "Il Capo branco (Virginio) non può attaccare il Prete amato (Maria).\nAvvisa l'Angelo custode (Carlo) della sua morte.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nome)).withMessage(messaggio);
        terminaNotte();
        attaccoLupi(tipoLupo, nome);
        terminaNotte();
        verificaAmatoNonVivo();
    }

    @ParameterizedTest @CsvSource({ "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Prete" })
    public void testGuarigioneAmatoMorto(String nomeRuolo)
    {
        String nome = "Maria", tipoLupo = "Capo branco";
        inizializzaPartita(new String[][] { { "Carlo", "Angelo custode" }, { nome, nomeRuolo }, { "Virginio", tipoLupo } });
        segnalazioneAngeloCustode(nome);
        String messaggio =
            "Il Capo branco (Virginio) non può attaccare il " + nomeRuolo + " amato (Maria).\nAvvisa l'Angelo custode (Carlo) della sua morte.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nome)).withMessage(messaggio);
        terminaNotte();
        attaccoLupi(tipoLupo, nome);
        guarisci(nome);
        terminaNotte();
        verificaNonEliminati(nome);
    }

    @ParameterizedTest @CsvSource({ "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Peccatore" })
    public void testAmatoPresente(String nomeRuolo)
    {
        String nome = "Pina";
        inizializzaPartita(new String[][] { { "Francesco", "Angelo custode" }, { nome, nomeRuolo } });
        segnalazioneAngeloCustode(nome);
        verificaVero(isAmatoVivo());
    }

    @ParameterizedTest @CsvSource
    (
        {
            "'Cacciatore di vampiri', 'Il tentativo di progenizzazione del Cacciatore di vampiri (Terzo) causa la morte del Ghoul (Quarto)." +
            "\nAvvisa Quarto della sua morte.'",
            "'Capo branco', 'Il tentativo di progenizzazione del Capo branco (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto della " +
            "sua morte.'",
            "'Lupo del branco', 'Il tentativo di progenizzazione del Lupo del branco (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa " +
            "Quarto della sua morte.'",
            "'Giovane lupo', 'Il tentativo di progenizzazione del Giovane lupo (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto della " +
            "sua morte.'",
            "'Lupo reietto', 'Il tentativo di progenizzazione del Lupo reietto (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto " +
            "della sua morte.'",
            "'Lupo solitario', 'Il tentativo di progenizzazione del Lupo solitario (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto " +
            "della sua morte.'"
        }
    )
    public void testMorteGhoulDopoAttaccoNosferatu(String nomeRuolo, String messaggioErrore)
    {
        String nomeVittima = "Terzo", nomeGhoul = "Quarto";
        String[][] giocatori =
            new String[][] { { "Primo", "Assassino" }, { "Secondo", "Nosferatu" }, { nomeVittima, nomeRuolo }, { nomeGhoul, "Ghoul" } };
        inizializzaPartita(giocatori);
        attaccoAssassino(nomeVittima);
        assertThatIllegalArgumentException().isThrownBy(() -> progenizzazioneNosferatu(nomeVittima)).withMessage(messaggioErrore);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Giovane lupo", "Lupo reietto", "Lupo solitario" })
    public void testMorteGhoulCacciatoreNosferatuConAngeloCustode(String tipoLupo)
    {
        String nomeVittima = "Terzo", nomeGhoul = "Quarto";
        String[][] giocatori = new String[][]
        {
            { "Primo", tipoLupo }, { "Secondo", "Nosferatu" }, { nomeVittima, "Cacciatore di vampiri" }, { nomeGhoul, "Ghoul" },
            { "Salvatore", "Angelo custode" }
        };
        inizializzaPartita(giocatori);
        String messaggio =
            "Il tentativo di progenizzazione del Cacciatore di vampiri (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto della sua " +
            "morte.";
        verificaMorteGhoul(tipoLupo, nomeVittima, messaggio, nomeGhoul);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testMorteGhoulAmatoCacciatoreNosferatu(String tipoLupo)
    {
        String nomeVittima = "Terzo", nomeGhoul = "Quarto";
        String[][] giocatori = new String[][]
        {
            { "Primo", tipoLupo }, { "Secondo", "Nosferatu" }, { nomeVittima, "Cacciatore di vampiri" }, { nomeGhoul, "Ghoul" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeGhoul);
        String messaggio =
            "Il tentativo di progenizzazione del Cacciatore di vampiri (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto della sua " +
            "morte.";
        verificaMorteGhoul(tipoLupo, nomeVittima, messaggio, nomeGhoul);
    }

    /*@ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testMorteGhoulContadinoMostroNosferatu(String tipoLupo)
    {
        String[][] giocatori = new String[][]
        {
            { "Primo", tipoLupo }, { "Secondo", "Nosferatu" }, { "Terzo", "Contadino mostro" }, { "Quarto", "Ghoul" }
        };
        inizializzaPartita(giocatori);
        String nomeVittima = giocatori[2][0];
        String messaggioLupi =
            "L'attacco al Contadino mostro (Terzo) causa la morte anche del lupo attaccante (Primo).\nAvvisa entrambi i giocatori della loro " +
            "morte.";
        String messaggioNosferatu =
            "Il tentativo di progenizzazione del Contadino mostro (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto della sua morte.";
        verificaVittimaSbagliata(tipoLupo, nomeVittima, messaggioLupi);
        verificaFallimentoProgenizzazione(nomeVittima, messaggioNosferatu);
        terminaNotte();
        verificaEliminati(giocatori[0][0], giocatori[3][0]);
    }*/

    @Test public void testFazioneNosferatu()
    {
        String nome = "Gigio";
        inizializzaPartita(new String[][] { { nome, "Nosferatu" } });
        verificaFazioneNosferatu(nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta,", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste",
            "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva", "Templare"
        }
    )
    public void testNonFazioneNosferatu(String nomeRuolo)
    {
        String nome = "Gioele";
        inizializzaPartita(new String[][] { { nome, nomeRuolo } });
        verificaFalso(isFazioneNosferatu(nome));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, BIANCA", "Angelo custode, BIANCA", "Assassino, NERA", "Azzeccagarbugli, BIANCA", "Bardo, BIANCA", "Becchino, BIANCA",
            "Bocca di rosa, NERA", "Boia, NERA", "Borgomastro, BIANCA", "Bracconiere, BIANCA", "Cacciatore, BIANCA", "Cacciatore di vampiri, BIANCA",
            "Capo branco, NERA", "Capo gilda, BIANCA", "Cappuccetto rosso, BIANCA", "Contadino eroe, BIANCA",
            "Contadino discendente dei lupi, BIANCA", "Contadino mostro, BIANCA", "Contadino normale, BIANCA", "Eremita, BIANCA", "Ghoul, BIANCA",
            "Giovane lupo, NERA", "Giulietta, BIANCA", "Giullare, BIANCA", "Goblin, NERA", "Guardia, BIANCA", "Guardia corrotta, NERA",
            "Guaritore, BIANCA", "Inquisitore, BIANCA", "Ladra, BIANCA", "Leprecauno, BIANCA", "Lupo del branco, NERA", "Lupo reietto, NERA",
            "Lupo solitario, NERA", "Mago, BIANCA", "Megera, NERA", "Mercante, BIANCA", "Monaco, BIANCA", "Negromante, NERA", "Nonna, BIANCA",
            "Nosferatu, NERA", "Oste, BIANCA", "Pazzo, BIANCA", "Peccatore, NERA", "Posseduto, NERA", "Prete, BIANCA", "Sidhe, BIANCA",
            "Spia, BIANCA", "Sensitiva, BIANCA", "Strega, BIANCA", "Templare, BIANCA", "Traditore, BIANCA", "Vampiro, NERA", "Veggente, BIANCA"
        }
    )
    public void testControlloMedium(String nomeRuolo, Aura aura)
    {
        String nome = "Marco";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Michele", "Medium" } });
        incrementaVoti(nome, 1);
        terminaVotazioni();
        incrementaVoti(nome, 1);
        terminaBallottaggio();
        terminaNotte();
        verificaControlloMedium(nome, aura);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, BIANCA", "Assassino, NERA", "Azzeccagarbugli, BIANCA", "Bardo, BIANCA", "Becchino, BIANCA", "Bocca di rosa, NERA",
            "Boia, NERA", "Borgomastro, BIANCA", "Bracconiere, BIANCA", "Cacciatore, BIANCA", "Cacciatore di vampiri, BIANCA",
            "Capo branco, NERA", "Capo gilda, BIANCA", "Cappuccetto rosso, BIANCA", "Contadino eroe, BIANCA",
            "Contadino discendente dei lupi, BIANCA", "Contadino mostro, BIANCA", "Contadino normale, BIANCA", "Eremita, BIANCA", "Ghoul, BIANCA",
            "Giovane lupo, NERA", "Giulietta, BIANCA", "Giullare, BIANCA", "Goblin, NERA", "Guardia, BIANCA", "Guardia corrotta, NERA",
            "Guaritore, BIANCA", "Inquisitore, BIANCA", "Ladra, BIANCA", "Leprecauno, BIANCA", "Lupo del branco, NERA", "Lupo reietto, NERA",
            "Lupo solitario, NERA", "Mago, BIANCA", "Megera, NERA", "Mercante, BIANCA", "Monaco, BIANCA", "Negromante, NERA", "Nonna, BIANCA",
            "Nosferatu, NERA", "Oste, BIANCA", "Pazzo, BIANCA", "Peccatore, NERA", "Posseduto, NERA", "Prete, BIANCA", "Sidhe, BIANCA",
            "Spia, BIANCA", "Sensitiva, BIANCA", "Strega, BIANCA", "Templare, BIANCA", "Traditore, BIANCA", "Vampiro, NERA", "Veggente, BIANCA"
        }
    )
    public void testControlloAmatoMedium(String nomeRuolo, Aura aura)
    {
        String nome = "Marco", nomeAngeloCustode = "Sara";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Michele", "Medium" }, { nomeAngeloCustode, "Angelo custode" } });
        incrementaVoti(nomeAngeloCustode, 1);
        terminaVotazioni();
        incrementaVoti(nomeAngeloCustode, 1);
        terminaBallottaggio();
        terminaNotte();
        incrementaVoti(nome, 1);
        terminaVotazioni();
        incrementaVoti(nome, 1);
        terminaBallottaggio();
        terminaNotte();
        verificaControlloMedium(nome, aura);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, BIANCA", "Angelo custode, BIANCA", "Assassino, NERA", "Azzeccagarbugli, BIANCA", "Bardo, BIANCA", "Becchino, BIANCA",
            "Bocca di rosa, NERA", "Boia, NERA", "Borgomastro, BIANCA", "Bracconiere, BIANCA", "Cacciatore, BIANCA",
            "Cacciatore di vampiri, BIANCA", "Capo branco, NERA", "Capo gilda, BIANCA", "Cappuccetto rosso, BIANCA", "Contadino eroe, BIANCA",
            "Contadino discendente dei lupi, BIANCA", "Contadino mostro, BIANCA", "Contadino normale, BIANCA", "Ghoul, BIANCA",
            "Giovane lupo, NERA", "Giulietta, BIANCA", "Giullare, BIANCA", "Goblin, NERA", "Guardia, BIANCA", "Guardia corrotta, NERA",
            "Guaritore, BIANCA", "Inquisitore, BIANCA", "Leprecauno, BIANCA", "Lupo del branco, NERA", "Lupo reietto, NERA",
            "Lupo solitario, NERA", "Mago, BIANCA", "Megera, NERA", "Mercante, BIANCA", "Monaco, BIANCA", "Nonna, BIANCA", "Nosferatu, NERA",
            "Oste, BIANCA", "Pazzo, BIANCA", "Peccatore, NERA", "Posseduto, NERA", "Prete, BIANCA", "Sidhe, BIANCA", "Spia, BIANCA",
            "Sensitiva, BIANCA", "Strega, BIANCA", "Templare, BIANCA", "Traditore, BIANCA", "Vampiro, NERA", "Veggente, BIANCA"
        }
    )
    public void testControlloMediumMaledetto(String nomeRuolo, Aura aura)
    {
        String nome = "Marco";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Giorgia", "Negromante" }, { "Amleto", "Medium" } });
        attaccoNegromante(nome);
        terminaNotte();
        incrementaVoti(nome, 2);
        terminaVotazioni();
        incrementaVoti(nome, 2);
        terminaBallottaggio();
        verificaControlloMedium(nome, aura);
    }

    @Test public void testControlloMediumOratore()
    {
        String nomeVittima = "Chiara";
        inizializzaPartita(new String[][] { { "Gennaro", "Assassino" }, { nomeVittima, "Oratore" } });
        attaccoAssassino(nomeVittima);
        terminaNotte();
        verificaControlloMedium(nomeVittima, BIANCA);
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
            "Lupo solitario, NON_MISTICO", "Mago, MISTICO", "Medium, MISTICO", "Megera, MISTICO", "Mercante, NON_MISTICO", "Monaco, NON_MISTICO",
            "Negromante, MISTICO", "Nonna, NON_MISTICO", "Nosferatu, NON_MISTICO", "Oratore, NON_MISTICO", "Oste, NON_MISTICO",
            "Pazzo, NON_MISTICO", "Peccatore, NON_MISTICO", "Posseduto, NON_MISTICO", "Prete, NON_MISTICO", "Sidhe, MISTICO",
            "Spia, NON_MISTICO", "Sensitiva, MISTICO", "Strega, MISTICO", "Templare, NON_MISTICO", "Traditore, NON_MISTICO",
            "Vampiro, NON_MISTICO", "Veggente, MISTICO", "Viaggiatore, NON_MISTICO"
        }
    )
    public void testMisticismo(String nomeRuolo, Misticismo misticismo)
    {
        String nome = "Mario";
        inizializzaPartita(new String[][] { { "Wario", "Mago" }, { nome, nomeRuolo } });
        verificaControlloMago(nome, misticismo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, NON_MISTICO", "Assassino, NON_MISTICO", "Azzeccagarbugli, NON_MISTICO", "Bardo, NON_MISTICO", "Becchino, NON_MISTICO",
            "Bocca di rosa, NON_MISTICO", "Boia, NON_MISTICO", "Borgomastro, NON_MISTICO", "Bracconiere, NON_MISTICO", "Cacciatore, NON_MISTICO",
            "Cacciatore di vampiri, NON_MISTICO", "Capo branco, NON_MISTICO", "Capo gilda, NON_MISTICO", "Cappuccetto rosso, NON_MISTICO",
            "Contadino eroe, NON_MISTICO", "Contadino discendente dei lupi, NON_MISTICO", "Contadino mostro, NON_MISTICO",
            "Contadino normale, NON_MISTICO", "Eremita, NON_MISTICO", "Ghoul, NON_MISTICO", "Giovane lupo, NON_MISTICO", "Giulietta, NON_MISTICO",
            "Giullare, NON_MISTICO", "Goblin, MISTICO", "Guardia, NON_MISTICO", "Guardia corrotta, NON_MISTICO", "Guaritore, MISTICO",
            "Inquisitore, NON_MISTICO", "Ladra, NON_MISTICO", "Leprecauno, MISTICO", "Lupo del branco, NON_MISTICO", "Lupo reietto, NON_MISTICO",
            "Lupo solitario, NON_MISTICO", "Mago, MISTICO", "Medium, MISTICO", "Megera, MISTICO", "Mercante, NON_MISTICO", "Monaco, NON_MISTICO",
            "Negromante, MISTICO", "Nonna, NON_MISTICO", "Nosferatu, NON_MISTICO", "Oratore, NON_MISTICO", "Oste, NON_MISTICO",
            "Pazzo, NON_MISTICO", "Peccatore, NON_MISTICO", "Posseduto, NON_MISTICO", "Prete, NON_MISTICO", "Sidhe, MISTICO",
            "Spia, NON_MISTICO", "Sensitiva, MISTICO", "Strega, MISTICO", "Templare, NON_MISTICO", "Traditore, NON_MISTICO", "Vampiro, NON_MISTICO",
            "Veggente, MISTICO", "Viaggiatore, NON_MISTICO"
        }
    )
    public void testMisticismoAmato(String nomeRuolo, Misticismo misticismo)
    {
        String nome = "Mario";
        inizializzaPartita(new String[][] { { "Wario", "Mago" }, { nome, nomeRuolo }, { "Peach", "Angelo custode" } });
        segnalazioneAngeloCustode(nome);
        verificaControlloMago(nome, misticismo);
    }

    @Test public void testMorteGhoulCacciatoreVampiro()
    {
        String nomeCacciatore = "Terzo", nomeGhoul = "Quarto";
        String[][] giocatori = new String[][]
        {
            { "Primo", "Oste" }, { "Secondo", "Vampiro" }, { nomeCacciatore, "Cacciatore di vampiri" }, { nomeGhoul, "Ghoul" }
        };
        inizializzaPartita(giocatori);
        String messaggio =
            "Il tentativo di vampirizzazione del Cacciatore di vampiri (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto della sua " +
            "morte.";
        verificaMortePostAttaccoVampiro(nomeCacciatore, messaggio, nomeGhoul);
    }

    @Test public void testMorteGhoulCacciatoreVampiroAmato()
    {
        String nomeCacciatore = "Terzo", nomeGhoul = "Quarto", nomeVampiro = "Secondo";
        String[][] giocatori = new String[][]
        {
            { "Primo", "Oste" }, { nomeVampiro, "Vampiro" }, { nomeCacciatore, "Cacciatore di vampiri" }, { nomeGhoul, "Ghoul" },
            { "Mario", "Angelo custode" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeVampiro);
        String messaggio =
            "Il tentativo di vampirizzazione del Cacciatore di vampiri (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto della sua " +
            "morte.";
        verificaMortePostAttaccoVampiro(nomeCacciatore, messaggio, nomeGhoul);
    }

    @Test public void testMorteGhoulAmatoCacciatoreVampiro()
    {
        String nomeCacciatore = "Terzo", nomeGhoul = "Quarto";
        String[][] giocatori = new String[][]
        {
            { "Primo", "Oste" }, { "Secondo", "Vampiro" }, { nomeCacciatore, "Cacciatore di vampiri" }, { nomeGhoul, "Ghoul" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeGhoul);
        String messaggio =
            "Il tentativo di vampirizzazione del Cacciatore di vampiri (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto della sua " +
            "morte.";
        verificaMortePostAttaccoVampiro(nomeCacciatore, messaggio, nomeGhoul);
    }

    /*@Test public void testMorteGhoulContadinoMostroVampiro()
    {
        String nomeContadinoMostro = "Edd", nomeGhoul = "Eddy";
        String[][] giocatori = new String[][] { { "Ed", "Vampiro" }, { nomeContadinoMostro, "Contadino mostro" }, { nomeGhoul, "Ghoul" } };
        inizializzaPartita(giocatori);
        String messaggio =
            "Il tentativo di vampirizzazione del Contadino mostro (Edd) causa la morte del Ghoul (Eddy).\nAvvisa Eddy della sua morte.";
        verificaMortePostAttaccoVampiro(nomeContadinoMostro, messaggio, nomeGhoul);
    }*/

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi", "Contadino normale", "Ghoul",
            "Giullare", "Guardia", "Guardia corrotta", "Inquisitore", "Mercante", "Monaco", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore",
            "Prete", "Spia", "Templare", "Vampiro"
        }
    )
    public void testCriminalizzazioneProgenieVampiro(String nomeRuolo)
    {
        String nomeVittima = "Antonio";
        String[][] giocatori = new String[][] { { nomeVittima, nomeRuolo }, { "Davide", "Capo gilda" }, { "Gioele", "Vampiro" } };
        inizializzaPartita(giocatori);
        verificaAttaccoVampiroRiuscito(nomeVittima);
        verificaFallimentoGildata(nomeVittima, "Impossibile criminalizzare Antonio.");
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino normale", "Ghoul", "Giullare", "Guardia", "Guardia corrotta", "Inquisitore", "Mercante", "Monaco", "Nonna", "Oratore",
            "Oste", "Pazzo", "Peccatore", "Prete", "Spia", "Templare", "Viaggiatore"
        }
    )
    public void testVampirizzazioneRiuscita(String nomeRuolo)
    {
        String nomeVittima = "Rino";
        inizializzaPartita(new String[][] { { nomeVittima, nomeRuolo }, { "Pino", "Vampiro" } });
        verificaAttaccoVampiroRiuscito(nomeVittima);
        verificaVittoriaGiocatore(nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino normale", "Giullare", "Guardia", "Guardia corrotta", "Inquisitore", "Mercante", "Monaco", "Nonna", "Oratore", "Oste",
            "Pazzo", "Peccatore", "Prete", "Spia", "Templare", "Viaggiatore"
        }
    )
    public void testVampirizzazioneConGhoulRiuscita(String nomeRuolo)
    {
        String nomeVittima = "Rino";
        inizializzaPartita(new String[][] { { nomeVittima, nomeRuolo }, { "Pino", "Vampiro" }, { "Larry", "Ghoul" } });
        verificaAttaccoVampiroRiuscito(nomeVittima);
        verificaVittoriaGiocatore(nomeVittima);
    }

    @ParameterizedTest
    @CsvSource({ "Goblin", "Guaritore", "Leprecauno", "Mago", "Medium", "Megera", "Negromante", "Nosferatu", "Sidhe", "Strega", "Sensitiva" })
    public void testVampirizzazioneFallita(String nomeRuolo)
    {
        String nomeVittima = "Lino";
        inizializzaPartita(new String[][] { { nomeVittima, nomeRuolo }, { "Gino", "Vampiro" } });
        String messaggio =
            "Impossibile vampirizzare Lino perché protetto dall'attacco del Vampiro.\nAvvisa il Vampiro (Gino) della mancata vampirizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoVampiro(nomeVittima)).withMessage(messaggio);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "'Capo branco', 'Impossibile vampirizzare il Capo branco (Giuliano).\nAvvisa il Vampiro (Michele) della sua morte.'",
            "'Lupo del branco', 'Impossibile vampirizzare il Lupo del branco (Giuliano).\nAvvisa il Vampiro (Michele) della sua morte.'",
            "'Lupo reietto', 'Impossibile vampirizzare il Lupo reietto (Giuliano).\nAvvisa il Vampiro (Michele) della sua morte.'",
            "'Lupo solitario', 'Impossibile vampirizzare il Lupo solitario (Giuliano).\nAvvisa il Vampiro (Michele) della sua morte.'",
            "'Cacciatore di vampiri', 'Impossibile vampirizzare il Cacciatore di vampiri (Giuliano).\nAvvisa il Vampiro (Michele) della sua " +
            "morte.'"
        }
    )
    public void testMorteVampiro(String nomeRuolo, String messaggio)
    {
        String nomeVittima = "Giuliano", nomeVampiro = "Michele";
        inizializzaPartita(new String[][] { { nomeVittima, nomeRuolo }, { nomeVampiro, "Vampiro" } });
        verificaMortePostAttaccoVampiro(nomeVittima, messaggio, nomeVampiro);
    }

    @Test public void testMorteAngeloCustodeVampiroAmatoControCacciatore()
    {
        String nomeVittima = "Giuliano", nomeVampiro = "Michele", nomeAngeloCustode = "Gabriele";
        String[][] giocatori =
            new String[][] { { nomeVittima, "Cacciatore di vampiri" }, { nomeVampiro, "Vampiro" }, { nomeAngeloCustode, "Angelo custode" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeVampiro);
        String messaggio =
            "Impossibile vampirizzare il Cacciatore di vampiri (Giuliano).\nAvvisa l'Angelo custode (Gabriele) del Vampiro Amato (Michele) " +
            "della sua morte.";
        verificaMortePostAttaccoVampiro(nomeVittima, messaggio, nomeAngeloCustode);
        terminaNotte();
        verificaEliminati(nomeAngeloCustode);
    }

    @ParameterizedTest @MethodSource("getMessaggiErroreVampirizzazione")
    public void testMorteVampiroAmato(String nomeRuolo, String messaggioErrore)
    {
        String nomeVittima = "Giuliano", nomeVampiro = "Michele", nomeAngeloCustode = "Gabriele";
        String[][] giocatori = new String[][] { { nomeVittima, nomeRuolo }, { nomeVampiro, "Vampiro" }, { nomeAngeloCustode, "Angelo custode" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeVampiro);
        verificaMortePostAttaccoVampiro(nomeVittima, messaggioErrore, nomeVampiro);
        terminaNotte();
        verificaEliminati(nomeVampiro);
    }

    @Test public void testMorteAngeloCustodeConNosferatuAmato()
    {
        String nomeVittima = "Giuliano", nomeNosferatu = "Michele", nomeAngeloCustode = "Luca";
        String[][] giocatori = new String[][]
        {
            { nomeVittima, "Cacciatore di vampiri" }, { nomeNosferatu, "Nosferatu" }, { "Giampiero", "Assassino" },
            { nomeAngeloCustode, "Angelo custode" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeNosferatu);
        attaccoAssassino(nomeVittima);
        String messaggioErrore =
            "Impossibile progenizzare il Cacciatore di vampiri (Giuliano).\nAvvisa l'Angelo custode (Luca) del Nosferatu Amato (Michele) " +
            "della sua morte.";
        verificaMortePostAttaccoNosferatu(nomeVittima, messaggioErrore, nomeAngeloCustode);
        verificaNonEliminati(nomeNosferatu);
        verificaEliminati(nomeVittima);
    }

    @ParameterizedTest @MethodSource("getEsempioMessaggiErroreNosferatuAmato")
    public void testMorteNosferatuAmato(String nomeRuolo, String messaggioErrore)
    {
        String nomeVittima = "Giuliano", nomeNosferatu = "Michele", nomeAngeloCustode = "Luca";
        String[][] giocatori = new String[][]
        {
            { nomeVittima, nomeRuolo }, { nomeNosferatu, "Nosferatu" }, { "Giampiero", "Assassino" }, { nomeAngeloCustode, "Angelo custode" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeNosferatu);
        attaccoAssassino(nomeVittima);
        verificaMortePostAttaccoNosferatu(nomeVittima, messaggioErrore, nomeNosferatu);
        terminaNotte();
        verificaEliminati(nomeNosferatu);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Capo branco, 'Il Contadino discendente dei lupi (Luca) è stato attaccato dai Lupi del branco, pertanto adesso fa parte della " +
            "loro fazione.\nSveglia Luca e fagli riconoscere gli altri lupi.'",
            "Lupo del branco, 'Il Contadino discendente dei lupi (Luca) è stato attaccato dai Lupi del branco, pertanto adesso fa parte della " +
            "loro fazione.\nSveglia Luca e fagli riconoscere gli altri lupi.'",
            "Lupo reietto, 'Il Contadino discendente dei lupi (Luca) è stato attaccato dai Lupi del branco, pertanto adesso fa parte della " +
            "loro fazione.\nSveglia Luca e fagli riconoscere gli altri lupi.'",
            "Lupo solitario, 'Il Contadino discendente dei lupi (Luca) è stato attaccato dal Lupo solitario, pertanto anche lui diventa tale" +
            ".\nSveglia Luca e fagli riconoscere il Lupo solitario che lo ha attaccato.'"
        }
    )
    public void testMorteVampiroContadinoLupizzato(String tipoLupo, String messaggioErrore)
    {
        String nomeVittima = "Luca", nomeVampiro = "Paolo", nomeLupo = "Lino";
        String[][] giocatori =
            new String[][] { { nomeVittima, "Contadino discendente dei lupi" }, { nomeVampiro, "Vampiro" }, { nomeLupo, tipoLupo } };
        inizializzaPartita(giocatori);
        verificaVittimaSbagliata(tipoLupo, nomeVittima, messaggioErrore);
        String messaggio = "Impossibile vampirizzare il Contadino discendente dei lupi (Luca).\nAvvisa il Vampiro (Paolo) della sua morte.";
        verificaMortePostAttaccoVampiro(nomeVittima, messaggio, nomeVampiro);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guaritore",
            "Inquisitore", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco",
            "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Sensitiva", "Templare",
            "Vampiro"
        }
    )
    public void testVampirizzazioneGiulietta(String nomeRuolo)
    {
        String nomeRomeo = "Brian", nomeGiulietta = "Elliott", nomeVampiro = "John";
        String[][] giocatori =
            new String[][] { { nomeVampiro, "Vampiro" }, { nomeGiulietta, "Giulietta" }, { "Carla", "Assassino" }, { nomeRomeo, nomeRuolo } };
        inizializzaPartita(giocatori);
        romeizzazione(nomeRomeo);
        String message = "A seguito della vampirizzazione di Giulietta (Elliott), Brian non è più Romeo.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoVampiro(nomeGiulietta)).withMessage(message);
        verificaAttaccoAssassino(nomeGiulietta);
        verificaNonEliminati(nomeRomeo);
    }

    @Test public void testMaledizioneGuaritore()
    {
        String nomeGuaritore = "Jack", nomeMegera = "Megera";
        inizializzaPartita(new String[][] { { nomeGuaritore, "Guaritore" }, { nomeMegera, "Megera" }, { "Hal", "Assassino" } });
        attaccoAssassino(nomeMegera);
        guarisci(nomeMegera);
        terminaNotte();
        verificaNonEliminati(nomeGuaritore, nomeMegera);
        verificaMaledetto(nomeGuaritore);
        attaccoAssassino(nomeMegera);
        terminaNotte();
        verificaNonMaledetto(nomeGuaritore);
    }

    @ParameterizedTest @CsvSource({ "Goblin", "Guaritore", "Leprecauno", "Medium", "Negromante", "Sensitiva", "Sidhe" })
    public void testMaledizioneMago(String nomeRuolo)
    {
        String nomeMegera = "Marco", nomeMistico = "Emma", nomeMago = "Annalisa";
        String[][] soluzioni =
            new String[][] { { nomeMegera, "Megera" }, { nomeMistico, nomeRuolo }, { nomeMago, "Mago" }, { "Ivan", "Assassino" } };
        inizializzaPartita(soluzioni);
        verificaMistico(nomeMegera);
        verificaMaledetto(nomeMago);
        verificaControlloMago(nomeMegera, NON_MISTICO);
        attaccoAssassino(nomeMegera);
        terminaNotte();
        verificaNonMaledetto(nomeMago);
        verificaMistico(nomeMistico);
    }

    @Test public void testMaledizioneMegeraNonRomeizzata()
    {
        String nome = "Elisa";
        String[][] giocatori = new String[][] { { nome, "Megera" }, { "Alemanno", "Negromante" } };
        inizializzaPartita(giocatori);
        partita.attaccoNegromante(nome);
        for(String[] giocatore : giocatori) verificaMaledetto(giocatore[0]);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo reietto", "Lupo solitario", "Mago", "Medium",
            "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Sidhe", "Spia", "Sensitiva",
            "Templare", "Vampiro"
        }
    )
    public void testPoterePosseduto(String nomeRuolo)
    {
        String nomePosseduto = "Tommaso", nomeNuovoPosseduto = "Tania";
        inizializzaPartita(new String[][] { { "Elena", "Assassino" }, { nomePosseduto, "Posseduto" }, { nomeNuovoPosseduto, nomeRuolo } });
        attaccoAssassino(nomePosseduto);
        verificaCorrettezzaPossessione(nomeNuovoPosseduto);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo reietto", "Lupo solitario", "Mago", "Medium",
            "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Sidhe", "Spia", "Sensitiva",
            "Templare", "Vampiro"
        }
    )
    public void testPoterePossedutoAmato(String nomeRuolo)
    {
        String nomePosseduto = "Tommaso", nomeNuovoPosseduto = "Tania";
        String[][] giocatori = new String[][]
        {
            { "Elena", "Assassino" }, { nomePosseduto, "Posseduto" }, { nomeNuovoPosseduto, nomeRuolo }, { "Marina", "Angelo custode" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeNuovoPosseduto);
        attaccoAssassino(nomePosseduto);
        verificaCorrettezzaPossessione(nomeNuovoPosseduto);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino normale", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore",
            "Inquisitore", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Sidhe", "Spia", "Sensitiva", "Templare",
            "Vampiro"
        }
    )
    public void testPoterePossedutoAmatoStregato(String nomeRuolo)
    {
        String nomePosseduto = "Tommaso", nomeNuovoPosseduto = "Tania";
        String[][] giocatori = new String[][]
        {
            { "Elena", "Assassino" }, { nomePosseduto, "Posseduto" }, { nomeNuovoPosseduto, nomeRuolo }, { "Marina", "Angelo custode" },
            { "Mariella", "Strega" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeNuovoPosseduto);
        protezioneStrega(nomeNuovoPosseduto);
        verificaFallimentoPassaggioPosseduto(nomePosseduto, nomeNuovoPosseduto);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo reietto", "Lupo solitario",
            "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Sidhe", "Spia",
            "Sensitiva", "Strega", "Templare", "Vampiro"
        }
    )
    public void testPoterePossedutoRomeoFallito(String nomeRuolo)
    {
        String nomePosseduto = "Tommaso", nomeNuovoPosseduto = "Tania";
        String[][] giocatori = new String[][]
        {
            { "Elena", "Assassino" }, { nomePosseduto, "Posseduto" }, { nomeNuovoPosseduto, nomeRuolo }, { "Giulia", "Giulietta" }
        };
        inizializzaPartita(giocatori);
        romeizzazione(nomeNuovoPosseduto);
        verificaFallimentoPassaggioPosseduto(nomePosseduto, nomeNuovoPosseduto);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore",
            "Sidhe", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testPoterePossedutoStregatoFallito(String nomeRuolo)
    {
        String nomePosseduto = "Tommaso", nomeNuovoPosseduto = "Tania";
        String[][] giocatori = new String[][]
        {
            { "Elena", "Assassino" }, { nomePosseduto, "Posseduto" }, { nomeNuovoPosseduto, nomeRuolo }, { "Giulia", "Strega" }
        };
        inizializzaPartita(giocatori);
        romeizzazione(nomeNuovoPosseduto);
        verificaFallimentoPassaggioPosseduto(nomePosseduto, nomeNuovoPosseduto);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore",
            "Inquisitore", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Sidhe", "Spia", "Sensitiva", "Templare",
            "Vampiro"
        }
    )
    public void testPoterePossedutoRomeoAmatoFallito(String nomeRuolo)
    {
        String nomePosseduto = "Tommaso", nomeNuovoPosseduto = "Tania";
        String[][] giocatori = new String[][]
        {
            { "Elena", "Assassino" }, { nomePosseduto, "Posseduto" }, { nomeNuovoPosseduto, nomeRuolo }, { "Giulia", "Giulietta" },
            { "Rachele", "Angelo custode" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeNuovoPosseduto);
        romeizzazione(nomeNuovoPosseduto);
        verificaFallimentoPassaggioPosseduto(nomePosseduto, nomeNuovoPosseduto);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore",
            "Oste", "Pazzo", "Peccatore", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testPoterePossedutoAngeloCustode(String nomeRuolo)
    {
        String nomeAngelo = "Noe", nome = "Banner", nomePosseduto = "Damiano";
        String[][] giocatori =
            new String[][] { { nomeAngelo, "Angelo custode" }, { "Ely", "Assassino" }, { nome, nomeRuolo }, { nomePosseduto, "Posseduto" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nome);
        attaccoAssassino(nomePosseduto);
        verificaPassaggioPossedutoCorretto(nome);
        verificaVero(isAmato(nome));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Prete", "Sidhe", "Spia",
            "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testPoterePossedutoAngeloCustodeStregato(String nomeRuolo)
    {
        String nomeAngelo = "Noe", nome = "Banner", nomePosseduto = "Damiano";
        String[][] giocatori = new String[][]
        {
            { nomeAngelo, "Angelo custode" }, { "Ely", "Assassino" }, { nome, nomeRuolo }, { nomePosseduto, "Posseduto" },
            { "Massimo", "Strega" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nome);
        protezioneStrega(nome);
        verificaFallimentoPassaggioPosseduto(nomePosseduto, nome);
        verificaVero(isAmato(nome));
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testPoterePossedutoAngeloCustodeAssassino(String tipoLupo)
    {
        String nomeAngelo = "Noe", nomeAssassino = "Ely", nomePosseduto = "Damiano";
        String[][] giocatori = new String[][]
        {
            { nomeAngelo, "Angelo custode" }, { nomeAssassino, "Assassino" }, { "Banner", tipoLupo }, { nomePosseduto, "Posseduto" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeAssassino);
        attaccoLupi(tipoLupo, nomePosseduto);
        passaPosseduto(nomeAngelo);
        verificaFalso(isAmato(nomeAssassino));
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testPoterePossedutoPrete(String tipoLupo)
    {
        String nomePosseduto = "Alessandro", nomePrete = "Michelangelo";
        inizializzaPartita(new String[][] { { "Elena", tipoLupo }, { nomePosseduto, "Posseduto" }, { nomePrete, "Prete" } });
        attaccoPossedutoPrete(tipoLupo, nomePosseduto, nomePrete);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testPoterePossedutoAmatoPrete(String tipoLupo)
    {
        String nomeAngelo = "Sigismondo", nomePosseduto = "Alessandro", nomePrete = "Michelangelo";
        String[][] giocatori = new String[][]
        {
            { "Elena", tipoLupo }, { nomePosseduto, "Posseduto" }, { nomePrete, "Prete" }, { nomeAngelo, "Angelo custode" }
        };
        inizializzaPartita(giocatori);
        attaccoPossedutoPreteAmato(tipoLupo, nomePosseduto, nomeAngelo, nomePrete);
    }

    @Test public void testPoterePossedutoAmatoPreteStregato()
    {
        String nomeAngelo = "Sigismondo", nomePosseduto = "Alessandro", nomePrete = "Michelangelo";
        String[][] giocatori = new String[][]
        {
            { "Elena", "Assassino" }, { nomePosseduto, "Posseduto" }, { nomePrete, "Prete" }, { nomeAngelo, "Angelo custode" },
            { "Carlo", "Strega" }
        };
        inizializzaPartita(giocatori);
        protezioneStrega(nomePrete);
        attaccoAssassino(nomePosseduto);
        String messaggioErrore = "Michelangelo (Prete) è protetto dalla Strega.\nAvvisa il Posseduto (Alessandro) che non può possederlo.";
        assertThatIllegalStateException().isThrownBy(() -> passaPosseduto(nomePrete)).withMessage(messaggioErrore);
    }

    @Test public void testPoterePossedutoAmatoPreteRomeo()
    {
        String nomeAngelo = "Sigismondo", nomePosseduto = "Alessandro", nomePrete = "Michelangelo";
        String[][] giocatori = new String[][]
        {
            { "Elena", "Assassino" }, { nomePosseduto, "Posseduto" }, { nomePrete, "Prete" }, { nomeAngelo, "Giulietta" }, { "Carlo", "Strega" }
        };
        inizializzaPartita(giocatori);
        romeizzazione(nomePrete);
        attaccoAssassino(nomePosseduto);
        String messaggioErrore = "Michelangelo (Prete) è Romeo.\nAvvisa il Posseduto (Alessandro) che non può possederlo.";
        assertThatIllegalStateException().isThrownBy(() -> passaPosseduto(nomePrete)).withMessage(messaggioErrore);
    }

    private static Stream<Arguments> getMessaggiErroreVampirizzazione()
    {
        String[][] argomenti =
        {
            { "Capo branco", "Impossibile vampirizzare il Capo branco (Giuliano).\nAvvisa il Vampiro (Michele) della sua morte." },
            { "Lupo del branco", "Impossibile vampirizzare il Lupo del branco (Giuliano).\nAvvisa il Vampiro (Michele) della sua morte." },
            { "Giovane lupo", "Impossibile vampirizzare il Giovane lupo (Giuliano).\nAvvisa il Vampiro (Michele) della sua morte." },
            { "Lupo reietto", "Impossibile vampirizzare il Lupo reietto (Giuliano).\nAvvisa il Vampiro (Michele) della sua morte." },
            { "Lupo solitario", "Impossibile vampirizzare il Lupo solitario (Giuliano).\nAvvisa il Vampiro (Michele) della sua morte." },
            { "Contadino mostro", "Impossibile vampirizzare il Contadino mostro (Giuliano).\nAvvisa il Vampiro (Michele) della sua morte." }
        };
        List<Arguments> lista = new ArrayList<>();
        for(String[] coppia : argomenti) lista.add(Arguments.of(coppia[0], coppia[1]));
        return lista.stream();
    }

    @Test public void testPoterePossedutoPreteVampirizzato()
    {
        String nomePosseduto = "Ringo", nomePrete = "John";
        String[][] giocatori =
            new String[][] { { "Yoko", "Assassino" }, { nomePosseduto, "Posseduto" }, { nomePrete, "Prete" }, { "Mick", "Vampiro" } };
        inizializzaPartita(giocatori);
        attaccoAssassino(nomePosseduto);
        verificaAttaccoVampiroRiuscito(nomePrete);
        verificaCorrettezzaPossessione(nomePrete);
    }

    @Test public void testPoterePossedutoPreteNosferatizzato()
    {
        String nomePosseduto = "Ringo", nomePrete = "John", nomeLupo = "Gennaro";
        String[][] giocatori = new String[][]
        {
            { "Yoko", "Assassino" }, { nomePosseduto, "Posseduto" }, { nomePrete, "Prete" }, { "Mick", "Nosferatu" }, { nomeLupo, "Capo branco" }
        };
        inizializzaPartita(giocatori);
        attaccoAssassino(nomePosseduto);
        attaccoLupi("Capo branco", nomePrete);
        progenizzazioneNosferatu(nomePrete);
        verificaCorrettezzaPossessione(nomePrete);
    }

    @Test public void testVampirizzazionePosseduto()
    {
        String nomeVampiro = "Ale", nomePosseduto = "Franz";
        inizializzaPartita(new String[][] { { nomeVampiro, "Vampiro" }, { nomePosseduto, "Posseduto" } });
        verificaFallimentoVampirizzazionePosseduto(nomePosseduto, nomeVampiro);
    }

    @Test public void testVampirizzazionePossedutoAmato()
    {
        String nomeVampiro = "Ale", nomePosseduto = "Franz";
        inizializzaPartita(new String[][] { { nomeVampiro, "Vampiro" }, { nomePosseduto, "Posseduto" }, { "Nino", "Angelo custode" } });
        verificaFallimentoVampirizzazionePossedutoAmato(nomePosseduto, nomeVampiro);
    }

    @Test public void testVampirizzazionePossedutoAmatoVampiroRomeo()
    {
        String nomeVampiro = "Ale", nomePosseduto = "Franz";
        inizializzaPartita(new String[][] { { nomeVampiro, "Vampiro" }, { nomePosseduto, "Posseduto" }, { "Nino", "Angelo custode" } });
        romeizzazione(nomeVampiro);
        verificaFallimentoVampirizzazionePossedutoAmato(nomePosseduto, nomeVampiro);
    }

    @Test public void testVampirizzazionePossedutoAmatoVampiroStregato()
    {
        String nomeVampiro = "Ale", nomePosseduto = "Franz";
        String[][] giocatori =
            new String[][] { { nomeVampiro, "Vampiro" }, { nomePosseduto, "Posseduto" }, { "Nino", "Angelo custode" }, { "Pina", "Strega" } };
        inizializzaPartita(giocatori);
        protezioneStrega(nomeVampiro);
        verificaFallimentoVampirizzazionePossedutoAmato(nomePosseduto, nomeVampiro);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testNosferatizzazionePossedutoAmato(String tipoLupo)
    {
        String nomeNosferatu = "Ale", nomePosseduto = "Franz", nomeAngelo = "Nino";
        String[][] giocatori = new String[][]
        {
            { nomeNosferatu, "Nosferatu" }, { nomePosseduto, "Posseduto" }, { nomeAngelo, "Angelo custode" }, { "Mario", tipoLupo }
        };
        inizializzaPartita(giocatori);
        verificaFallimentoNosferatizzazionePossedutoAmato(nomeAngelo, nomePosseduto, nomeNosferatu, tipoLupo);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testNosferatizzazionePossedutoAmatoNosferatuRomeo(String tipoLupo)
    {
        String nomeNosferatu = "Ale", nomePosseduto = "Franz", nomeAngelo = "Nino";
        String[][] giocatori = new String[][]
        {
            { nomeNosferatu, "Nosferatu" }, { nomePosseduto, "Posseduto" }, { nomeAngelo, "Angelo custode" }, { "Andrea", tipoLupo },
            { "Luca", "Giulietta" }
        };
        inizializzaPartita(giocatori);
        romeizzazione(nomeNosferatu);
        verificaFallimentoNosferatizzazionePossedutoAmato(nomeAngelo, nomePosseduto, nomeNosferatu, tipoLupo);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testNosferatizzazionePossedutoAmatoNosferatuStregato(String tipoLupo)
    {
        String nomeNosferatu = "Ale", nomePosseduto = "Franz", nomeAngelo = "Nino";
        String[][] giocatori = new String[][]
        {
            { nomeNosferatu, "Nosferatu" }, { nomePosseduto, "Posseduto" }, { nomeAngelo, "Angelo custode" }, { "Bob", tipoLupo },
            { "Giulio", "Strega" }
        };
        inizializzaPartita(giocatori);
        protezioneStrega(nomeNosferatu);
        verificaFallimentoNosferatizzazionePossedutoAmato(nomeAngelo, nomePosseduto, nomeNosferatu, tipoLupo);
    }

    @Test public void testPossessioneLadraNonRiuscita()
    {
        String nomeLadra = "Piera", nomePosseduto = "Assunta";
        inizializzaPartita(new String[][] { { nomeLadra, "Ladra" }, { "Giuseppe", "Assassino" }, { nomePosseduto, "Posseduto" } });
        attaccoAssassino(nomePosseduto);
        assertThatIllegalArgumentException().isThrownBy(() -> passaPosseduto(nomeLadra)).withMessage("Impossibile possedere Piera.");
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testPossessioneLadraRiuscita(String tipoLupo)
    {
        String nomeLadra = "Piera", nomePosseduto = "Assunta";
        inizializzaPartita(new String[][] { { nomeLadra, "Ladra" }, { "Giuseppe", tipoLupo }, { nomePosseduto, "Posseduto" } });
        String messaggioErrore =
            "Impossible uccidere la Ladra (Piera) perché protetta almeno una volta dalle Creature dell'ombra.\nAvvisa i lupi dell'attacco " +
            "fallito.";
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeLadra)).withMessage(messaggioErrore);
        terminaNotte();
        attaccoLupi(tipoLupo, nomePosseduto);
        verificaPassaggioPossedutoCorretto(nomeLadra);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testPossessioneLadraAmataRiuscita(String tipoLupo)
    {
        String nomeLadra = "Piera", nomePosseduto = "Assunta";
        inizializzaPartita(new String[][] { { nomeLadra, "Ladra" }, { "Giuseppe", tipoLupo }, { nomePosseduto, "Posseduto" } });
        String messaggioErrore =
            "Impossible uccidere la Ladra (Piera) perché protetta almeno una volta dalle Creature dell'ombra.\nAvvisa i lupi dell'attacco " +
            "fallito.";
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeLadra)).withMessage(messaggioErrore);
        terminaNotte();
        attaccoLupi(tipoLupo, nomePosseduto);
        verificaPassaggioPossedutoCorretto(nomeLadra);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testGuarigioneContadinoEroe(String tipoLupo)
    {
        String nomeLupo = "Iris", nomeVittima = "Filippo", messaggio =
            "L'attacco al Contadino eroe (Filippo) causa la morte anche del lupo attaccante (Iris).\nAvvisa entrambi i giocatori della loro " +
            "morte.";
        inizializzaPartita(new String[][]{ { nomeLupo, tipoLupo }, { nomeVittima, "Contadino eroe" } });
        verificaEccezioneAttaccoContadino(messaggio, tipoLupo, nomeVittima, nomeLupo);
    }

    @ParameterizedTest @MethodSource("getEsempiAttacchiContadini")
    public void testAttaccoLupiContadino(String tipoContadino, String tipoLupo, String messaggio)
    {
        String nomeLupo = "Iris", nomeVittima = "Filippo";
        inizializzaPartita(new String[][]{ { nomeLupo, tipoLupo }, { nomeVittima, tipoContadino } });
        verificaEccezioneAttaccoContadino(messaggio, tipoLupo, nomeVittima, nomeLupo);
    }

    @ParameterizedTest @MethodSource("getEsempiAttacchiContadini")
    public void testAttaccoLupoAmatoContadino(String tipoContadino, String tipoLupo, String messaggio)
    {
        String nomeLupo = "Iris", nomeVittima = "Filippo";
        inizializzaPartita(new String[][]{ { nomeLupo, tipoLupo }, { nomeVittima, tipoContadino }, { "Asia", "Angelo custode" } });
        segnalazioneAngeloCustode(nomeLupo);
        verificaEccezioneAttaccoContadino(messaggio, tipoLupo, nomeVittima, nomeLupo);
    }

    @ParameterizedTest @MethodSource("getEsempiAttacchiContadini")
    public void testAttaccoLupoStregatoContadino(String tipoContadino, String tipoLupo, String messaggio)
    {
        String nomeLupo = "Iris", nomeVittima = "Filippo";
        inizializzaPartita(new String[][]{ { nomeLupo, tipoLupo }, { nomeVittima, tipoContadino }, { "Asia", "Strega" } });
        protezioneStrega(nomeLupo);
        verificaEccezioneAttaccoContadino(messaggio, tipoLupo, nomeVittima, nomeLupo);
    }

    @ParameterizedTest @MethodSource("getEsempiAttacchiContadini")
    public void testAttaccoLupoRomeoContadino(String tipoContadino, String tipoLupo, String messaggio)
    {
        String nomeLupo = "Iris", nomeVittima = "Filippo";
        inizializzaPartita(new String[][]{ { nomeLupo, tipoLupo }, { nomeVittima, tipoContadino }, { "Asia", "Giulietta" } });
        romeizzazione(nomeLupo);
        verificaEccezioneAttaccoContadino(messaggio, tipoLupo, nomeVittima, nomeLupo);
    }

    @Test public void testAttaccoCapoBrancoNonna()
    {
        String nomeLupo = "Ciro", tipoLupo = "Capo branco", nomeVittima = "Federica", nomeCacciatore = "Alfredo";
        inizializzaPartita(new String[][] { { nomeLupo, tipoLupo }, { nomeVittima, "Nonna" }, { nomeCacciatore, "Cacciatore" } });
        String messaggioNonna =
            "Il Capo branco (Ciro) ha beccato la Nonna (Federica).\nSveglia Federica e avvisa i due giocatori che Ciro è eliminato e che " +
            "Federica è il Capo branco.";
        verificaAttaccoNonna(tipoLupo, nomeVittima, messaggioNonna, nomeLupo);
        verificaCapoBranco(nomeVittima);
        verificaProtezioneCacciatore(tipoLupo, nomeCacciatore);
    }

    @Test public void testAttaccoCapoBrancoAmatoNonna()
    {
        String nomeLupo = "Ciro", tipoLupo = "Capo branco", nomeVittima = "Federica", nomeCacciatore = "Alfredo";
        String[][] giocatori =
            new String[][] { { nomeLupo, tipoLupo }, { nomeVittima, "Nonna" }, { nomeCacciatore, "Cacciatore" }, { "Pino", "Angelo custode" } };
        inizializzaPartita(giocatori);
        String messaggio =
            "Il Capo branco (Ciro) ha beccato la Nonna (Federica).\nSveglia Federica e avvisa i due giocatori che Ciro è eliminato e che " +
            "Federica è il Capo branco.";
        segnalazioneAngeloCustode(nomeLupo);
        verificaAttaccoNonna(tipoLupo, nomeVittima, messaggio, nomeLupo);
        verificaCapoBranco(nomeVittima);
        verificaProtezioneCacciatore(tipoLupo, nomeCacciatore);
    }

    @Test public void testAttaccoLupoBrancoNonna()
    {
        String nomeLupo = "Ciro", tipoLupo = "Lupo del branco", nomeVittima = "Federica", nomeCacciatore = "Sandra";
        inizializzaPartita(new String[][] { { nomeLupo, tipoLupo }, { nomeVittima, "Nonna" }, { nomeCacciatore, "Cacciatore" } });
        String messaggio =
            "Il Lupo del branco (Ciro) ha beccato la Nonna (Federica).\nSveglia Federica e avvisa i due giocatori che Ciro è eliminato e che " +
            "Federica è il Lupo del branco.";
        verificaAttaccoNonna(tipoLupo, nomeVittima, messaggio, nomeLupo);
        verificaLupoBranco(nomeVittima);
        verificaProtezioneCacciatore(tipoLupo, nomeCacciatore);
    }

    @Test public void testAttaccoLupoBrancoAmatoNonna()
    {
        String nomeLupo = "Ciro", tipoLupo = "Lupo del branco", nomeVittima = "Federica", nomeCacciatore = "Giorgia";
        inizializzaPartita(new String[][] { { nomeLupo, tipoLupo }, { nomeVittima, "Nonna" }, { nomeCacciatore, "Cacciatore" } });
        segnalazioneAngeloCustode(nomeLupo);
        String messaggio =
            "Il Lupo del branco (Ciro) ha beccato la Nonna (Federica).\nSveglia Federica e avvisa i due giocatori che Ciro è eliminato e che " +
            "Federica è il Lupo del branco.";
        verificaAttaccoNonna(tipoLupo, nomeVittima, messaggio, nomeLupo);
        verificaLupoBranco(nomeVittima);
        verificaProtezioneCacciatore(tipoLupo, nomeCacciatore);
    }

    @Test public void testAttaccoLupoReiettoNonna()
    {
        String nomeLupo = "Ciro", tipoLupo = "Lupo reietto", nomeVittima = "Federica", nomeCacciatore = "Lucia";
        inizializzaPartita(new String[][] { { nomeLupo, tipoLupo }, { nomeVittima, "Nonna" }, { nomeCacciatore, "Cacciatore" } });
        String messaggio =
            "Il Lupo reietto (Ciro) ha beccato la Nonna (Federica).\nSveglia Federica e avvisa i due giocatori che Ciro è eliminato e che " +
            "Federica è il Lupo reietto.";
        verificaAttaccoNonna(tipoLupo, nomeVittima, messaggio, nomeLupo);
        verificaLupoReietto(nomeVittima);
        verificaProtezioneCacciatore(tipoLupo, nomeCacciatore);
    }

    @Test public void testAttaccoLupoReiettoAmatoNonna()
    {
        String nomeLupo = "Ciro", tipoLupo = "Lupo reietto", nomeVittima = "Federica", nomeCacciatore = "Lucia";
        inizializzaPartita(new String[][] { { nomeLupo, tipoLupo }, { nomeVittima, "Nonna" }, { nomeCacciatore, "Cacciatore" } });
        segnalazioneAngeloCustode(nomeLupo);
        String messaggio =
            "Il Lupo reietto (Ciro) ha beccato la Nonna (Federica).\nSveglia Federica e avvisa i due giocatori che Ciro è eliminato e che " +
            "Federica è il Lupo reietto.";
        verificaAttaccoNonna(tipoLupo, nomeVittima, messaggio, nomeLupo);
        verificaLupoReietto(nomeVittima);
        verificaProtezioneCacciatore(tipoLupo, nomeCacciatore);
    }

    @Test public void testAttaccoLupoSolitarioNonna()
    {
        String nomeLupo = "Ciro", tipoLupo = "Lupo solitario", nomeVittima = "Federica", nomeCacciatore = "Lucia";
        inizializzaPartita(new String[][] { { nomeLupo, tipoLupo }, { nomeVittima, "Nonna" }, { nomeCacciatore, "Cacciatore" } });
        String messaggio =
            "Il Lupo solitario (Ciro) ha beccato la Nonna (Federica).\nSveglia Federica e avvisa i due giocatori che Ciro è eliminato e che " +
            "Federica è il Lupo solitario.";
        verificaAttaccoNonna(tipoLupo, nomeVittima, messaggio, nomeLupo);
        verificaLupoSolitario(nomeVittima);
        verificaProtezioneCacciatore(tipoLupo, nomeCacciatore);
    }

    @Test public void testAttaccoLupoSolitarioAmatoNonna()
    {
        String nomeLupo = "Ciro", tipoLupo = "Lupo solitario", nomeVittima = "Federica", nomeCacciatore = "Lucia";
        String[][] giocatori =
            new String[][] { { nomeLupo, tipoLupo }, { nomeVittima, "Nonna" }, { nomeCacciatore, "Cacciatore" }, { "John", "Angelo custode" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeLupo);
        String messaggio =
            "Il Lupo solitario (Ciro) ha beccato la Nonna (Federica).\nSveglia Federica e avvisa i due giocatori che Ciro è eliminato e che " +
            "Federica è il Lupo solitario.";
        verificaAttaccoNonna(tipoLupo, nomeVittima, messaggio, nomeLupo);
        verificaLupoSolitario(nomeVittima);
        verificaProtezioneCacciatore(tipoLupo, nomeCacciatore);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Capo branco, LUPO_BRANCO, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dai Lupi del branco, pertanto adesso fa " +
            "parte della loro fazione.\nSveglia Mario e fagli riconoscere gli altri lupi.'",
            "Lupo del branco, LUPO_BRANCO, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dai Lupi del branco, pertanto adesso " +
            "fa parte della loro fazione.\nSveglia Mario e fagli riconoscere gli altri lupi.'",
            "Lupo reietto, LUPO_BRANCO, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dai Lupi del branco, pertanto adesso fa " +
            "parte della loro fazione.\nSveglia Mario e fagli riconoscere gli altri lupi.'",
            "Lupo solitario, LUPO_SOLITARIO, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dal Lupo solitario, pertanto anche " +
            "lui diventa tale.\nSveglia Mario e fagli riconoscere il Lupo solitario che lo ha attaccato.'"
        }
    )
    public void testLupizzazioneContadino(String tipoLupo, Fazione fazione, String messaggio)
    {
        String nomeContadino = "Mario";
        String[][] giocatori = new String[][] { { nomeContadino, "Contadino discendente dei lupi" }, { "Piera", tipoLupo } };
        inizializzaPartita(giocatori);
        verificaLupizzazioneContadino(tipoLupo, fazione, messaggio, nomeContadino);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Capo branco, LUPO_BRANCO, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dai Lupi del branco, pertanto adesso fa " +
            "parte della loro fazione.\nSveglia Mario e fagli riconoscere gli altri lupi.'",
            "Lupo del branco, LUPO_BRANCO, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dai Lupi del branco, pertanto adesso " +
            "fa parte della loro fazione.\nSveglia Mario e fagli riconoscere gli altri lupi.'",
            "Lupo reietto, LUPO_BRANCO, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dai Lupi del branco, pertanto adesso fa " +
            "parte della loro fazione.\nSveglia Mario e fagli riconoscere gli altri lupi.'",
            "Lupo solitario, LUPO_SOLITARIO, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dal Lupo solitario, pertanto anche " +
            "lui diventa tale.\nSveglia Mario e fagli riconoscere il Lupo solitario che lo ha attaccato.'"
        }
    )
    public void testPotereBardoContadinoLupizzato(String tipoLupo, Fazione fazione, String messaggio)
    {
        String nomeContadino = "Mario";
        String[][] giocatori = new String[][]
        {
            { nomeContadino, "Contadino discendente dei lupi" }, { "Piera", tipoLupo }, { "Maso", "Veggente" }, { "Tommi", "Bardo" }
        };
        inizializzaPartita(giocatori);
        verificaLupizzazioneContadino(tipoLupo, fazione, messaggio, nomeContadino);
        verificaControlloVeggenteAuraOscura(nomeContadino);
        verificaNienteCantoBardo();
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Capo branco, LUPO_BRANCO, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dai Lupi del branco, pertanto adesso fa " +
            "parte della loro fazione.\nSveglia Mario e fagli riconoscere gli altri lupi.'",
            "Lupo del branco, LUPO_BRANCO, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dai Lupi del branco, pertanto adesso " +
            "fa parte della loro fazione.\nSveglia Mario e fagli riconoscere gli altri lupi.'",
            "Lupo reietto, LUPO_BRANCO, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dai Lupi del branco, pertanto adesso fa " +
            "parte della loro fazione.\nSveglia Mario e fagli riconoscere gli altri lupi.'",
            "Lupo solitario, LUPO_SOLITARIO, 'Il Contadino discendente dei lupi (Mario) è stato attaccato dal Lupo solitario, pertanto anche " +
            "lui diventa tale.\nSveglia Mario e fagli riconoscere il Lupo solitario che lo ha attaccato.'"
        }
    )
    public void testLupizzazioneContadinoAmato(String tipoLupo, Fazione fazione, String messaggio)
    {
        String nomeContadino = "Mario";
        String[][] giocatori =
            new String[][] { { nomeContadino, "Contadino discendente dei lupi" }, { "Piera", tipoLupo }, { "Sofia", "Angelo custode" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeContadino);
        verificaLupizzazioneContadino(tipoLupo, fazione, messaggio, nomeContadino);
    }

    @Test public void testRomeizzazioneAngeloCustode()
    {
        String nomeRomeo = "Piero";
        inizializzaPartita(new String[][] { { nomeRomeo, "Angelo custode" }, { "Alberto", "Giulietta" } });
        romeizzazione(nomeRomeo);
        verificaControlloVeggente(nomeRomeo, BIANCA);
        verificaVero(partita.isRomeo(nomeRomeo));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Guardia",
            "Guardia corrotta", "Ladra", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mercante", "Monaco", "Nonna", "Nosferatu",
            "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia", "Templare", "Vampiro", "Viaggiatore"
        }
    )
    public void testSegnalazioneInquisitoreNonRiuscitaBallottaggio(String nomeRuolo)
    {
        String nome = "Romina", nomeInquisitore = "Immanuel";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { nomeInquisitore, "Inquisitore" }, { "Stefano", "Guaritore" } });
        segnalazioneInquisitore(nome);
        incrementaVoti(nome, 1);
        incrementaVoti(nomeInquisitore, 1);
        terminaVotazioni();
        verificaAccusati(nomeInquisitore, nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Guardia",
            "Guardia corrotta", "Ladra", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mercante", "Monaco", "Nonna", "Nosferatu",
            "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia", "Templare", "Vampiro", "Viaggiatore"
        }
    )
    public void testSegnalazioneInquisitoreNonRiuscitaNonBallottaggio(String nomeRuolo)
    {
        String nome = "Romina", nomeVittima = "Stefano", nomeInquisitore = "Immanuel";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { nomeInquisitore, "Inquisitore" }, { nomeVittima, "Guaritore" } });
        segnalazioneInquisitore(nome);
        incrementaVoti(nomeInquisitore, 2);
        incrementaVoti(nomeVittima, 2);
        terminaVotazioni();
        verificaAccusati(nomeInquisitore, nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino normale", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia",
            "Sensitiva", "Strega", "Templare", "Vampiro", "Veggente"
        }
    )
    public void testFunzionamentoNegromante(String nomeRuolo)
    {
        String nomeNegromante = "Circe", nomeAssassino = "Agamennone", nome = "Christopher";
        inizializzaPartita(new String[][] { { "Circe", "Negromante" }, { nomeAssassino, "Assassino" }, { nome, nomeRuolo } });
        attaccoNegromante(nomeAssassino);
        attaccoNegromante(nome);
        verificaMaledetto(nomeAssassino);
        verificaMaledetto(nome);
        attaccoAssassino(nomeNegromante);
        terminaNotte();
        verificaNonMaledetto(nomeAssassino);
        verificaNonMaledetto(nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Ghoul", "Giovane lupo", "Giullare", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia", "Sensitiva",
            "Templare", "Vampiro"
        }
    )
    public void testFunzionamentoNegromanteControRomeo(String nomeRuolo)
    {
        String nome = "Mike";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Silvio", "Negromante" }, { "Romano", "Giulietta" } });
        romeizzazione(nome);
        String messaggio = "Mike non può essere maledetto perché Romeo.\nDì al Negromante di cambiare persona.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoNegromante(nome)).withMessage(messaggio);
    }

    @ParameterizedTest @MethodSource("getEsempioCombinazioni")
    public void testNosferatizzazioneAngeloCustode(String nomeRuolo, String tipoLupo)
    {
        String nomeAngelo = "Miriam", nome = "Sara";
        String[][] giocatori =
            new String[][] { { nomeAngelo, "Angelo custode" }, { nome, nomeRuolo }, { "Gianella", tipoLupo }, { "Giuliano", "Nosferatu" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nome);
        attaccoLupi(tipoLupo, nomeAngelo);
        progenizzazioneNosferatu(nomeAngelo);
        verificaFalso(isAmato(nome));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia",
            "Strega", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testNosferatizzazioneAngeloCustodeRomeizzato(String nomeRuolo)
    {
        String nomeAngelo = "Miriam", nome = "Sara", nomeGiulietta = "Pino";
        String[][] giocatori = new String[][]
        {
            { "Alfonso", "Assassino" }, { nomeAngelo, "Angelo custode" }, { nome, nomeRuolo }, { "Giuliano", "Nosferatu" },
            { nomeGiulietta, "Giulietta" }
        };
        inizializzaPartita(giocatori);
        romeizzazione(nomeAngelo);
        verificaAssassinioRomeo(nomeAngelo, nomeGiulietta);
        String messaggioNosferatu = "Miriam è Romeo.\nAvvisa il Nosferatu (Giuliano) della mancata progenizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> progenizzazioneNosferatu(nomeAngelo)).withMessage(messaggioNosferatu);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete",
            "Sidhe", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testNosferatizzazioneAngeloCustodeStregato(String nomeRuolo)
    {
        String nomeAngelo = "Miriam", nome = "Sara";
        String[][] giocatori = new String[][]
        {
            { "Alfonso", "Assassino" }, { nomeAngelo, "Angelo custode" }, { nome, nomeRuolo }, { "Giuliano", "Nosferatu" }, { "Pino", "Strega" }
        };
        inizializzaPartita(giocatori);
        protezioneStrega(nomeAngelo);
        nosferatizzazioneAngeloCustodeAmatoProtetto(nome, nomeAngelo);
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRossoAmatoSenzaAngeloCustode()
    {
        String nomeVittima = "Leonardo", tipoLupo = "Lupo solitario", nomeAngelo = "Gianni";
        inizializzaPartita(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { nomeAngelo, "Angelo custode" } });
        segnalazioneAngeloCustode(nomeVittima);
        incrementaVoti(nomeAngelo, 3);
        terminaVotazioni();
        incrementaVoti(nomeAngelo, 4);
        terminaBallottaggio();
        String messaggio = "Dante è il Lupo solitario. Cappuccetto rosso (Leonardo) si sveglia e lo riconosce.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeVittima)).withMessage(messaggio);
        terminaNotte();
        verificaEliminati(nomeVittima);
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRossoAmatoConAngeloCustode()
    {
        String nomeVittima = "Leonardo", tipoLupo = "Lupo solitario", nomeAngelo = "Gianni";
        inizializzaPartita(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { nomeAngelo, "Angelo custode" } });
        segnalazioneAngeloCustode(nomeVittima);
        String messaggio =
            "Dante è il Lupo solitario. Cappuccetto rosso (Leonardo) si sveglia e lo riconosce.\nInoltre, essendo il Cappuccetto rosso Amato, " +
            "muore Gianni (Angelo custode).";
        verificaFallimentoAttaccoGiocatoreProtetto(nomeVittima, tipoLupo, messaggio);
        verificaEliminati(nomeAngelo);
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRossoRomeo()
    {
        String nomeVittima = "Leonardo", tipoLupo = "Lupo solitario", nomeGiulietta = "Gianni";
        inizializzaPartita(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { nomeGiulietta, "Giulietta" } });
        romeizzazione(nomeVittima);
        String messaggio = "Dante è il Lupo solitario. Cappuccetto rosso (Leonardo) si sveglia e lo riconosce.";
        verificaFallimentoAttaccoGiocatoreProtetto(nomeVittima, tipoLupo, messaggio);
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRossoStregato()
    {
        String nomeVittima = "Leonardo", tipoLupo = "Lupo solitario", nomeStrega = "Gianni";
        inizializzaPartita(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { nomeStrega, "Strega" } });
        protezioneStrega(nomeVittima);
        String messaggio = "Dante è il Lupo solitario. Cappuccetto rosso (Leonardo) si sveglia e lo riconosce.";
        verificaFallimentoAttaccoGiocatoreProtetto(nomeVittima, tipoLupo, messaggio);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Capo branco," +
            "'Dal momento che non ci sono altri lupi del branco, il Cappuccetto rosso (Elena) riconosce il Capo branco (Andrea).\nInoltre, essendo"
            + " il Cappuccetto rosso Amato, muore Mario (Angelo custode).'",
            "Lupo del branco," +
            "'Dal momento che non ci sono altri lupi del branco, il Cappuccetto rosso (Elena) riconosce il Lupo del branco (Andrea).\nInoltre, " +
            "essendo il Cappuccetto rosso Amato, muore Mario (Angelo custode).'",
            "Lupo reietto," +
            "'Dal momento che non ci sono altri lupi del branco, il Cappuccetto rosso (Elena) riconosce il Lupo reietto (Andrea).\nInoltre, " +
            "essendo il Cappuccetto rosso Amato, muore Mario (Angelo custode).'",
            "Lupo solitario," +
            "'Andrea è il Lupo solitario. Cappuccetto rosso (Elena) si sveglia e lo riconosce.\nInoltre, essendo il Cappuccetto rosso Amato, " +
            "muore Mario (Angelo custode).'"
        }
    )
    public void testAttaccoUltimoLupoCappuccettoRossoAmato(String tipoLupo, String messaggio)
    {
        String nomeVittima = "Elena", nomeAngeloCustode = "Mario";
        String[][] giocatori = new String[][]
        {
            { nomeVittima, "Cappuccetto rosso" }, { "Andrea", tipoLupo }, { "Virgilio", "Nonna" }, { nomeAngeloCustode, "Angelo custode" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeVittima);
        verificaFallimentoAttaccoGiocatoreProtetto(nomeVittima, tipoLupo, messaggio);
        verificaEliminati(nomeAngeloCustode);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Capo branco," +
            "'Dal momento che non ci sono altri lupi del branco, il Cappuccetto rosso (Beatrice) riconosce il Capo branco (Dante).\nInoltre, " +
            "essendo il Cappuccetto rosso Amato, muore Adele (Angelo custode).'",
            "Lupo del branco," +
            "'Dal momento che non ci sono altri lupi del branco, il Cappuccetto rosso (Beatrice) riconosce il Lupo del branco (Dante).\n" +
            "Inoltre, essendo il Cappuccetto rosso Amato, muore Adele (Angelo custode).'",
            "Lupo reietto," +
            "'Dal momento che non ci sono altri lupi del branco, il Cappuccetto rosso (Beatrice) riconosce il Lupo reietto (Dante).\nInoltre, " +
            "essendo il Cappuccetto rosso Amato, muore Adele (Angelo custode).'",
            "Lupo solitario," +
            "'Dante è il Lupo solitario. Cappuccetto rosso (Beatrice) si sveglia e lo riconosce.\nInoltre, essendo il Cappuccetto rosso Amato, " +
            "muore Adele (Angelo custode).'"
        }
    )
    public void testAttaccoUltimoLupoCappuccettoRossoAmatoSenzaNonna(String tipoLupo, String messaggio)
    {
        String nomeVittima = "Beatrice", nomeAngeloCustode = "Adele";
        String[][] giocatori =
            new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { nomeAngeloCustode, "Angelo custode" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeVittima);
        verificaFallimentoAttaccoGiocatoreProtetto(nomeVittima, tipoLupo, messaggio);
        verificaEliminati(nomeAngeloCustode);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto" })
    public void testAttaccoLupiCacciatoreRiuscito(String tipoLupo)
    {
        String nomeVittima = "Giacomo";
        inizializzaPartita(new String[][] { { "Aldo", tipoLupo }, { "Giovanni", "Giovane lupo" }, { nomeVittima, "Cacciatore" } });
        verificaAttaccoLupiRiuscito(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino normale", "Eremita", "Ghoul", "Giulietta", "Giullare", "Guardia", "Guardia corrotta", "Inquisitore", "Ladra", "Mercante",
            "Monaco", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Prete", "Spia", "Templare", "Viaggiatore"
        }
    )
    public void testPotereBoiaNonRiuscito(String nomeRuolo)
    {
        String nome = "Miriam", nomeSecondo = "Andrea";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { nomeSecondo, "Pazzo" }, { "Sara", "Borgomastro" } });
        incrementaVoti(nome, 1);
        incrementaVoti(nomeSecondo, 2);
        terminaVotazioni();
        incrementaVoti(nomeSecondo, 2);
        segnalazioneBoia(nome);
        terminaBallottaggio();
        terminaNotte();
        verificaEliminati(nomeSecondo);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Guaritore", "Lupo del branco" })
    public void testPotereBoiaRiuscito(String nomeRuolo)
    {
        String nome = "Miriam", nomeSecondo = "Andrea";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { nomeSecondo, "Pazzo" }, { "Sara", "Borgomastro" } });
        incrementaVoti(nome, 1);
        incrementaVoti(nomeSecondo, 2);
        terminaVotazioni();
        incrementaVoti(nome, 1);
        incrementaVoti(nomeSecondo, 1);
        segnalazioneBoia(nome);
        terminaBallottaggio();
        terminaNotte();
        verificaEliminati(nome);
    }

    @ParameterizedTest
    @CsvSource({ "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Cacciatore", "Lupo del branco" })
    public void testAttaccoCapoBranco(String nomeRuolo)
    {
        String tipoLupo = "Capo branco", nomeVittima = "Damiano";
        inizializzaPartita(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo }, { "Carluccio", "Giovane lupo"} });
        verificaAttaccoLupiRiuscito(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "'Lupo reietto', 'Avvisa il Capo branco (Antonio) che non può attaccare il Lupo reietto (Damiano).'",
            "'Lupo solitario', 'Avvisa il Capo branco (Antonio) che non può attaccare il Lupo solitario (Damiano).'"
        }
    )
    public void testAttaccoCapoBrancoFallito(String nomeRuolo, String messaggio)
    {
        String tipoLupo = "Capo branco", nomeVittima = "Damiano";
        inizializzaPartita(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo } });
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeVittima)).withMessage(messaggio);
        terminaNotte();
        verificaNonEliminati(nomeVittima);
    }

    @Test public void testAttaccoGiovaneLupoCapoBranco()
    {
        String tipoLupo = "Capo branco", nomeVittima = "Damiano";
        inizializzaPartita(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, "Giovane lupo"} });
        verificaAttaccoLupiRiuscito(tipoLupo, nomeVittima);
    }

    @Test public void testAttaccoGiovaneLupoRomeoCapoBranco()
    {
        String tipoLupo = "Capo branco", nomeVittima = "Damiano";
        String[][] giocatori = new String[][] { { "Antonio", tipoLupo }, { nomeVittima, "Giovane lupo" }, { "Laura", "Giulietta" } };
        inizializzaPartita(giocatori);
        verificaAttaccoRomeoFallito(nomeVittima, tipoLupo);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoLupiContadinoMostroStregato(String tipoLupo)
    {
        String nomeVittima = "Damiano";
        String[][] giocatori = new String[][]
        {
            { "Antonio", tipoLupo }, { nomeVittima, "Contadino mostro" }, { "Carluccio", "Giovane lupo"}, { "Willow", "Strega" }
        };
        inizializzaPartita(giocatori);
        String messaggio = "La Strega (Willow) ha cercato di proteggere il Contadino Mostro (Damiano).\nAvvisa Willow della sua morte.";
        assertThatIllegalArgumentException().isThrownBy(() -> protezioneStrega(nomeVittima)).withMessage(messaggio);
        verificaFallimentoAttaccoLupiGiocatoreStregato(nomeVittima, tipoLupo);
    }

    @Test public void testAttaccoGiovaneLupoStregatoCapoBranco()
    {
        String tipoLupo = "Capo branco", nomeVittima = "Damiano";
        String[][] giocatori = new String[][] { { "Antonio", tipoLupo }, { nomeVittima, "Giovane lupo"}, { "Willow", "Strega" } };
        inizializzaPartita(giocatori);
        protezioneStrega(nomeVittima);
        verificaFallimentoAttaccoLupiGiocatoreStregato(nomeVittima, tipoLupo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore di vampiri", "Capo gilda", "Contadino normale", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Leprecauno", "Mago", "Medium", "Medium", "Megera", "Mercante", "Monaco", "Negromante",
            "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro",
            "Veggente"
        }
    )
    public void testAttaccoLupoBrancoRiuscito(String nomeRuolo)
    {
        String tipoLupo = "Lupo del branco", nomeVittima = "Damiano";
        inizializzaPartita(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo }, { "Carluccio", "Giovane lupo"} });
        verificaAttaccoLupiRiuscito(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore di vampiri", "Capo gilda", "Contadino normale", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Leprecauno", "Lupo del branco", "Mago", "Medium", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva",
            "Templare", "Vampiro", "Veggente"
        }
    )
    public void testAttaccoLupoReiettoRiuscito(String nomeRuolo)
    {
        String tipoLupo = "Lupo del branco", nomeVittima = "Damiano";
        inizializzaPartita(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo }, { "Carluccio", "Giovane lupo" } });
        verificaAttaccoLupiRiuscito(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore di vampiri", "Capo gilda", "Contadino normale", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Leprecauno", "Mago", "Medium", "Medium", "Megera", "Mercante", "Monaco",
            "Negromante", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare",
            "Vampiro", "Veggente"
        }
    )
    public void testAttaccoLupoSolitarioRiuscito(String nomeRuolo)
    {
        String tipoLupo = "Lupo del branco", nomeVittima = "Damiano";
        inizializzaPartita(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo } });
        verificaAttaccoLupiRiuscito(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @MethodSource("getEsempioCombinazioni")
    public void testAttaccoLupiRomeo(String nomeRuolo, String tipoLupo)
    {
        String nomeVittima = "Damiano";
        String[][] giocatori =
            new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo }, { "Carluccio", "Giovane lupo" }, { "Monica", "Giulietta" } };
        inizializzaPartita(giocatori);
        verificaAttaccoRomeoFallito(nomeVittima, tipoLupo);
    }

    @ParameterizedTest @MethodSource("getEsempioCombinazioni")
    public void testAttaccoLupiStregato(String nomeRuolo, String tipoLupo)
    {
        String nomeVittima = "Damiano";
        String[][] giocatori =
            new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo }, { "Carluccio", "Giovane lupo"}, { "Monica", "Strega" } };
        inizializzaPartita(giocatori);
        verificaAttaccoRomeoFallito(nomeVittima, tipoLupo);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoLupiContadinoEroeStregato(String tipoLupo)
    {
        String nomeVittima = "Damiano";
        String[][] giocatori =
            new String[][]{ { "Antonio", tipoLupo }, { nomeVittima, "Contadino eroe" }, { "Carluccio", "Giovane lupo" }, { "Maria", "Strega" } };
        inizializzaPartita(giocatori);
        protezioneStrega(nomeVittima);
        verificaFallimentoAttaccoLupiGiocatoreStregato(nomeVittima, tipoLupo);
    }

    @ParameterizedTest @MethodSource("getCombinazioni")
    public void testGuarigioneVittimaLupi(String tipoLupo, String nomeRuolo)
    {
        String nomeVittima = "Damiano";
        String[][] giocatori =
            new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo }, { "Carluccio", "Giovane lupo" }, { "Andrea","Guaritore" } };
        inizializzaPartita(giocatori);
        attaccoLupi(tipoLupo, nomeVittima);
        guarisci(nomeVittima);
        terminaNotte();
        verificaNonEliminati(nomeVittima);
    }

    @Test public void testGuarigioneCappuccettoRosso()
    {
        String nomeVittima = "Damiano";
        String[][] giocatori = new String[][]
            { { "Antonio", "Capo branco" }, { nomeVittima, "Cappuccetto rosso" }, { "Carluccio", "Giovane lupo" }, { "Andrea","Guaritore" } };
        inizializzaPartita(giocatori);
        String messaggio =
            "Dal momento che non ci sono altri lupi del branco, il Cappuccetto rosso (Damiano) riconosce il Capo branco (Antonio).";
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi("Capo branco", nomeVittima)).withMessage(messaggio);
        guarisci(nomeVittima);
        terminaNotte();
        verificaNonEliminati(nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Borgomastro", "Becchino", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino normale", "Eremita", "Ghoul", "Giulietta",
            "Giullare", "Guardia", "Guaritore", "Inquisitore", "Ladra", "Mago", "Medium", "Mercante", "Monaco", "Nonna", "Oratore", "Oste",
            "Pazzo", "Prete", "Spia", "Templare"
        }
    )
    public void testAuraChiara(String nomeRuolo)
    {
        String nome = "Concetta";
        inizializzaPartita(new String[][]{ { nome, nomeRuolo } });
        assertThat(partita.controlloVeggente(nome)).isEqualTo(BIANCA);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Borgomastro", "Becchino", "Bracconiere", "Cacciatore", "Cacciatore di vampiri",
            "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino normale", "Eremita", "Ghoul", "Giulietta", "Giullare", "Guardia",
            "Guaritore", "Inquisitore", "Ladra", "Mago", "Medium", "Mercante", "Monaco", "Nonna", "Oratore", "Oste", "Pazzo", "Prete", "Spia",
            "Templare"
        }
    )
    public void testAuraChiaraAmato(String nomeRuolo)
    {
        String nome = "Concetta";
        inizializzaPartita(new String[][]{ { nome, nomeRuolo } });
        assertThat(partita.controlloVeggente(nome)).isEqualTo(BIANCA);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Assassino", "Bocca di rosa", "Boia", "Capo branco", "Contadino mostro", "Giovane lupo", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Megera", "Negromante", "Nosferatu", "Peccatore", "Posseduto", "Guardia corrotta"
        }
    )
    public void testAuraOscura(String nomeRuolo)
    {
        String nome = "Concetta";
        inizializzaPartita(new String[][]{ { nome, nomeRuolo } });
        verificaControlloVeggenteAuraOscura(nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Assassino", "Bocca di rosa", "Boia", "Capo branco", "Contadino mostro", "Giovane lupo", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Megera", "Negromante", "Nosferatu", "Peccatore", "Posseduto", "Guardia corrotta"
        }
    )
    public void testAuraOscuraAmato(String nomeRuolo)
    {
        String nome = "Concetta";
        inizializzaPartita(new String[][]{ { nome, nomeRuolo } });
        verificaControlloVeggenteAuraOscura(nome);
    }

    @Test public void testControlloVeggenteContadinoMostroPrimaNotte()
    {
        String nome = "Concetta";
        inizializzaPartita(new String[][]{ { nome, "Contadino mostro" } });
        assertThatNoException().isThrownBy(() -> partita.controlloVeggente(nome));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare"
        }
    )
    public void testVampirizzazioneRomeoFallita(String nomeRuolo)
    {
        String nome = "Bruno";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Antonia", "Giulietta" }, { "Carlo", "Vampiro" } });
        romeizzazione(nome);
        String messaggio = "Impossibile vampirizzare Bruno perché Romeo.\nAvvisa il Vampiro (Carlo) della mancata vampirizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoVampiro(nome)).withMessage(messaggio);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare"
        }
    )
    public void testVampirizzazioneAmatoRomeoFallita(String nomeRuolo)
    {
        String nome = "Bruno";
        String[][] giocatori =
            new String[][] { { nome, nomeRuolo }, { "Antonia", "Giulietta" }, { "Carlo", "Vampiro" }, { "Angelo", "Angelo custode" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nome);
        romeizzazione(nome);
        String messaggio = "Impossibile vampirizzare Bruno perché Romeo.\nAvvisa il Vampiro (Carlo) della mancata vampirizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoVampiro(nome)).withMessage(messaggio);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario",
            "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore",
            "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva", "Templare"
        }
    )
    public void testVampirizzazioneAmatoStregatoFallita(String nomeRuolo)
    {
        String nome = "Bruno";
        String[][] giocatori =
            new String[][] { { nome, nomeRuolo }, { "Antonia", "Strega" }, { "Carlo", "Vampiro" }, { "Angelo", "Angelo custode" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nome);
        protezioneStrega(nome);
        String messaggio =
            "Impossibile vampirizzare Bruno perché protetto dalla Strega.\nAvvisa il Vampiro (Carlo) della mancata vampirizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoVampiro(nome)).withMessage(messaggio);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva", "Templare"
        }
    )
    public void testVampirizzazioneStregatoFallita(String nomeRuolo)
    {
        String nome = "Bruno";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Antonia", "Giulietta" }, { "Carlo", "Vampiro" }, { "Maria", "Strega" } });
        protezioneStrega(nome);
        String messaggio = "Impossibile vampirizzare Bruno perché protetto dalla Strega.\nAvvisa il Vampiro (Carlo) della mancata vampirizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoVampiro(nome)).withMessage(messaggio);
    }

    @Test public void testVampirizzazioneContadinoMostroStregatoFallita()
    {
        String nome = "Bruno";
        String[][] giocatori =
            new String[][] { { nome, "Contadino mostro" }, { "Antonia", "Giulietta" }, { "Carlo", "Vampiro" }, { "Maria", "Strega" } };
        inizializzaPartita(giocatori);
        String messaggioStrega = "La Strega (Maria) ha cercato di proteggere il Contadino Mostro (Bruno).\nAvvisa Maria della sua morte.";
        assertThatIllegalArgumentException().isThrownBy(() -> protezioneStrega(nome)).withMessage(messaggioStrega);
        String messaggioVampiro =
            "Impossibile vampirizzare Bruno perché protetto dalla Strega.\nAvvisa il Vampiro (Carlo) della mancata vampirizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoVampiro(nome)).withMessage(messaggioVampiro);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giulietta", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Mago", "Medium", "Megera", "Mercante", "Monaco",
            "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva",
            "Templare", "Vampiro"
        }
    )
    public void testUtilizzoPotereBracconiereCapoBranco(String nomeRuolo)
    {
        String tipoLupo = "Capo branco", nomeVittima = "Giulia";
        inizializzaPartita(new String[][] { { "Ciccio", "Bracconiere" }, { "Piera", tipoLupo }, { nomeVittima, nomeRuolo } });
        verificaPotereBracconiereNonUtilizzato();
        partita.utilizzaPotereBracconiere();
        verificaVero(isPotereBracconiereUtilizzato());
        String messaggio = "Il Bracconiere (Ciccio) ha usato il suo potere, pertanto l'attacco a Giulia fallisce.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeVittima)).withMessage(messaggio);
        partita.riabilitaPotereBracconiere();
        verificaPotereBracconiereNonUtilizzato();
        terminaNotte();
        verificaNonEliminati(nomeVittima);
    }

    @ParameterizedTest @MethodSource("getMessaggiErroreSuicidioLupi")
    public void testSuicidioLupoAmato(String tipoLupo, String messaggioErrore)
    {
        String nomeAngelo = "Elia", nomeAmato = "Alice";
        inizializzaPartita(new String[][] { { nomeAngelo, "Angelo custode" }, { nomeAmato, tipoLupo } });
        segnalazioneAngeloCustode(nomeAmato);
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeAmato)).withMessage(messaggioErrore);
        terminaNotte();
        verificaEliminati(nomeAngelo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Eremita", "Ghoul",
            "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno",
            "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna",
            "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare",
            "Vampiro"
        }
    )
    public void testMorteRomeoGiuliettaCapoBranco(String nomeRuolo)
    {
        String nomeRomeo = "Antonio", nomeGiulietta = "Giulia", tipoLupo = "Capo branco";
        inizializzaPartita(new String[][] { { nomeRomeo, nomeRuolo }, { nomeGiulietta, "Giulietta" }, { "Raffaele", tipoLupo } });
        romeizzazione(nomeRomeo);
        attaccoLupi(tipoLupo, nomeGiulietta);
        terminaNotte();
        verificaEliminati(nomeRomeo, nomeGiulietta);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Eremita", "Ghoul",
            "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno",
            "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna",
            "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare",
            "Vampiro"
        }
    )
    public void testMorteRomeoGiuliettaLupoBranco(String nomeRuolo)
    {
        String nomeRomeo = "Antonio", nomeGiulietta = "Giulia", tipoLupo = "Lupo del branco";
        inizializzaPartita(new String[][] { { nomeRomeo, nomeRuolo }, { nomeGiulietta, "Giulietta" }, { "Raffaele", tipoLupo } });
        romeizzazione(nomeRomeo);
        attaccoLupi(tipoLupo, nomeGiulietta);
        terminaNotte();
        verificaEliminati(nomeRomeo, nomeGiulietta);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Eremita", "Ghoul", "Giovane lupo",
            "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno",
            "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna",
            "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare",
            "Vampiro"
        }
    )
    public void testMorteRomeoAmatoGiuliettaCapoBranco(String nomeRuolo)
    {
        String nomeRomeo = "Antonio", nomeGiulietta = "Giulia", tipoLupo = "Capo branco";
        String[][] giocatori =
            new String[][] { { nomeRomeo, nomeRuolo }, { nomeGiulietta, "Giulietta" }, { "Raffaele", tipoLupo }, { "Angelo", "Angelo custode" } };
        inizializzaPartita(giocatori);
        romeizzazione(nomeRomeo);
        segnalazioneAngeloCustode(nomeRomeo);
        attaccoLupi(tipoLupo, nomeGiulietta);
        terminaNotte();
        verificaEliminati(nomeRomeo, nomeGiulietta);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Eremita", "Ghoul",
            "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno",
            "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna",
            "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testMorteRomeoStregatoGiuliettaCapoBranco(String nomeRuolo)
    {
        String nomeRomeo = "Antonio", nomeGiulietta = "Giulia", tipoLupo = "Capo branco";
        String[][] giocatori =
            new String[][] { { nomeRomeo, nomeRuolo }, { nomeGiulietta, "Giulietta" }, { "Raffaele", tipoLupo }, { "Angelo", "Strega" } };
        inizializzaPartita(giocatori);
        romeizzazione(nomeRomeo);
        protezioneStrega(nomeRomeo);
        attaccoLupi(tipoLupo, nomeGiulietta);
        terminaNotte();
        verificaEliminati(nomeRomeo, nomeGiulietta);
    }

    @Test public void testGuarigioneLupi()
    {
        String nomeLupo = "Giovanni";
        inizializzaPartita(new String[][] { { "Aldo", "Assassino" }, { nomeLupo, "Capo branco" }, { "Giacomo", "Guaritore" } });
        attaccoAssassino(nomeLupo);
        guarisci(nomeLupo);
        terminaNotte();
        verificaNonEliminati(nomeLupo);
    }

    @Test public void testDoppioAttaccoLupiLadra()
    {
        String nomeLadra = "Lucio", tipoLupo = "Capo branco";
        inizializzaPartita(new String[][] { { nomeLadra, "Ladra" }, { "Paola", tipoLupo } });
        String messaggioErrore =
            "Impossible uccidere la Ladra (Lucio) perché protetta almeno una volta dalle Creature dell'ombra.\nAvvisa i lupi dell'attacco " +
            "fallito.";
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeLadra)).withMessage(messaggioErrore);
        terminaNotte();
        verificaNonEliminati(nomeLadra);
        attaccoLupi(tipoLupo, nomeLadra);
        terminaNotte();
        verificaEliminati(nomeLadra);
    }

    @Test public void testAttaccoCapoBrancoLupoBrancoAmato()
    {
        String tipoLupo = "Capo branco", nomeAmato = "Matteo", nomeAngelo = "Michele";
        inizializzaPartita(new String[][]{ { "Andrea", tipoLupo }, { nomeAmato, "Lupo del branco" }, { nomeAngelo, "Angelo custode" } });
        segnalazioneAngeloCustode(nomeAmato);
        String messaggio =
            "Il Capo branco (Andrea) non può attaccare il Lupo del branco amato (Matteo).\nAvvisa l'Angelo custode (Michele) della sua morte.";
        verificaEliminazioneAngeloCustodeAttaccoAmato(tipoLupo, messaggio, nomeAmato, nomeAngelo);
    }

    @Test public void testAttaccoLupiCappuccettoRossoConNonna()
    {
        String tipoLupo = "Capo branco", nomeVittima = "Elisa";
        String[][] giocatori =
            new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Elena", "Nonna" }, { "Alessia", tipoLupo }, { "Alex", "Giovane lupo" } };
        inizializzaPartita(giocatori);
        String messaggioErrore =
            "Fino a che la Nonna (Elena) è in gioco, Cappuccetto Rosso (Elisa) non può essere attaccata dai lupi.\nAvvisali dell'attacco fallito";
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeVittima)).withMessage(messaggioErrore);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore",
            "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testProgenizzazioneRomeoFallitaNosferatu(String nomeRuolo)
    {
        String nomeRomeo = "Biagio", nomeGiulietta = "Stefano";
        String[][] giocatori =
            new String[][] { { "Stefano", "Giulietta" }, { "Brenda", "Nosferatu" }, { "Emma", "Assassino" }, { nomeRomeo, nomeRuolo } };
        inizializzaPartita(giocatori);
        romeizzazione(nomeRomeo);
        verificaAssassinioRomeo(nomeRomeo, nomeGiulietta);
        String messaggioNosferatu = "Biagio è Romeo.\nAvvisa il Nosferatu (Brenda) della mancata progenizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> progenizzazioneNosferatu(nomeRomeo)).withMessage(messaggioNosferatu);
        verificaFalso(partita.isProgenieNosferatuViva(nomeRomeo));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete",
            "Sidhe", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testProgenizzazioneStregatoFallitaNosferatu(String nomeRuolo)
    {
        String nome = "Biagio";
        String[][] giocatori =
            new String[][] { { "Stefano", "Strega" }, { "Brenda", "Nosferatu" }, { "Emma", "Assassino" }, { nome, nomeRuolo } };
        inizializzaPartita(giocatori);
        protezioneStrega(nome);
        attaccoAssassino(nome);
        String messaggio = "Biagio è protetto dalla Strega.\nAvvisa il Nosferatu (Brenda) della mancata progenizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> progenizzazioneNosferatu(nome)).withMessage(messaggio);
        verificaFalso(partita.isProgenieNosferatuViva(nome));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete",
            "Sidhe", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testProgenizzazioneGiuliettaStregataNosferatuFallita(String nomeRuolo)
    {
        String nome = "Biagio", nomeRomeo = "Marcello";
        String[][] giocatori = new String[][]
        {
            { "Stefano", "Strega" }, { "Brenda", "Nosferatu" }, { "Emma", "Assassino" }, { nome, "Giulietta" }, { nomeRomeo, nomeRuolo }
        };
        inizializzaPartita(giocatori);
        romeizzazione(nomeRomeo);
        protezioneStrega(nome);
        attaccoAssassino(nome);
        String messaggio = "Biagio è protetto dalla Strega.\nAvvisa il Nosferatu (Brenda) della mancata progenizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> progenizzazioneNosferatu(nome)).withMessage(messaggio);
        verificaFalso(partita.isProgenieNosferatuViva(nome));
    }

    @Test public void testProgenizzazioneContadinoMostroStregatoFallitaNosferatu()
    {
        String nome = "Biagio";
        String[][] giocatori =
            new String[][] { { "Stefano", "Strega" }, { "Brenda", "Nosferatu" }, { "Emma", "Assassino" }, { nome, "Contadino mostro" } };
        inizializzaPartita(giocatori);
        String messaggioStrega = "La Strega (Stefano) ha cercato di proteggere il Contadino Mostro (Biagio).\nAvvisa Stefano della sua morte.";
        assertThatIllegalArgumentException().isThrownBy(() -> protezioneStrega(nome)).withMessage(messaggioStrega);
        attaccoAssassino(nome);
        String messaggio = "Biagio è protetto dalla Strega.\nAvvisa il Nosferatu (Brenda) della mancata progenizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> progenizzazioneNosferatu(nome)).withMessage(messaggio);
        verificaFalso(partita.isProgenieNosferatuViva(nome));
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
        String nome = "Chiara";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Paolo", "Sensitiva" } });
        verificaControlloSensitiva(nome, esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, VILLAGGIO", "Assassino, NON_VILLAGGIO", "Azzeccagarbugli, NON_VILLAGGIO", "Bardo, VILLAGGIO",
            "Bocca di rosa, NON_VILLAGGIO", "Borgomastro, NON_VILLAGGIO", "Becchino, VILLAGGIO", "Bracconiere, VILLAGGIO",
            "Cacciatore, VILLAGGIO", "Cacciatore di vampiri, VILLAGGIO", "Capo branco, NON_VILLAGGIO", "Capo gilda, NON_VILLAGGIO",
            "Cappuccetto rosso, VILLAGGIO", "Contadino eroe, VILLAGGIO", "Contadino mostro, VILLAGGIO", "Contadino normale, VILLAGGIO",
            "Eremita, VILLAGGIO", "Ghoul, NON_VILLAGGIO", "Giovane lupo, NON_VILLAGGIO", "Giulietta, NON_VILLAGGIO", "Giullare, NON_VILLAGGIO",
            "Guardia, VILLAGGIO", "Guardia corrotta, NON_VILLAGGIO", "Guaritore, VILLAGGIO", "Inquisitore, NON_VILLAGGIO",
            "Ladra, NON_VILLAGGIO", "Lupo del branco, NON_VILLAGGIO", "Lupo reietto, NON_VILLAGGIO", "Lupo solitario, NON_VILLAGGIO",
            "Mago, VILLAGGIO", "Medium, VILLAGGIO", "Megera, NON_VILLAGGIO", "Mercante, NON_VILLAGGIO", "Monaco, VILLAGGIO",
            "Negromante, NON_VILLAGGIO", "Nosferatu, NON_VILLAGGIO", "Nonna, VILLAGGIO", "Oratore, NON_VILLAGGIO", "Oste, VILLAGGIO",
            "Pazzo, NON_VILLAGGIO", "Peccatore, VILLAGGIO", "Posseduto, NON_VILLAGGIO", "Prete, VILLAGGIO", "Spia, NON_VILLAGGIO",
            "Strega, VILLAGGIO", "Templare, NON_VILLAGGIO", "Traditore, NON_VILLAGGIO", "Vampiro, NON_VILLAGGIO", "Veggente, VILLAGGIO",
            "Viaggiatore, NON_VILLAGGIO"
        }
    )
    public void testControlloSensitivaAmato(String nomeRuolo, EsitoControlloSensitiva esito)
    {
        String nome = "Chiara";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Paolo", "Sensitiva" }, { "Federico", "Angelo custode" } });
        segnalazioneAngeloCustode(nome);
        verificaControlloSensitiva(nome, esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oste", "Pazzo", "Peccatore",
            "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva", "Templare"
        }
    )
    public void testSconfittaBallottaggioGiulietta(String nomeRuolo)
    {
        String nomeRomeo = "Paolo", nomeGiulietta = "Luca";
        inizializzaPartita(new String[][] { { nomeRomeo, nomeRuolo }, { nomeGiulietta, "Giulietta" } });
        romeizzazione(nomeRomeo);
        incrementaVoti(nomeRomeo, 2);
        terminaVotazioni();
        incrementaVoti(nomeRomeo, 1);
        terminaBallottaggio();
        terminaNotte();
        verificaEliminati(nomeRomeo, nomeGiulietta);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario",
            "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore",
            "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva", "Templare"
        }
    )
    public void testSconfittaBallottaggioRomeo(String nomeRuolo)
    {
        String nomeRomeo = "Paolo", nomeGiulietta = "Luca";
        inizializzaPartita(new String[][] { { nomeRomeo, nomeRuolo }, { nomeGiulietta, "Giulietta" } });
        romeizzazione(nomeRomeo);
        incrementaVoti(nomeGiulietta, 2);
        terminaVotazioni();
        incrementaVoti(nomeGiulietta, 1);
        terminaBallottaggio();
        terminaNotte();
        verificaEliminati(nomeRomeo, nomeGiulietta);
    }

    @ParameterizedTest @CsvSource({ "Cacciatore", "Cappuccetto rosso", "Contadino eroe" })
    public void testProgenizzazioneNosferatuVittimaAssassino(String nomeRuolo)
    {
        String nomeVittima = "Hal";
        inizializzaPartita(new String[][] { { "Sinestro", "Assassino" }, { nomeVittima, nomeRuolo }, { "John", "Nosferatu" } });
        attaccoAssassino(nomeVittima);
        progenizzazioneNosferatu(nomeVittima);
        terminaNotte();
        verificaNonEliminati(nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario",
            "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto",
            "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testProgenizzazioneRomeoFallita(String nomeRuolo)
    {
        String nomeRomeo = "Giulio", nomeGiulietta = "Lucia";
        String[][] giocatori =
            new String[][] { { "Alex", "Assassino" }, { nomeRomeo, nomeRuolo }, { "Lucia", "Giulietta" }, { "Nicolas", "Nosferatu" } };
        inizializzaPartita(giocatori);
        romeizzazione(nomeRomeo);
        verificaAssassinioRomeo(nomeRomeo, nomeGiulietta);
        String messaggioNosferatu = "Giulio è Romeo.\nAvvisa il Nosferatu (Nicolas) della mancata progenizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> progenizzazioneNosferatu(nomeRomeo)).withMessage(messaggioNosferatu);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Cacciatore", "Capo branco", "Contadino discendente dei lupi",
            "Contadino eroe", "Contadino mostro", "Eremita"
        }
    )
    public void testGuarigioneVittimeAssassino(String nomeRuolo)
    {
        String nome = "Carlo";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { "Pietro", "Assassino" }, { "Lorenzo", "Guaritore" } });
        attaccoAssassino(nome);
        guarisci(nome);
        terminaNotte();
        verificaNonEliminati(nome);
    }

    @Test public void testNegromanteControEremita()
    {
        inizializzaPartita(new String[][] { { "Salvo", "Negromante" }, { "Balduccio", "Eremita" } });
        String messaggio = "Balduccio è l'Eremita.\nAvvisa Salvo (Negromante) che non può maledirlo, e che indicare qualcun altro";
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoNegromante("Balduccio")).withMessage(messaggio);
    }

    @Test public void testProtezioneStregaContadinoMostro()
    {
        String nomeContadino = "Paolo";
        inizializzaPartita(new String[][] { { "Sonia", "Strega" }, { "Paolo", "Contadino mostro" } });
        String messaggio = "La Strega (Sonia) ha cercato di proteggere il Contadino Mostro (Paolo).\nAvvisa Sonia della sua morte.";
        assertThatIllegalArgumentException().isThrownBy(() -> protezioneStrega(nomeContadino)).withMessage(messaggio);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoPossedutoContadinoMostroNonProtetto(String tipoLupo)
    {
        String nomePosseduto = "Agostino", nomeContadino = "Serena";
        inizializzaPartita(new String[][] { { "Piera", tipoLupo }, { nomePosseduto, "Posseduto" }, { nomeContadino, "Contadino mostro" } });
        attaccoLupi(tipoLupo, nomePosseduto);
        partita.passaPosseduto(nomeContadino);
        verificaCorrettezzaPossessione(nomeContadino);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoPossedutoContadinoMostroStregato(String tipoLupo)
    {
        String nomePosseduto = "Agostino", nomeContadino = "Serena";
        String[][] giocatori = new String[][]
        {
            { "Piera", tipoLupo }, { nomePosseduto, "Posseduto" }, { nomeContadino, "Contadino mostro" }, { "Salamandra", "Strega" }
        };
        inizializzaPartita(giocatori);
        String messaggioContadino =
            "La Strega (Salamandra) ha cercato di proteggere il Contadino Mostro (Serena).\nAvvisa Salamandra della sua morte.";
        assertThatIllegalArgumentException().isThrownBy(() -> protezioneStrega(nomeContadino)).withMessage(messaggioContadino);
        attaccoLupi(tipoLupo, nomePosseduto);
        String messaggioPosseduto =
            "Serena (Contadino mostro) è protetto dalla Strega.\nAvvisa il Posseduto (Agostino) che non può possederlo.";
        assertThatIllegalStateException().isThrownBy(() -> partita.passaPosseduto(nomeContadino)).withMessage(messaggioPosseduto);
        verificaFalso(isPosseduto(nomeContadino));
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoPossedutoContadinoMostroRomeo(String tipoLupo)
    {
        String nomePosseduto = "Agostino", nomeContadino = "Serena";
        String[][] giocatori = new String[][]
        {
            { "Piera", tipoLupo }, { nomePosseduto, "Posseduto" }, { nomeContadino, "Contadino mostro" }, { "Salamandra", "Giulietta" }
        };
        inizializzaPartita(giocatori);
        romeizzazione(nomeContadino);
        attaccoLupi(tipoLupo, nomePosseduto);
        String messaggioPosseduto =
            "Serena (Contadino mostro) è Romeo.\nAvvisa il Posseduto (Agostino) che non può possederlo.";
        assertThatIllegalStateException().isThrownBy(() -> partita.passaPosseduto(nomeContadino)).withMessage(messaggioPosseduto);
        verificaFalso(isPosseduto(nomeContadino));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Prete", "Sidhe", "Spia", "Strega",
            "Sensitiva", "Templare", "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAttaccoAngeloCustodeAssassino(String nomeRuolo)
    {
        String nomeAmato = "Elio", nomeAngelo = "Giorgia";
        inizializzaPartita(new String[][] { { nomeAmato, nomeRuolo }, { "Morgan", "Assassino" }, { nomeAngelo, "Angelo custode" } });
        segnalazioneAngeloCustode(nomeAmato);
        verificaAmato(nomeAmato);
        verificaAttaccoAssassino(nomeAngelo);
        verificaNonAmato(nomeAmato);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Prete", "Sidhe", "Spia", "Sensitiva",
            "Templare", "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAttaccoAngeloCustodeStregatoAssassino(String nomeRuolo)
    {
        String nomeAmato = "Elio", nomeAngelo = "Giorgia";
        String[][] giocatori =
            new String[][] { { nomeAmato, nomeRuolo }, { "Morgan", "Assassino" }, { nomeAngelo, "Angelo custode" }, { "Duccio", "Strega" } };
        inizializzaPartita(giocatori);
        protezioneStrega(nomeAngelo);
        segnalazioneAngeloCustode(nomeAmato);
        verificaAmato(nomeAmato);
        verificaAttaccoAssassino(nomeAngelo);
        verificaNonAmato(nomeAmato);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Prete", "Sidhe", "Spia", "Sensitiva", "Strega", "Templare",
            "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAttaccoAngeloCustodeRomeoAssassino(String nomeRuolo)
    {
        String nomeAmato = "Elio", nomeAngelo = "Giorgia", nomeGiulietta = "Duccio";
        String[][] giocatori =
            new String[][] { { nomeAmato, nomeRuolo }, { "Morgan", "Assassino" }, { nomeAngelo, "Angelo custode" }, { nomeGiulietta, "Giulietta" } };
        inizializzaPartita(giocatori);
        romeizzazione(nomeAngelo);
        segnalazioneAngeloCustode(nomeAmato);
        verificaAmato(nomeAmato);
        String messaggio = "Giorgia è Romeo.\nAvvisa anche Duccio (Giulietta) del fatto che deve morire.";
        verificaEccezioneAttaccoAssassino(nomeAngelo, messaggio);
        terminaNotte();
        verificaEliminati(nomeAngelo, nomeGiulietta);
        verificaNonAmato(nomeAmato);
    }

    @ParameterizedTest @CsvSource({ "Nosferatu", "Vampiro" })
    public void testTrasferimentoAttaccoAssassinoGhoul(String nomeRuolo)
    {
        String nomeVittima = "Giacomo", nomeGhoul = "Aldo";
        inizializzaPartita(new String[][] { { nomeGhoul, "Ghoul" }, { "Giovanni", "Assassino" }, { nomeVittima, nomeRuolo } });
        attaccoAssassino(nomeVittima);
        terminaNotte();
        verificaEliminazione(nomeGhoul);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoNosferatuAssassino(String tipoLupo)
    {
        String nomeAssassino = "Pietro";
        inizializzaPartita(new String[][] { { "Lucio", tipoLupo }, { nomeAssassino, "Assassino" }, { "Robert", "Nosferatu" } });
        attaccoLupi(tipoLupo, nomeAssassino);
        progenizzazioneNosferatu(nomeAssassino);
        terminaNotte();
        verificaNonEliminati(nomeAssassino);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoNosferatuAssassinoRomeo(String tipoLupo)
    {
        String nomeAssassino = "Pietro", nomeGiulietta = "Duccio";
        String[][] giocatori =
            new String[][] { { "Lucio", tipoLupo }, { nomeAssassino, "Assassino" }, { "Robert", "Nosferatu" }, { nomeGiulietta, "Giulietta" } };
        inizializzaPartita(giocatori);
        romeizzazione(nomeAssassino);
        attaccoLupi(tipoLupo, nomeGiulietta);
        String messaggio = "Pietro è Romeo.\nAvvisa il Nosferatu (Robert) della mancata progenizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> progenizzazioneNosferatu(nomeAssassino)).withMessage(messaggio);
        terminaNotte();
        verificaEliminati(nomeAssassino);
    }

    @Test public void testAttaccoNosferatuAssassinoStregato()
    {
        String nomeAssassino = "Pietro", nomeContadinoMostro = "Lucio";
        String[][] giocatori = new String[][]
        {
            { nomeContadinoMostro, "Contadino mostro" }, { nomeAssassino, "Assassino" }, { "Robert", "Nosferatu" }, { "Duccio", "Strega" }
        };
        inizializzaPartita(giocatori);
        protezioneStrega(nomeAssassino);
        terminaNotte();
        attaccoAssassino(nomeContadinoMostro);
        String messaggio = "Pietro è protetto dalla Strega.\nAvvisa il Nosferatu (Robert) della mancata progenizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> progenizzazioneNosferatu(nomeAssassino)).withMessage(messaggio);
        terminaNotte();
        verificaEliminati(nomeAssassino);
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
    public void testVittoriaRomeoGiulietta(String nomeRuolo)
    {
        String nomeRomeo = "Alice", nomeGiulietta = "Anna";
        inizializzaPartita(new String[][] { { nomeGiulietta, "Giulietta" }, { nomeRomeo, nomeRuolo } });
        romeizzazione(nomeRomeo);
        for(String nome : new String[]{ nomeRomeo, nomeGiulietta }) verificaVittoriaGiocatore(nome);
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
    public void testSconfittaRomeoGiulietta(String nomeRuolo)
    {
        String nomeRomeo = "Alice", nomeGiulietta = "Anna";
        inizializzaPartita(new String[][] { { nomeGiulietta, "Giulietta" }, { nomeRomeo, nomeRuolo } });
        romeizzazione(nomeRomeo);
        incrementaVoti(nomeGiulietta, 1);
        terminaVotazioni();
        incrementaVoti(nomeGiulietta, 1);
        terminaBallottaggio();
        for(String nome : new String[]{ nomeRomeo, nomeGiulietta }) verificaPartitaPersa(nome);
    }

    @Test public void testGuaritoreMaledetto()
    {
        String nomeAssassino = "Pietro", nomeMegera = "Maria";
        inizializzaPartita(new String[][] { { "Guido", "Guaritore" }, { nomeAssassino, "Assassino" }, { nomeMegera, "Megera" } });
        attaccoAssassino(nomeMegera);
        guarisci(nomeMegera);
        terminaNotte();
        verificaEsitoPartitaGiocatore(nomeAssassino, NON_FINITO);
        incrementaVoti(nomeAssassino, 2);
        terminaVotazioni();
        incrementaVoti(nomeAssassino, 2);
        terminaBallottaggio();
        verificaPartitaPersa(nomeAssassino);
    }

    @ParameterizedTest @CsvSource({ "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Prete" })
    public void testAttaccoPossedutoRomeo(String nomeRuolo)
    {
        String nome = "Max", nomePosseduto = "Claudio";
        String[][] giocatori =
            new String[][] { { nome, nomeRuolo }, { "Mauro", "Giulietta" }, { nomePosseduto, "Posseduto" }, { "Roberto", "Assassino" } };
        inizializzaPartita(giocatori);
        romeizzazione(nome);
        String messaggio = "Max (" + nomeRuolo + ") è Romeo.\nAvvisa il Posseduto (Claudio) che non può possederlo.";
        verificaAttaccoPossedutoNonRiuscito(nomePosseduto, nome, messaggio);
    }

    @ParameterizedTest @CsvSource({ "Altra guardia", "Prete" }) public void testAttaccoPossedutoStregato(String nomeRuolo)
    {
        String nome = "Max", nomePosseduto = "Claudio";
        String[][] giocatori =
            new String[][] { { nome, nomeRuolo }, { "Mauro", "Strega" }, { nomePosseduto, "Posseduto" }, { "Roberto", "Assassino" } };
        inizializzaPartita(giocatori);
        protezioneStrega(nome);
        String messaggio = "Max (" + nomeRuolo + ") è protetto dalla Strega.\nAvvisa il Posseduto (Claudio) che non può possederlo.";
        verificaAttaccoPossedutoNonRiuscito(nomePosseduto, nome, messaggio);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoPossedutoAssassino(String tipoLupo)
    {
        String nomePosseduto = "Paolo", nomeAssassino = "Luca";
        inizializzaPartita(new String[][] { { "Andrea", tipoLupo }, { "Luca", "Assassino" }, { nomePosseduto, "Posseduto" } });
        attaccoLupi(tipoLupo, nomePosseduto);
        verificaPassaggioPossedutoCorretto(nomeAssassino);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoPossedutoAssassinoRomeo(String tipoLupo)
    {
        String nomePosseduto = "Paolo", nomeAssassino = "Luca";
        String[][] giocatori =
            new String[][] { { "Andrea", tipoLupo }, { nomeAssassino, "Assassino" }, { nomePosseduto, "Posseduto" }, { "Lara", "Giulietta" } };
        inizializzaPartita(giocatori);
        romeizzazione(nomeAssassino);
        attaccoLupi(tipoLupo, nomePosseduto);
        String messaggio = "Luca (Assassino) è Romeo.\nAvvisa il Posseduto (Paolo) che non può possederlo.";
        verificaErroreAttaccoPosseduto(nomeAssassino, messaggio);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoPossedutoAssassinoStregato(String tipoLupo)
    {
        String nomePosseduto = "Paolo", nomeAssassino = "Luca";
        String[][] giocatori =
            new String[][] { { "Andrea", tipoLupo }, { nomeAssassino, "Assassino" }, { nomePosseduto, "Posseduto" }, { "Lara", "Strega" } };
        inizializzaPartita(giocatori);
        protezioneStrega(nomeAssassino);
        attaccoLupi(tipoLupo, nomePosseduto);
        String messaggio = "Luca (Assassino) è protetto dalla Strega.\nAvvisa il Posseduto (Paolo) che non può possederlo.";
        verificaErroreAttaccoPosseduto(nomeAssassino, messaggio);
    }

    @Test public void testSconfittaVampiroNosferatu()
    {
        inizializzaPartita(new String[][] { { "Elisa", "Cacciatore di vampiri" }, { "Giorgia", "Prete" } });
        verificaVero(isVampiroSconfitto());
        verificaFalso(isVampiroVincitore());
        verificaVero(isNosferatuSconfitto());
        verificaFalso(isNosferatuVincitore());
    }

    @Test public void testVittoriaVampiro()
    {
        String nomeVittima = "Nathan", nomeLupo = "Oz";
        inizializzaPartita(new String[][] { { "Angel", "Vampiro" }, { nomeLupo, "Capo branco" }, { nomeVittima, "Prete" } });
        attaccoVampiro(nomeVittima);
        incrementaVoti(nomeLupo, 2);
        terminaVotazioni();
        incrementaVoti(nomeLupo, 2);
        terminaBallottaggio();
        verificaFalso(isVampiroSconfitto());
        verificaVero(isVampiroVincitore());
    }

    @Test public void testVittoriaNosferatu()
    {
        String nomeVittima = "Nathan", nomeLupo = "Oz", tipoLupo = "Capo branco";
        inizializzaPartita(new String[][] { { "Angel", "Nosferatu" }, { nomeLupo, tipoLupo }, { nomeVittima, "Prete" } });
        attaccoLupi(tipoLupo, nomeVittima);
        progenizzazioneNosferatu(nomeVittima);
        terminaNotte();
        incrementaVoti(nomeLupo, 2);
        terminaVotazioni();
        incrementaVoti(nomeLupo, 2);
        terminaBallottaggio();
        verificaFalso(isNosferatuSconfitto());
        verificaVero(isNosferatuVincitore());
    }

    @Test public void testEliminazioneVampiro()
    {
        String nomeVampiro = "Spike", nomeVittima = "Nathan", nomeLupo = "Oz", tipoLupo = "Lupo del branco";
        inizializzaPartita(new String[][] { { nomeVampiro, "Vampiro" }, { nomeLupo, tipoLupo }, { nomeVittima, "Prete" } });
        attaccoVampiro(nomeVittima);
        attaccoLupi(tipoLupo, nomeVampiro);
        verificaFalso(isVampiroSconfitto());
        verificaFalso(isVampiroVincitore());
    }

    @Test public void testEliminazioneNosferatu()
    {
        String nomeVampiro = "Spike", nomeVittima = "Nathan", nomeLupo = "Oz", tipoLupo = "Lupo del branco";
        inizializzaPartita(new String[][] { { nomeVampiro, "Nosferatu" }, { nomeLupo, tipoLupo }, { nomeVittima, "Prete" } });
        attaccoLupi(tipoLupo, nomeVittima);
        progenizzazioneNosferatu(nomeVittima);
        terminaNotte();
        incrementaVoti(nomeVampiro, 2);
        terminaVotazioni();
        incrementaVoti(nomeVampiro, 2);
        terminaBallottaggio();
        verificaFalso(isNosferatuSconfitto());
        verificaFalso(isNosferatuVincitore());
    }

    @ParameterizedTest @CsvSource({ "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Giullare" })
    public void testPresenzaRomeoGiulietta(String nomeRuolo)
    {
        String nome = "Arturo";
        inizializzaPartita(new String[][] { { "Tommaso", "Giulietta" }, { nome, nomeRuolo } });
        romeizzazione(nome);
        verificaVero(partita.isRomeoGiuliettaPresenti());
    }

    @ParameterizedTest @CsvSource({ "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino" })
    public void testRomeoSconfittoPerAssassinio(String nomeRuolo)
    {
        String nomeRomeo = "Giulia", nomeGiulietta = "Valentina";
        inizializzaPartita(new String[][] { { nomeGiulietta, "Giulietta" }, { nomeRomeo, nomeRuolo }, { "Pietro", "Assassino" } });
        romeizzazione(nomeRomeo);
        verificaAssassinioRomeo(nomeRomeo, nomeGiulietta);
        verificaPartitePerseRomeoGiulietta(nomeRomeo, nomeGiulietta);
    }

    @ParameterizedTest @CsvSource({ "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino" })
    public void testRomeoSconfittoPerAssassinioGiulietta(String nomeRuolo)
    {
        String nomeRomeo = "Giulia", nomeGiulietta = "Valentina";
        inizializzaPartita(new String[][] { { nomeGiulietta, "Giulietta" }, { nomeRomeo, nomeRuolo }, { "Pietro", "Assassino" } });
        romeizzazione(nomeRomeo);
        attaccoAssassino(nomeGiulietta);
        verificaPartitePerseRomeoGiulietta(nomeRomeo, nomeGiulietta);
    }

    @ParameterizedTest @MethodSource("getCombinazioni")
    public void testRomeoSconfittoPerAttaccoLupiGiulietta(String nomeRuolo, String tipoLupo)
    {
        String nomeGiulietta = "Tonio", nomeRomeo = "Milo";
        inizializzaPartita(new String[][] { { nomeGiulietta, "Giulietta" }, { "Milo", nomeRuolo }, { "Lucio", tipoLupo } });
        romeizzazione(nomeRomeo);
        attaccoLupi(tipoLupo, nomeGiulietta);
        verificaPartitePerseRomeoGiulietta(nomeGiulietta, nomeRomeo);
    }

    @ParameterizedTest @CsvSource({ "Assassino", "Capo gilda", "Guardia corrotta", "Ladra", "Spia" })
    public void testVittoriaAltraGuardiaEliminata(String tipoCriminale)
    {
        String nomeAltraGuardia = "Lino";
        inizializzaPartita(new String[][] { { nomeAltraGuardia, "Altra guardia" }, { "Pino", "Guardia" }, { "Dino", tipoCriminale } });
        incrementaVoti(nomeAltraGuardia, 2);
        terminaVotazioni();
        incrementaVoti(nomeAltraGuardia, 2);
        terminaBallottaggio();
        terminaNotte();
        verificaVittoriaGiocatore(nomeAltraGuardia);
    }

    @ParameterizedTest @MethodSource("getCombinazioniPosseduto")
    public void testVittoriaConPosseduto(String tipoLupo, String nomeRuoloVittima, String nomeAltroRuolo, EsitoPartita esito)
    {
        String nomeVittima = "Max", nomeLupo = "Mauro", nomePosseduto = "Claudio";
        String[][] giocatori = new String[][]
        {
            { nomeVittima, nomeRuoloVittima }, { nomeLupo, tipoLupo }, { nomePosseduto, "Posseduto" }, { "Piero", nomeAltroRuolo }
        };
        inizializzaPartita(giocatori);
        attaccoLupi(tipoLupo, nomePosseduto);
        passaPosseduto(nomeVittima);
        terminaNotte();
        incrementaVoti(nomeLupo, 2);
        terminaVotazioni();
        incrementaVoti(nomeLupo, 2);
        terminaBallottaggio();
        verificaEsitoPartitaGiocatore(nomeVittima, esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare",
            "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testVittoriaAngeloCustodePresente(String nomeRuolo)
    {
        String nome = "Ezio", nomeAngeloCustode = "Cesare";
        inizializzaPartita(new String[][] { { nomeAngeloCustode, "Angelo custode" }, { nome, nomeRuolo } });
        segnalazioneAngeloCustode(nome);
        verificaVittoriaGiocatore(nomeAngeloCustode);
    }

    @ParameterizedTest @CsvSource({ "Angelo custode", "Giulietta" }) public void testPresenzaAmanti(String nomeRuolo)
    {
        inizializzaPartita(new String[][] { { "Alessandro", nomeRuolo } });
        verificaVero(partita.isAmantiPresenti());
    }

    @ParameterizedTest @CsvSource
    (
        { "Altra guardia", "Capo branco", "Giovane lupo", "Guardia", "Lupo del branco", "Lupo reietto", "Lupo solitario" }
    )
    public void testMortePostGildata(String nomeRuolo)
    {
        String nome = "Vittoria", nomeCapoGilda = "Sandra";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { nomeCapoGilda, "Capo gilda" } });
        String messaggio = "Impossibile criminalizzare Vittoria.\nIl Capo gilda (Sandra) muore.";
        assertThatIllegalArgumentException().isThrownBy(() -> gildata(nome)).withMessage(messaggio);
        terminaNotte();
        verificaEliminati(nomeCapoGilda);
    }

    @ParameterizedTest @CsvSource
    (
        { "Altra guardia", "Capo branco", "Giovane lupo", "Guardia", "Lupo del branco", "Lupo reietto", "Lupo solitario" }
    )
    public void testMorteCapoGildaAmatoPostGildata(String nomeRuolo)
    {
        String nome = "Vittoria", nomeCapoGilda = "Sandra";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { nomeCapoGilda, "Capo gilda" }, { "Elia", "Angelo custode" } });
        segnalazioneAngeloCustode(nomeCapoGilda);
        String messaggio = "Impossibile criminalizzare Vittoria.\nIl Capo gilda (Sandra) muore.";
        assertThatIllegalArgumentException().isThrownBy(() -> gildata(nome)).withMessage(messaggio);
        terminaNotte();
        verificaEliminati(nomeCapoGilda);
    }

    @ParameterizedTest @CsvSource
    (
        { "Altra guardia", "Capo branco", "Giovane lupo", "Guardia", "Lupo del branco", "Lupo reietto", "Lupo solitario" }
    )
    public void testProgenizzazioneCapoGildaAmatoMortoPostGildata(String nomeRuolo)
    {
        String nome = "Vittoria", nomeCapoGilda = "Sandra";
        String[][] giocatori =
            new String[][] { { nome, nomeRuolo }, { nomeCapoGilda, "Capo gilda" }, { "Elia", "Angelo custode" }, { "Werner", "Nosferatu" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeCapoGilda);
        String messaggio = "Impossibile criminalizzare Vittoria.\nIl Capo gilda (Sandra) muore.";
        assertThatIllegalArgumentException().isThrownBy(() -> gildata(nome)).withMessage(messaggio);
        progenizzazioneNosferatu(nomeCapoGilda);
        terminaNotte();
        verificaNonEliminati(nomeCapoGilda);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore",
            "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Spia", "Templare",
            "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAttaccoAssassinoAmatoAngeloCustodeStregato(String nomeRuolo)
    {
        String nomeAmato = "Cristian", nomeAngeloCustode = "Gabriele";
        String[][] giocatori =
            new String[][] { { nomeAmato, nomeRuolo }, { "Carmine", "Assassino" }, { nomeAngeloCustode, "Angelo custode" }, { "Paola", "Strega" } };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeAmato);
        protezioneStrega(nomeAngeloCustode);
        String messaggio =
            "L'attacco dell'amato (Cristian) da parte dell'Assassino (Carmine) causa la morte del suo Angelo custode (Gabriele).\nAvvisa " +
            "Gabriele dell'attacco subito.";
        verificaEccezioneAttaccoAssassino(nomeAmato, messaggio);
        terminaNotte();
        verificaEliminati(nomeAngeloCustode);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore",
            "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Spia",
            "Strega", "Templare", "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAttaccoAssassinoAmatoAngeloCustodeRomeo(String nomeRuolo)
    {
        String nomeAmato = "Cristian", nomeAngeloCustode = "Gabriele";
        String[][] giocatori = new String[][]
        {
            { nomeAmato, nomeRuolo }, { "Carmine", "Assassino" }, { nomeAngeloCustode, "Angelo custode" }, { "Paola", "Giulietta" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeAmato);
        romeizzazione(nomeAngeloCustode);
        String messaggio =
            "L'attacco dell'amato (Cristian) da parte dell'Assassino (Carmine) causa la morte del suo Angelo custode (Gabriele).\nAvvisa " +
            "Gabriele dell'attacco subito.";
        verificaEccezioneAttaccoAssassino(nomeAmato, messaggio);
        terminaNotte();
        verificaEliminati(nomeAngeloCustode);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoLupoAmatoContadinoEroe(String tipoLupo)
    {
        String nomeLupo = "Frank", nomeVittima = "John";
        inizializzaPartita(new String[][] { { nomeLupo, tipoLupo }, { "Hal", "Angelo custode" }, { nomeVittima, "Contadino eroe" } });
        segnalazioneAngeloCustode(nomeLupo);
        String messaggioErrore =
            "L'attacco al Contadino eroe (John) causa la morte anche del lupo attaccante (Frank).\nAvvisa entrambi i giocatori della loro " +
            "morte.";
        verificaEccezioneAttaccoContadino(messaggioErrore, tipoLupo, nomeVittima, nomeLupo);
        terminaNotte();
        verificaEliminati(nomeLupo, nomeVittima);
    }

    @ParameterizedTest @MethodSource("getAbbinamentiLupoContadino")
    public void testAttaccoLupoAmatoContadinoRomeo(String tipoLupo, String tipoContadino)
    {
        String nomeLupo = "Frank", nomeVittima = "John";
        inizializzaPartita(new String[][] { { nomeLupo, tipoLupo }, { "Hal", "Angelo custode" }, { nomeVittima, tipoContadino } });
        segnalazioneAngeloCustode(nomeLupo);
        romeizzazione(nomeVittima);
        String messaggio = "John non muore perché Romeo.\nAvvisa i lupi della sua mancata morte.";
        verificaFallimentoAttaccoGiocatoreProtetto(nomeVittima, tipoLupo, messaggio);
        terminaNotte();
        verificaNonEliminati(nomeLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoLupoAmatoContadinoEroeStregato(String tipoLupo)
    {
        String nomeLupo = "Frank", nomeVittima = "John";
        inizializzaPartita(new String[][] { { nomeLupo, tipoLupo }, { "Hal", "Strega" }, { nomeVittima, "Contadino eroe" } });
        segnalazioneAngeloCustode(nomeLupo);
        protezioneStrega(nomeVittima);
        String messaggio = "John non muore perché protetto dalla Strega.\nAvvisa i lupi della sua mancata morte.";
        verificaFallimentoAttaccoGiocatoreProtetto(nomeVittima, tipoLupo, messaggio);
        terminaNotte();
        verificaNonEliminati(nomeLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoLupoAmatoContadinoMostroStregato(String tipoLupo)
    {
        String nomeLupo = "Frank", nomeVittima = "John";
        inizializzaPartita(new String[][] { { nomeLupo, tipoLupo }, { "Hal", "Strega" }, { nomeVittima, "Contadino mostro" } });
        segnalazioneAngeloCustode(nomeLupo);
        String messaggioStrega = "La Strega (Hal) ha cercato di proteggere il Contadino Mostro (John).\nAvvisa Hal della sua morte.";
        assertThatIllegalArgumentException().isThrownBy(() -> protezioneStrega(nomeVittima)).withMessage(messaggioStrega);
        String messaggio = "John non muore perché protetto dalla Strega.\nAvvisa i lupi della sua mancata morte.";
        verificaFallimentoAttaccoGiocatoreProtetto(nomeVittima, tipoLupo, messaggio);
        terminaNotte();
        verificaNonEliminati(nomeLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoFallitoEremita(String tipoLupo)
    {
        String nomeAmato = "Salvatore", nomeAngelo = "Maddalena";
        inizializzaPartita(new String[][] { { "Mario", tipoLupo }, { nomeAmato, "Eremita" }, { "Maddalena", "Angelo custode" } });
        segnalazioneAngeloCustode(nomeAmato);
        attaccoLupi(tipoLupo, nomeAmato);
        terminaNotte();
        verificaNonEliminati(nomeAmato, nomeAngelo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "'Cacciatore di vampiri', 'Il tentativo di vampirizzazione del Cacciatore di vampiri (Terzo) causa la morte del Ghoul (Quarto).\n" +
            "Avvisa Quarto della sua morte.'",
            "'Capo branco', 'Il tentativo di vampirizzazione del Capo branco (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto della " +
            "sua morte.'",
            "'Giovane lupo', 'Il tentativo di vampirizzazione del Giovane lupo (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto " +
            "della sua morte.'",
            "'Lupo del branco', 'Il tentativo di vampirizzazione del Lupo del branco (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa " +
            "Quarto della sua morte.'",
            "'Lupo reietto', 'Il tentativo di vampirizzazione del Lupo reietto (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto " +
            "della sua morte.'",
            "'Lupo solitario', 'Il tentativo di vampirizzazione del Lupo solitario (Terzo) causa la morte del Ghoul (Quarto).\nAvvisa Quarto " +
            "della sua morte.'"
        }
    )
    public void testMorteGhoulAmatoPostVampirizzazione(String nomeRuoloVittima, String messaggioErrore)
    {
        String nomeVittima = "Terzo", nomeGhoul = "Quarto";
        String[][] giocatori = new String[][]
        {
            { "Primo", "Angelo custode" }, { "Secondo", "Vampiro" }, { nomeVittima, nomeRuoloVittima }, { nomeGhoul, "Ghoul" }
        };
        inizializzaPartita(giocatori);
        segnalazioneAngeloCustode(nomeGhoul);
        verificaMortePostAttaccoVampiro(nomeVittima, messaggioErrore, nomeGhoul);
        terminaNotte();
        verificaEliminati(nomeGhoul);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario",
            "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore",
            "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testVittoriaAngeloCustodeRomeizzatoVivo(String nomeRuolo)
    {
        String nome = "Ezio", nomeAngeloCustode = "Cesare";
        inizializzaPartita(new String[][] { { nomeAngeloCustode, "Angelo custode" }, { nome, nomeRuolo }, { "Chiara", "Giulietta" } });
        segnalazioneAngeloCustode(nome);
        romeizzazione(nomeAngeloCustode);
        verificaEsitoPartitaGiocatore(nomeAngeloCustode, VITTORIA);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare",
            "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testVittoriaAngeloCustodeEliminato(String nomeRuolo)
    {
        String nome = "Ezio", nomeAngelo = "Cesare";
        inizializzaPartita(new String[][] { { nomeAngelo, "Angelo custode" }, { nome, nomeRuolo }, { "Steven", "Giulietta" } });
        segnalazioneAngeloCustode(nome);
        romeizzazione(nomeAngelo);
        incrementaVoti(nomeAngelo, 2);
        terminaVotazioni();
        incrementaVoti(nomeAngelo, 2);
        terminaBallottaggio();
        verificaEsitoPartitaGiocatore(nomeAngelo, VITTORIA);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testSuicidioLupoAmatoRomeo(String tipoLupo)
    {
        String nomeVittima = "Antonio";
        inizializzaPartita(new String[][] { { nomeVittima, tipoLupo }, { "Damiano", "Angelo custode" }, { "Carluccio", "Giulietta"} });
        segnalazioneAngeloCustode(nomeVittima);
        romeizzazione(nomeVittima);
        verificaAttaccoRomeoFallito(nomeVittima, tipoLupo);
        terminaNotte();
        verificaNonEliminati(nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testSuicidioLupoRomeoGiuliettaAmato(String tipoLupo)
    {
        String nomeVittima = "Antonio", nomeGiulietta = "Carluccio";
        inizializzaPartita(new String[][] { { nomeVittima, tipoLupo }, { "Damiano", "Angelo custode" }, { nomeGiulietta, "Giulietta"} });
        segnalazioneAngeloCustode(nomeGiulietta);
        romeizzazione(nomeVittima);
        verificaAttaccoRomeoFallito(nomeVittima, tipoLupo);
        terminaNotte();
        verificaNonEliminati(nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testTriploAttaccoLadraAmata(String tipoLupo)
    {
        String nomeLadra = "Arsenio", nomeAngelo = "Gabriele";
        inizializzaPartita(new String[][] { { "Damiano", tipoLupo }, { nomeLadra, "Ladra" }, { nomeAngelo, "Angelo custode" } });
        segnalazioneAngeloCustode(nomeLadra);
        String messaggioErroreLadra =
            "Impossible uccidere la Ladra (Arsenio) perché protetta almeno una volta dalle Creature dell'ombra.\nAvvisa i lupi dell'attacco " +
            "fallito.";
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeLadra)).withMessage(messaggioErroreLadra);
        terminaNotte();
        String messaggioErroreAmato =
            "Il " + tipoLupo + " (Damiano) non può attaccare il Ladra amato (Arsenio).\nAvvisa l'Angelo custode (Gabriele) della sua morte.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeLadra)).withMessage(messaggioErroreAmato);
        terminaNotte();
        verificaNonEliminati(nomeLadra);
        verificaEliminati(nomeAngelo);
        attaccoLupi(tipoLupo, nomeLadra);
        terminaNotte();
        verificaEliminati(nomeLadra);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoTraditore(String tipoLupo)
    {
        String nomeTraditore = "Daphne";
        inizializzaPartita(new String[][] { { "Alemanno", tipoLupo }, { nomeTraditore, "Traditore" } });
        verificaEccezioneAttaccoTraditore(tipoLupo, nomeTraditore);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoTraditoreAmato(String tipoLupo)
    {
        String nomeTraditore = "Daphne";
        inizializzaPartita(new String[][] { { "Alemanno", tipoLupo }, { nomeTraditore, "Traditore" }, { "Ruben", "Angelo custode" } });
        segnalazioneAngeloCustode(nomeTraditore);
        verificaEccezioneAttaccoTraditore(tipoLupo, nomeTraditore);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore",
            "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Traditore", "Vampiro",
            "Veggente", "Viaggiatore"
        }
    )
    public void testVampirizzazioneAngeloCustode(String nomeRuolo)
    {
        String nomeAngeloCustode = "Simona", nomeAmato = "Sabrina";
        inizializzaPartita(new String[][] { { "Eugenio", "Vampiro" }, { nomeAngeloCustode, "Angelo custode" }, { nomeAmato, nomeRuolo } });
        segnalazioneAngeloCustode(nomeAmato);
        verificaVero(isAmato(nomeAmato));
        attaccoVampiro(nomeAngeloCustode);
        verificaFalso(isAmato(nomeAmato));
    }

    @ParameterizedTest
    @CsvSource({ "Assassino", "Capo gilda", "Guardia corrotta", "Spia", "Ladra", "Bocca di rosa", "Borgomastro", "Mercante", "Oratore" })
    public void testAzzeramentoAzzeccagarbugli(String nomeRuolo)
    {
        String nome = "Rodolfo", nomeAzzeccagarbugli = "Selvaggia";
        inizializzaPartita(new String[][] { { nome, nomeRuolo }, { nomeAzzeccagarbugli, "Azzeccagarbugli" } });
        segnalazioneAzzeccagarbugli(nome);
        incrementaVoti(nome, 1);
        incrementaVoti(nomeAzzeccagarbugli, 1);
        terminaVotazioni();
        verificaAccusati(nomeAzzeccagarbugli);
        verificaNonAccusato(nome);
    }

    @Test public void testRiconoscimentoNegromante()
    {
        String nomeBecchino = "Simone";
        inizializzaPartita(new String[][] { { "Alessandro", "Negromante" }, { nomeBecchino, "Becchino" } });
        riconosciNegromante();
        verificaFazione(NEGROMANTE, nomeBecchino);
        verificaControlloVeggente(nomeBecchino, BIANCA);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete",
            "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAvvisoEliminazioneMaledetto(String nomeRuolo)
    {
        String nomeBecchino = "Simone", nome = "Lucio";
        String[][] giocatori =
            new String[][] { { "Alessandro", "Negromante" }, { nomeBecchino, "Becchino" }, { nome, nomeRuolo }, { "Mario", "Assassino" } };
        inizializzaPartita(giocatori);
        attaccoNegromante(nome);
        verificaFazione(Fazione.VILLAGGIO, nomeBecchino);
        attaccoAssassino(nome);
        terminaNotte();
        verificaVero(partita.avvisoEliminazioneMaledetto());
    }


    private void riconosciNegromante() { partita.riconosciNegromante(); }

    private void segnalazioneBoia(String nome) { partita.segnalazioneBoia(nome); }

    private void segnalazioneAzzeccagarbugli(String nome) { partita.segnalazioneAzzeccagarbugli(nome); }

    private void verificaControlloVeggenteAuraOscura(String nome)
    {
        assertThat(partita.controlloVeggente(nome)).isEqualTo(NERA);
    }

    private void verificaEccezioneAttaccoTraditore(String tipoLupo, String nomeTraditore)
    {
        String messaggioErrore = "I Lupi hanno deciso di attaccare il Traditore (" + nomeTraditore + ").\nEnrico si sveglia e riconosce i Lupi.";
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeTraditore)).withMessage(messaggioErrore);
        terminaNotte();
        verificaNonEliminati(nomeTraditore);
    }

    private void verificaFallimentoVampirizzazionePossedutoAmato(String nomePosseduto, String nomeVampiro)
    {
        String messaggioErrore =
            "Il Vampiro (" + nomeVampiro + ") non può vampirizzare il Posseduto (" + nomePosseduto + ").\n" + nomeVampiro +
            " diventerà il Posseduto e " + nomePosseduto + " che morirà.";
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoVampiro(nomePosseduto)).withMessage(messaggioErrore);
    }

    private static Stream<Arguments> getMessaggiErroreSuicidioLupi()
    {
        String[][] argomenti =
        {
            { "Capo branco", "Il Capo branco amato (Alice) non può suicidarsi.\nAvvisa l'Angelo custode (Elia) della sua morte." },
            { "Lupo del branco", "Il Lupo del branco amato (Alice) non può suicidarsi.\nAvvisa l'Angelo custode (Elia) della sua morte." },
            { "Lupo reietto", "Il Lupo reietto amato (Alice) non può suicidarsi.\nAvvisa l'Angelo custode (Elia) della sua morte." },
            { "Lupo solitario", "Il Lupo solitario amato (Alice) non può suicidarsi.\nAvvisa l'Angelo custode (Elia) della sua morte." }
        };
        Arguments[] risultato = new Arguments[argomenti.length];
        for(int i = 0; i < risultato.length; i++) risultato[i] = Arguments.of(argomenti[i][0], argomenti[i][1]);
        return stream(risultato);
    }

    private void verificaLupizzazioneContadino(String tipoLupo, Fazione fazione, String messaggio, String nomeContadino)
    {
        verificaVittimaSbagliata(tipoLupo, nomeContadino, messaggio);
        assertThat(partita.getAura(nomeContadino)).isEqualTo(NERA);
        verificaFazione(fazione, nomeContadino);
    }

    private void verificaFazione(Fazione fazione, String nome) { assertThat(getFazione(nome)).isEqualTo(fazione); }

    private static Stream<Arguments> getAbbinamentiLupoContadino()
    {
        String[] tipiLupo = { "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" };
        String[] tipiContadino = { "Contadino eroe", "Contadino mostro" };
        Arguments[] argomenti = new Arguments[tipiLupo.length * tipiContadino.length];
        int i = 0;
        for(String tipoLupo : tipiLupo) for(String tipoContadino : tipiContadino)
        {
            argomenti[i] = Arguments.of(tipoLupo, tipoContadino);
            i++;
        }
        return stream(argomenti);
    }

    private static Stream<Arguments> getEsempioMessaggiErroreNosferatuAmato()
    {
        String[][] argomenti =
        {
            { "Capo branco", "Impossibile progenizzare il Capo branco (Giuliano).\nAvvisa il Nosferatu (Michele) della sua morte." },
            { "Lupo del branco", "Impossibile progenizzare il Lupo del branco (Giuliano).\nAvvisa il Nosferatu (Michele) della sua morte." },
            { "Giovane lupo", "Impossibile progenizzare il Giovane lupo (Giuliano).\nAvvisa il Nosferatu (Michele) della sua morte." },
            { "Lupo reietto", "Impossibile progenizzare il Lupo reietto (Giuliano).\nAvvisa il Nosferatu (Michele) della sua morte." },
            { "Lupo solitario", "Impossibile progenizzare il Lupo solitario (Giuliano).\nAvvisa il Nosferatu (Michele) della sua morte." },
            { "Contadino mostro", "Impossibile progenizzare il Contadino mostro (Giuliano).\nAvvisa il Nosferatu (Michele) della sua morte." }
        };
        Arguments[] risultato = new Arguments[argomenti.length];
        for(int i = 0; i < risultato.length; i++) risultato[i] = Arguments.of(argomenti[i][0], argomenti[i][1]);
        return stream(risultato);
    }

    private void verificaEccezioneAttaccoAssassino(String nomeVittima, String messaggio)
    {
        assertThatIllegalStateException().isThrownBy(() -> attaccoAssassino(nomeVittima)).withMessage(messaggio);
    }

    private void verificaVittoriaGiocatore(String nomeAngelo) { verificaEsitoPartitaGiocatore(nomeAngelo, VITTORIA); }

    private static Stream<Arguments> getCombinazioniPosseduto()
    {
        String[] tipiLupo = { "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" };
        String[] nomiRuoli = { "Assassino", "Altra guardia", "Azzeccagarbugli", "Bardo" };
        String[] nomiAltriRuoliVittoria =
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino normale", "Eremita", "Ghoul", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore",
            "Ladra", "Leprecauno", "Mago", "Medium", "Mercante", "Monaco", "Nonna", "Oratore", "Oste", "Prete", "Spia", "Strega", "Sensitiva",
            "Templare", "Pazzo", "Peccatore", "Sidhe", "Traditore", "Veggente"
        };
        String[] nomiAltriRuoliSconfitta = { "Contadino mostro", "Giovane lupo", "Negromante", "Nosferatu", "Vampiro" };
        List<Arguments> argomenti = new ArrayList<>();
        for(String tipoLupo : tipiLupo) for(String nomeRuoloVittima : nomiRuoli) for(String nomeAltroRuolo : nomiAltriRuoliVittoria)
            argomenti.add(Arguments.of(tipoLupo, nomeRuoloVittima, nomeAltroRuolo, VITTORIA));
        for(String tipoLupo : tipiLupo) for(String nomeRuoloVittima : nomiRuoli) for(String nomeAltroRuolo : nomiAltriRuoliSconfitta)
            if(!nomeRuoloVittima.equals(nomeAltroRuolo)) argomenti.add(Arguments.of(tipoLupo, nomeRuoloVittima, nomeAltroRuolo, SCONFITTA));
        return argomenti.stream();
    }

    private void verificaPartitePerseRomeoGiulietta(String nomeGiulietta, String nomeRomeo)
    {
        terminaNotte();
        verificaEliminati(nomeGiulietta, nomeRomeo);
        for(String nome : new String[] {nomeGiulietta, nomeRomeo}) verificaPartitaPersa(nome);
    }

    private void verificaPartitaPersa(String nome) { verificaEsitoPartitaGiocatore(nome, SCONFITTA); }

    private void verificaEsitoPartitaGiocatore(String nome, EsitoPartita sconfitta)
    {
        assertThat(partita.getEsitoPartitaGiocatore(nome)).isEqualTo(sconfitta);
    }

    private boolean isVampiroSconfitto() { return partita.isVampiroSconfitto(); }

    private boolean isVampiroVincitore() { return partita.isVampiroVincitore(); }

    private boolean isNosferatuSconfitto() { return partita.isNosferatuSconfitto(); }

    private boolean isNosferatuVincitore() { return partita.isNosferatuVincitore(); }

    private void verificaPassaggioPossedutoCorretto(String nome)
    {
        passaPosseduto(nome);
        verificaVero(isPosseduto(nome));
    }

    private void verificaAttaccoPossedutoNonRiuscito(String nomePosseduto, String nomeVittima, String messaggio)
    {
        attaccoAssassino(nomePosseduto);
        verificaErroreAttaccoPosseduto(nomeVittima, messaggio);
    }

    private void verificaErroreAttaccoPosseduto(String nomeVittima, String messaggio)
    {
        assertThatIllegalStateException().isThrownBy(() -> passaPosseduto(nomeVittima)).withMessage(messaggio);
        verificaFalso(isPosseduto(nomeVittima));
    }

    private boolean isPosseduto(String nome) { return partita.isPosseduto(nome); }

    private void verificaAssassinioRomeo(String nomeRomeo, String nomeGiulietta)
    {
        String messaggio = (nomeRomeo + " è Romeo.\nAvvisa anche " + nomeGiulietta + " (Giulietta) del fatto che deve morire.");
        assertThatIllegalStateException().isThrownBy(() -> attaccoAssassino(nomeRomeo)).withMessage(messaggio);
    }

    private void verificaPotereBracconiereNonUtilizzato() { verificaFalso(isPotereBracconiereUtilizzato()); }

    private boolean isPotereBracconiereUtilizzato() { return partita.isPotereBracconiereUtilizzato(); }

    private void verificaEliminazioneAngeloCustodeAttaccoAmato
    (
        String tipoLupo, String messaggio, String nomeAmato, String nomeAngeloCustode
    )
    {
        verificaAmato(nomeAmato);
        verificaFallimentoAttaccoGiocatoreProtetto(nomeAmato, tipoLupo, messaggio);
        verificaEliminazione(nomeAngeloCustode);
    }

    private void verificaAttaccoRomeoFallito(String nomeVittima, String tipoLupo)
    {
        romeizzazione(nomeVittima);
        String messaggio = nomeVittima + " non muore perché Romeo.\nAvvisa i lupi della sua mancata morte.";
        verificaFallimentoAttaccoGiocatoreProtetto(nomeVittima, tipoLupo, messaggio);
    }

    private void verificaFallimentoAttaccoLupiGiocatoreStregato(String nomeVittima, String tipoLupo)
    {
        String messaggio = "Damiano non muore perché protetto dalla Strega.\nAvvisa i lupi della sua mancata morte.";
        verificaFallimentoAttaccoGiocatoreProtetto(nomeVittima, tipoLupo, messaggio);
    }

    private void verificaFallimentoAttaccoGiocatoreProtetto(String nomeVittima, String tipoLupo, String messaggio)
    {
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeVittima)).withMessage(messaggio);
        terminaNotte();
        verificaNonEliminati(nomeVittima);
    }

    private void verificaAttaccoLupiRiuscito(String tipoLupo, String nomeVittima)
    {
        attaccoLupi(tipoLupo, nomeVittima);
        terminaNotte();
        verificaEliminati(nomeVittima);
    }

    private void verificaAttaccoAssassino(String nomeVittima)
    {
        attaccoAssassino(nomeVittima);
        terminaNotte();
        verificaEliminazione(nomeVittima);
    }

    private void verificaAttaccoAssassinoAmato(String nomeVittima, String nomeAssassino, String nomeAngelo)
    {
        segnalazioneAngeloCustode(nomeVittima);
        String messaggio =
            "L'attacco dell'amato (" + nomeVittima + ") da parte dell'Assassino (" + nomeAssassino + ") causa la morte del suo Angelo custode (" +
            nomeAngelo + ").\nAvvisa " + nomeAngelo + " dell'attacco subito.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoAssassino(nomeVittima)).withMessage(messaggio);
        terminaNotte();
        verificaEliminazione(nomeAngelo);
        verificaNonEliminati(nomeVittima);
    }

    private void verificaLupoBranco(String nome) { verificaVero(partita.isLupoBranco(nome)); }

    private void verificaCapoBranco(String nome) { verificaVero(partita.isCapoBranco(nome)); }

    private void verificaLupoReietto(String nome) { verificaVero(partita.isLupoReietto(nome)); }

    private void verificaLupoSolitario(String nome) { verificaVero(partita.isLupoSolitario(nome)); }

    private void verificaProtezioneCacciatore(String tipoLupo, String nomeCacciatore)
    {
        terminaNotte();
        String messaggioCacciatore = nomeCacciatore + " è il Cacciatore ed è protetto dall'attacco del lupo ex Nonna.\nAvvisa i lupi dell'attacco fallito.";
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeCacciatore)).withMessage(messaggioCacciatore);
        verificaNonEliminati(nomeCacciatore);
    }

    private void nosferatizzazioneAngeloCustodeAmatoProtetto(String nome, String nomeAngelo)
    {
        segnalazioneAngeloCustode(nome);
        attaccoAssassino(nomeAngelo);
        String messaggio = "Miriam è protetto dalla Strega.\nAvvisa il Nosferatu (Giuliano) della mancata progenizzazione.";
        assertThatIllegalStateException().isThrownBy(() -> progenizzazioneNosferatu(nomeAngelo)).withMessage(messaggio);
        verificaAmato(nome);
    }

    private void verificaAmato(String nome) { verificaVero(isAmato(nome)); }

    private void verificaNonAmato(String nome) { verificaVero(isAmato(nome)); }

    private boolean isAmato(String nome) { return partita.isAmato(nome); }

    private static Stream<Arguments> getEsempioCombinazioni()
    {
        String[] tipiLupo = { "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" }, altriRuoli =
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo gilda", "Contadino eroe", "Contadino mostro", "Contadino normale",
            "Eremita", "Ghoul", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Leprecauno", "Mago", "Medium",
            "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia",
            "Strega", "Sensitiva", "Templare", "Vampiro"
        };
        List<Arguments> argomenti = new ArrayList<>();
        for(String nomeRuolo : altriRuoli) for(String tipoLupo : tipiLupo) argomenti.add(Arguments.of(nomeRuolo, tipoLupo));
        return argomenti.stream();
    }

    private void verificaFallimentoNosferatizzazionePossedutoAmato
    (
        String nomeAngelo, String nomePosseduto, String nomeNosferatu, String tipoLupo
    )
    {
        segnalazioneAngeloCustode(nomePosseduto);
        attaccoLupi(tipoLupo, nomeAngelo);
        terminaNotte();
        verificaFallimentoNosferatizzazionePosseduto(nomePosseduto, nomeNosferatu, tipoLupo);
    }

    private void verificaFallimentoVampirizzazionePosseduto(String nomePosseduto, String nomeVampiro)
    {
        String messaggio =
            "Il Vampiro (" + nomeVampiro + ") non può vampirizzare il Posseduto (" + nomePosseduto + ").\n" + nomeVampiro +
            " diventerà il Posseduto e " + nomePosseduto + " che morirà.";
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoVampiro(nomePosseduto)).withMessage(messaggio);
        verificaEliminazione(nomePosseduto);
        verificaVero(isPosseduto(nomeVampiro));
    }

    private void verificaFallimentoNosferatizzazionePosseduto(String nomePosseduto, String nomeNosferatu, String tipoLupo)
    {
        String messaggio =
            "Il Nosferatu (" + nomeNosferatu + ") non può progenizzare il Posseduto (" + nomePosseduto + ").\n" + nomeNosferatu +
            " diventerà il Posseduto e " + nomePosseduto + " che morirà.";
        attaccoLupi(tipoLupo, nomePosseduto);
        assertThatIllegalArgumentException().isThrownBy(() -> progenizzazioneNosferatu(nomePosseduto)).withMessage(messaggio);
        verificaEliminazione(nomePosseduto);
        verificaVero(isPosseduto(nomeNosferatu));
    }

    private void attaccoPossedutoPreteAmato(String tipoLupo, String nomePosseduto, String nomeAngelo, String nomePrete)
    {
        segnalazioneAngeloCustode(nomePosseduto);
        attaccoLupi(tipoLupo, nomeAngelo);
        terminaNotte();
        attaccoPossedutoPrete(tipoLupo, nomePosseduto, nomePrete);
    }

    private void attaccoPossedutoPrete(String tipoLupo, String nomePosseduto, String nomePrete)
    {
        attaccoLupi(tipoLupo, nomePosseduto);
        assertThatIllegalArgumentException().isThrownBy(() -> passaPosseduto(nomePrete)).withMessage("Impossibile possedere il Prete.");
    }

    private void verificaMorteGhoul(String tipoLupo, String nomeVittima, String messaggio, String nomeGhoul)
    {
        attaccoLupi(tipoLupo, nomeVittima);
        verificaMortePostAttaccoNosferatu(nomeVittima, messaggio, nomeGhoul);
    }

    private static Stream<Arguments> getCombinazioni()
    {
        String[] tipiLupo = { "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" };
        String[] nomiRuoli =
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore di vampiri", "Capo gilda", "Ghoul", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore",
            "Leprecauno", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore",
            "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente"
        };
        List<Arguments> argomenti = new ArrayList<>();
        for(String tipoLupo : tipiLupo) for(String nomeRuolo : nomiRuoli) argomenti.add(Arguments.of(tipoLupo, nomeRuolo));
        return argomenti.stream();
    }

    private static Stream<Arguments> getEsempioAttaccoAmato()
    {
        String[] tipiLupo = { "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" };
        String[] nomiRuoli =
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo gilda", "Contadino eroe", "Contadino mostro", "Contadino normale", "Ghoul", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Leprecauno", "Mago", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega",
            "Sensitiva", "Templare", "Vampiro"
        };
        List<Arguments> argomenti = new ArrayList<>();
        for(String tipoLupo : tipiLupo) for(String nomeRuolo : nomiRuoli)
        {
            String messaggio =
                "Il " + tipoLupo + " (Maria) non può attaccare il " + nomeRuolo + " amato (Giuseppe).\nAvvisa l'Angelo custode (Erode) della " +
                "sua morte.";
            argomenti.add(Arguments.of(tipoLupo, nomeRuolo, messaggio));
        }
        return argomenti.stream();
    }

    private void guarisci(String nome) { partita.guarisci(nome); }

    private void verificaMorteCapoGilda(String nomeVittima, String messaggio, String nomeCapoGilda)
    {
        verificaFallimentoGildata(nomeVittima, messaggio);
        terminaNotte();
        verificaEliminazione(nomeCapoGilda);
    }

    private void verificaAttaccoNonna(String tipoLupo, String nomeVittima, String messaggio, String nomeLupo)
    {
        verificaVittimaSbagliata(tipoLupo, nomeVittima, messaggio);
        verificaEliminati(nomeLupo);
    }

    private void verificaEccezioneAttaccoContadino(String messaggio, String tipoLupo, String nomeVittima, String nomeLupo)
    {
        verificaVittimaSbagliata(tipoLupo, nomeVittima, messaggio);
        terminaNotte();
        verificaEliminati(nomeLupo, nomeVittima);
    }

    private void verificaVittimaSbagliata(String tipoLupo, String nomeVittima, String messaggio)
    {
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoLupi(tipoLupo, nomeVittima)).withMessage(messaggio);
    }

    private static Stream<Arguments> getEsempiAttacchiContadini()
    {
        String[][] contadini =
        {
            {
                "Contadino eroe",
                "L'attacco al Contadino eroe (Filippo) causa la morte anche del lupo attaccante (Iris).\nAvvisa entrambi i giocatori della loro " +
                "morte."
            },
            {
                "Contadino mostro",
                "L'attacco al Contadino mostro (Filippo) causa la morte anche del lupo attaccante (Iris).\nAvvisa entrambi i giocatori della " +
                "loro morte."
            }
        };
        String[] lupi = { "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" };
        List<Arguments> argomenti = new ArrayList<>();
        for(String[] contadino : contadini) for(String lupo : lupi) argomenti.add(Arguments.of(contadino[0], lupo, contadino[1]));
        return argomenti.stream();
    }

    private void verificaAttaccoLupiAngeloCustodeFallito(String tipoLupo, String nome, String messaggio)
    {
        assertThatIllegalStateException().isThrownBy(() -> attaccoLupi(tipoLupo, nome)).withMessage(messaggio);
        verificaNonEliminati(nome);
    }

    private void protezioneStrega(String nome) { partita.protezioneStrega(nome); }

    private void romeizzazione(String nome) { partita.romeizzazione(nome); }

    private void verificaCorrettezzaPossessione(String nome)
    {
        verificaPassaggioPossedutoCorretto(nome);
    }

    private void passaPosseduto(String nome) { partita.passaPosseduto(nome); }

    private void verificaNonMaledetto(String nome) { verificaFalso(isMaledetto(nome)); }

    private void verificaMistico(String nomeMegera) { verificaControlloMago(nomeMegera, MISTICO); }

    private void verificaControlloMago(String nomeMistico, Misticismo misticismo)
    {
        assertThat(partita.controlloMago(nomeMistico)).isEqualTo(misticismo);
    }

    private void verificaMaledetto(String nome) { verificaVero(isMaledetto(nome)); }

    private boolean isMaledetto(String nomeMago) { return partita.isMaledetto(nomeMago); }

    private void verificaMortePostAttaccoVampiro(String nomeVittima, String messaggio, String nomeMorto)
    {
        verificaFallimentoVampirizzazione(nomeVittima, messaggio);
        terminaNotte();
        verificaEliminati(nomeMorto);
    }

    private void verificaMortePostAttaccoNosferatu(String nomeVittima, String messaggio, String nomeMorto)
    {
        verificaFallimentoProgenizzazione(nomeVittima, messaggio);
        terminaNotte();
        verificaEliminati(nomeMorto);
    }

    private void verificaAttaccoVampiroRiuscito(String nome)
    {
        assertThatNoException().isThrownBy(() -> attaccoVampiro(nome));
    }

    private void verificaFallimentoVampirizzazione(String nomeVittima, String messaggio)
    {
        assertThatIllegalArgumentException().isThrownBy(() -> attaccoVampiro(nomeVittima)).withMessage(messaggio);
    }

    private void verificaFallimentoProgenizzazione(String nomeVittima, String messaggio)
    {
        assertThatIllegalArgumentException().isThrownBy(() -> progenizzazioneNosferatu(nomeVittima)).withMessage(messaggio);
    }

    private void verificaFallimentoGildata(String nomeVittima, String messaggio)
    {
        assertThatIllegalArgumentException().isThrownBy(() -> gildata(nomeVittima)).withMessage(messaggio);
    }

    private void attaccoVampiro(String nome) { partita.attaccoVampiro(nome); }

    private Misticismo controlloMago(String nome) { return partita.controlloMago(nome); }

    private void verificaControlloMedium(String nomeVittima, Aura risultato)
    {
        verificaAura(partita.controlloMedium(nomeVittima), risultato);
    }

    private void verificaFazioneNosferatu(String nome) { verificaVero(isFazioneNosferatu(nome)); }

    private boolean isFazioneNosferatu(String nome) { return partita.isFazioneNosferatu(nome); }

    private void verificaAmatoNonVivo() { verificaFalso(isAmatoVivo()); }

    private boolean isAmatoVivo() { return partita.isAmatoVivo(); }

    private boolean isCriminaliPresenti() { return partita.isCriminaliPresenti(); }

    private boolean isLupoAttaccanteVivo() { return partita.isLupoAttaccanteVivo(); }

    private boolean isLupoReiettoVivo() { return partita.isLupoReiettoVivo(); }

    private boolean isNoGiocatoriVivi() { return partita.isNoGiocatoriVivi(); }

    private void verificaProgenieNosferatuNonViva(String nome) { verificaFalso(isProgenieNosferatuViva(nome)); }

    private boolean isProgenieNosferatuViva(String nome) { return partita.isProgenieNosferatuViva(nome); }

    private void verificaNosferatuNonVivo(String nome) { verificaFalso(isNosferatuVivo(nome)); }

    private boolean isNosferatuVivo(String nome) { return partita.isNosferatuVivo(nome); }

    private void verificaGhoulNonVivo(String nome) { verificaFalso(isGhoulVivo(nome)); }

    private boolean isGhoulVivo(String nomeGhoul) { return partita.isGhoulVivo(nomeGhoul); }

    private String[] estraiNomiGiocatori(String[][] giocatori)
    {
        return stream(giocatori).map(giocatore -> giocatore[0]).toList().toArray(new String[0]);
    }

    private void verificaVillaggio(String nome) { verificaControlloSensitiva(nome, VILLAGGIO); }

    private void verificaControlloSensitiva(String nome, EsitoControlloSensitiva esito)
    {
        assertThat(partita.controlloSensitiva(nome)).isEqualTo(esito);
    }

    private void verificaNonMistico(String nome) { assertThat(controlloMago(nome)).isEqualTo(NON_MISTICO); }

    private void attaccoNegromante(String nome) { partita.attaccoNegromante(nome); }

    private void verificaNumeroNotte(int numeroNotte) { verificaNumeroIntero(partita.getNumeroNotte(), numeroNotte); }

    private void gildata(String nome) { partita.gildata(nome); }

    private boolean isCrociataAvviata() { return partita.isCrociataAvviata(); }

    private void progenizzazioneNosferatu(String nome) { partita.progenizzazioneNosferatu(nome); }

    private void terminaNotte() { partita.terminaNotte(); }

    private void verificaNumeroIntero(int valore, int risultato) { assertThat(valore).isEqualTo(risultato); }

    private void verificaEliminati(String... nomi) { for(String nome : nomi) verificaEliminazione(nome); }

    private void segnalazioneBracconiere() { partita.segnalazioneBracconiere(); }

    private boolean isSegnalazioneBorgomastroAvvenuta() { return partita.isSegnalazioneBorgomastroAvvenuta(); }

    private void segnalazioneOratore(String nome) { partita.segnalazioneOratore(nome); }

    private void terminaBallottaggio() { partita.terminaBallottaggio(); }

    private void verificaNonEliminati(String... nomi) { for(String nome : nomi) verificaFalso(partita.isEliminato(nome)); }

    private void verificaControlloVeggente(String nome, Aura aura)
    {
        verificaAura(partita.controlloVeggente(nome), aura);
    }

    private void verificaNienteCantoBardo() { verificaFalso(getCantoBardo()); }

    private boolean getCantoBardo() { return partita.getCantoBardo(); }

    private void inizializzaPartita(String[][] giocatori) { partita = new Partita(giocatori); }

    private void incrementaVoti(String nome, int numeroVoti) { partita.incrementaVoti(nome, numeroVoti); }

    private void terminaVotazioni() { partita.terminaVotazioni(); }

    private void verificaAccusati(String... nomi) { for(String nome : nomi) verificaVero(isAccusato(nome)); }

    private void verificaNonAccusato(String nome) { verificaFalso(isAccusato(nome)); }

    private boolean isAccusato(String nome) { return partita.isAccusato(nome); }

    private void segnalazioneAngeloCustode(String nome) { partita.segnalazioneAngeloCustode(nome); }

    private void attaccoAssassino(String nome) { partita.attaccoAssassino(nome); }

    private void verificaEliminazione(String nome)
    {
        verificaVero(partita.isEliminato(nome));
        verificaFalso(isVivo(nome));
    }

    private boolean isVivo(String nome) { return partita.isVivo(nome); }

    private void verificaVero(boolean valore) { assertThat(valore).isTrue(); }

    private void verificaFalso(boolean valore) { assertThat(valore).isFalse(); }

    private void attaccoLupi(String nomeLupo, String nome) { partita.attaccoLupi(nomeLupo, nome); }

    private void segnalazioneInquisitore(String nome) { partita.segnalazioneInquisitore(nome); }

    private void verificaAura(Aura aura, Aura risultato) { assertThat(aura).isEqualTo(risultato); }

    private void verificaFallimentoPassaggioPosseduto(String nomePosseduto, String nomeNuovoPosseduto)
    {
        attaccoAssassino(nomePosseduto);
        assertThat(getFazione(nomeNuovoPosseduto)).isNotEqualTo(POSSEDUTO);
    }

    private Fazione getFazione(String nome) { return partita.getFazione(nome); }

}