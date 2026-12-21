package alessandro.stamera.wherewolfserver.classi.gestione_partita;

import alessandro.stamera.wherewolfserver.classi.attributi_ruolo.*;
import alessandro.stamera.wherewolfserver.classi.ruoli.*;
import alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche.Ruolo;
import alessandro.stamera.wherewolfserver.classi.ruoli.lupi.*;
import org.junit.jupiter.api.BeforeEach;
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
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoAttacco.*;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita.SCONFITTA;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita.VITTORIA;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.Fazione.*;
import static alessandro.stamera.wherewolfserver.classi.gestione_partita.Partita.FACTORY;
import static java.util.Arrays.stream;
import static org.assertj.core.api.Assertions.assertThat;

public final class TestGiocatoriVivi
{

    private GiocatoriVivi giocatori;

    @BeforeEach public void setUp() { giocatori = new GiocatoriVivi(); }

    @Test public void testBallottaggioPuro()
    {
        String[][] giocatori = new String[][] { { "Giulio", "Pazzo" }, { "Cesare", "Peccatore" }, { "Augusto", "Prete" } };
        inizializzaGiocatori(giocatori);
        int[] numeroVoti = new int[] { 2, 1 };
        for(int i = 0; i < numeroVoti.length; i++) incrementaVoti(giocatori[i][0], numeroVoti[i]);
        verificaAccusati(giocatori[1][0], giocatori[0][0]);
    }

    @Test public void testUnanimita()
    {
        String[][] giocatori = new String[][] { { "Annibale", "Guaritore" }, { "Rodolfo", "Assassino" } };
        inizializzaGiocatori(giocatori);
        int posizione = 0;
        incrementaVoti(giocatori[posizione][0], 3);
        verificaAccusati(giocatori[posizione][0]);
    }

    @Test public void testPareggioPrimoPosto()
    {
        String[][] soluzioni = new String[][] { { "Gabriella", "Capo branco" }, { "Ezio", "Giullare" }, { "Marta", "Prete" } };
        inizializzaGiocatori(soluzioni);
        for(String[] giocatore : soluzioni) incrementaVoti(giocatore[0], 1);
        verificaAccusati(soluzioni[1][0], soluzioni[0][0], soluzioni[2][0]);
    }

    @Test public void testPareggioSecondoPosto()
    {
        String[][] soluzioni = new String[][] { { "Aldo", "Pazzo" }, { "Giovanni", "Guaritore" }, { "Giacomo", "Leprecauno" } };
        inizializzaGiocatori(soluzioni);
        int[] numeroVoti = new int[]{ 2, 1, 1 };
        for(int i = 0; i < numeroVoti.length; i++) incrementaVoti(soluzioni[i][0], numeroVoti[i]);
        verificaAccusati(soluzioni[0][0], soluzioni[2][0], soluzioni[1][0]);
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
        String nomeAngelo = "Domenico", nomeAmato = "Pamela";
        inizializzaGiocatori(new String[][] { { nomeAngelo, "Angelo custode" }, { nomeAmato, nomeRuolo } });
        segnalazioneAngeloCustode(nomeAmato);
        incrementaVoti(nomeAmato, 3);
        verificaGiocatoreAccusato(getBallottaggio(), 0, nomeAngelo);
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
        String nomeAngeloCustode = "Michelle", nomeAmato = "Fiona";
        String[][] giocatori = new String[][] { { nomeAngeloCustode, "Angelo custode" }, { nomeAmato, nomeRuolo }, { "Biagio", "Ladra" } };
        inizializzaGiocatori(giocatori);
        segnalazioneAngeloCustode(nomeAmato);
        for(int i = 0; i < giocatori.length - 1; i++) incrementaVoti(giocatori[i][0], 2);
        verificaAccusati(nomeAngeloCustode);
    }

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
        String[][] giocatori = new String[][] { { "Cristian", nomeRuolo }, { "Carmine", "Assassino" } };
        inizializzaGiocatori(giocatori);
        verificaAttaccoAssassino(giocatori[0][0], esito);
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
        inizializzaGiocatori(giocatori);
        segnalazioneAngeloCustode(nomeAmato);
        protezioneStrega(nomeAngeloCustode);
        verificaAssassinioAmato(nomeAmato);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore",
            "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Spia", "Strega",
            "Templare", "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAttaccoAssassinoAmatoAngeloCustodeRomeo(String nomeRuolo)
    {
        String nomeAmato = "Cristian", nomeAngeloCustode = "Gabriele";
        String[][] giocatori = new String[][]
        {
            { nomeAmato, nomeRuolo }, { "Carmine", "Assassino" }, { nomeAngeloCustode, "Angelo custode" }, { "Paola", "Giulietta" }
        };
        inizializzaGiocatori(giocatori);
        segnalazioneAngeloCustode(nomeAmato);
        romeizzazione(nomeAngeloCustode);
        verificaAssassinioAmato(nomeAmato);
    }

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
            "Sensitiva, RIUSCITO", "Sidhe, RIUSCITO", "Spia, RIUSCITO", "Templare, RIUSCITO", "Traditore, RIUSCITO", "Vampiro, RIUSCITO",
            "Veggente, RIUSCITO", "Viaggiatore, RIUSCITO"
        }
    )
    public void testAttaccoAssassinoStregato(String nomeRuolo, EsitoAttacco esito)
    {
        String nomeVittima = "Cristian";
        String[][] giocatori = new String[][] { { nomeVittima, nomeRuolo }, { "Carmine", "Assassino" }, { "Agata", "Strega" } };
        inizializzaGiocatori(giocatori);
        protezioneStrega(nomeVittima);
        verificaAttaccoAssassino(nomeVittima, esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO", "Becchino, RIUSCITO", "Bocca di rosa, RIUSCITO",
            "Boia, RIUSCITO", "Borgomastro, RIUSCITO", "Bracconiere, RIUSCITO", "Cacciatore, RIUSCITO", "Cacciatore di vampiri, RIUSCITO",
            "Capo branco, RIUSCITO", "Capo gilda, RIUSCITO", "Cappuccetto rosso, RIUSCITO", "Contadino discendente dei lupi, RIUSCITO",
            "Contadino eroe, RIUSCITO", "Contadino mostro, MORTO", "Eremita, RIUSCITO", "Ghoul, RIUSCITO", "Giovane lupo, RIUSCITO",
            "Giulietta, GIULIETTA_BECCATA", "Giullare, RIUSCITO", "Goblin, RIUSCITO", "Guardia, RIUSCITO", "Guardia corrotta, RIUSCITO",
            "Guaritore, RIUSCITO", "Inquisitore, RIUSCITO", "Ladra, RIUSCITO", "Leprecauno, RIUSCITO", "Lupo del branco, RIUSCITO",
            "Lupo reietto, RIUSCITO", "Lupo solitario, RIUSCITO", "Mago, RIUSCITO", "Medium, RIUSCITO", "Megera, RIUSCITO", "Mercante, RIUSCITO",
            "Monaco, RIUSCITO", "Negromante, RIUSCITO", "Nonna, RIUSCITO", "Nosferatu, RIUSCITO", "Oratore, RIUSCITO", "Oste, RIUSCITO",
            "Pazzo, RIUSCITO", "Posseduto, RIUSCITO", "Prete, RIUSCITO", "Sensitiva, RIUSCITO", "Sidhe, RIUSCITO", "Spia, RIUSCITO",
            "Templare, RIUSCITO", "Traditore, RIUSCITO", "Vampiro, RIUSCITO", "Veggente, RIUSCITO", "Viaggiatore, RIUSCITO"
        }
    )
    public void testAttaccoAssassinoAmatoStregato(String nomeRuolo, EsitoAttacco esito)
    {
        String nomeVittima = "Cristian";
        String[][] giocatori = new String[][] { { nomeVittima, nomeRuolo }, { "Carmine", "Assassino" }, { "Agata", "Strega" } };
        inizializzaGiocatori(giocatori);
        protezioneStrega(nomeVittima);
        verificaAttaccoAssassino(nomeVittima, esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi",
            "Contadino eroe", "Contadino mostro", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Posseduto", "Prete", "Sensitiva", "Sidhe",
            "Spia", "Strega", "Templare", "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAttaccoAssassinoRomeo(String nomeRuolo)
    {
        String nomeRomeo = "Cristian";
        inizializzaGiocatori(new String[][] { { nomeRomeo, nomeRuolo }, { "Carmine", "Assassino" }, { "Giulia", "Giulietta" } });
        romeizzazione(nomeRomeo);
        verificaAttaccoAssassino(nomeRomeo, ROMEO_BECCATO);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore",
            "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Spia",
            "Strega", "Templare", "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAttaccoAssassinoAmato(String nomeRuolo)
    {
        String nomeRomeo = "Cristian";
        inizializzaGiocatori(new String[][] { { nomeRomeo, nomeRuolo }, { "Carmine", "Assassino" }, { "Giulia", "Angelo custode" } });
        segnalazioneAngeloCustode(nomeRomeo);
        verificaAssassinioAmato(nomeRomeo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe",
            "Spia", "Sensitiva", "Strega", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAttaccoAmatoAssassino(String nomeRuolo)
    {
        String nomeVittima = "Maddalena";
        inizializzaGiocatori(new String[][] { { "Enzo", "Angelo custode" }, { "Barbara", "Assassino" }, { nomeVittima, nomeRuolo } });
        verificaAssassinioAmato(nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino discendente dei lupi",
            "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore",
            "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia",
            "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testAttaccoAmatoRomeoAssassino(String nomeRuolo)
    {
        String nomeVittima = "Maddalena";
        inizializzaGiocatori(new String[][] { { "Enzo", "Angelo custode" }, { "Barbara", "Assassino" }, { nomeVittima, nomeRuolo } });
        romeizzazione(nomeVittima);
        verificaAssassinioAmato(nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto",
            "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAttaccoStregatoAssassino(String nomeRuolo)
    {
        String nomeVittima = "Maddalena";
        inizializzaGiocatori(new String[][] { { "Barbara", "Assassino" }, { nomeVittima, nomeRuolo }, { "Giuseppe", "Strega" } });
        protezioneStrega(nomeVittima);
        verificaAttaccoAssassino(nomeVittima, RIUSCITO);
    }

    @Test public void testAttaccoAssassinoGiuliettaStregata()
    {
        String nomeVittima = "Barbara";
        inizializzaGiocatori(new String[][] { { "Barbara", "Assassino" }, { nomeVittima, "Giulietta" }, { "Giuseppe", "Strega" } });
        protezioneStrega(nomeVittima);
        verificaAttaccoAssassino(nomeVittima, GIULIETTA_BECCATA);
    }

    @ParameterizedTest
    @CsvSource({ "Assassino", "Capo gilda", "Guardia corrotta", "Spia", "Ladra", "Bocca di rosa", "Borgomastro", "Mercante", "Oratore" })
    public void testAzzeramentoAzzeccagarbugli(String nomeRuolo)
    {
        String nome = "Rodolfo";
        aggiungiGiocatore(nome, nomeRuolo);
        segnalazioneAzzeccagarbugli(nome);
        incrementaVoti(nome, 4);
        assertThat(giocatori.getNumeroVoti(nome)).isZero();
        String nome2 = "Domenica";
        aggiungiGiocatore(nome2, "Guaritore");
        incrementaVoti(nome2, 3);
        verificaAccusati(nome2);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Bardo", "Becchino", "Boia", "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco",
            "Cappuccetto rosso", "Contadino eroe", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giulietta", "Giullare", "Goblin",
            "Guardia", "Guaritore", "Giovane lupo", "Inquisitore", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sensitiva",
            "Sidhe", "Templare"
        }
    )
    public void testSegnalazioneAzzeccagarbugliAmato(String nomeRuolo)
    {
        String nome = "Virginio", nomeAzzeccagarbugli = "Carmela", nomeAngelo = "Carmine";
        String[][] giocatori =
            new String[][] { { nomeAngelo, "Angelo custode" }, { nomeAzzeccagarbugli, "Azzeccagarbugli" }, { nome, nomeRuolo } };
        inizializzaGiocatori(giocatori);
        segnalazioneAngeloCustode(nome);
        this.giocatori.segnalazioneAzzeccagarbugli(nome);
        incrementaVoti(nomeAzzeccagarbugli, 4);
        verificaAccusati(nomeAzzeccagarbugli, nomeAngelo);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Bardo", "Becchino", "Boia", "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco",
            "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul",
            "Giulietta", "Giullare", "Goblin", "Guardia", "Guaritore", "Giovane lupo", "Inquisitore", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Monaco", "Negromante", "Nonna", "Nosferatu", "Pazzo", "Oste",
            "Peccatore", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Strega", "Templare", "Traditore", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testSegnalazioneAzzeccagarbugli(String nomeRuolo)
    {
        String nome = "Biagio", nomeVotato = "Herbert";
        inizializzaGiocatori(new String[][] { { "Francesco", "Azzeccagarbugli" }, { nome, nomeRuolo }, { nomeVotato, "Assassino" } });
        segnalazioneAzzeccagarbugli(nome);
        incrementaVoti(nomeVotato, 2);
        verificaAccusati(nome, nomeVotato);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin",
            "Guardia", "Guardia corrotta,", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva", "Templare"
        }
    )
    public void testRomeo(String nomeRuolo)
    {
        String nome = "Marco";
        inizializzaGiocatori(new String[][] { { "Alessandro", "Giulietta" }, { nome, nomeRuolo } });
        romeizzazione(nome);
        verificaVero(giocatori.isRomeo(nome));
        verificaVero(giocatori.isRomeoPresente());
        verificaStringa(giocatori.getNomeRomeo(), nome);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoLupiAngeloCustodeRomeizzato(String tipoLupo)
    {
        String nome = "Luca";
        inizializzaGiocatori(new String[][] { { nome, "Angelo custode" }, { "Paola", tipoLupo } });
        romeizzazione(nome);
        verificaRomeoBeccato(tipoLupo, nome);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoLupiAngeloCustodeStregato(String tipoLupo)
    {
        String nome = "Gregorio";
        inizializzaGiocatori(new String[][] { { nome, "Angelo custode" }, { "Giuliano", tipoLupo } });
        giocatori.protezioneStrega(nome);
        verificaVero(giocatori.isStregato(nome));
        verificaAttaccoGiocatoreStregato(tipoLupo, nome);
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
        inizializzaGiocatori(new String[][] { { nomeInquisitore, "Inquisitore" }, { nomeVittima, nomeRuolo } });
        segnalazioneInquisitore(nomeVittima);
        incrementaVoti(nomeInquisitore, 2);
        verificaAccusati(nomeInquisitore);
    }

    @ParameterizedTest
    @CsvSource({ "Goblin", "Guaritore", "Leprecauno", "Mago", "Medium", "Megera", "Sensitiva", "Sidhe", "Strega", "Veggente" })
    public void testSegnalazioneInquisitoreMisticoPresente(String nomeRuolo)
    {
        String nomeMistico = "Alberto";
        String[][] giocatori = new String[][] { { nomeMistico, nomeRuolo }, { "Tania", "Pazzo" }, { "Alessandro", "Inquisitore" } };
        inizializzaGiocatori(giocatori);
        segnalazioneInquisitore(nomeMistico);
        for(int i = 0; i < giocatori.length - 1; i++) incrementaVoti(giocatori[i][0], 2);
        verificaAccusati(nomeMistico, giocatori[1][0]);
    }

    @ParameterizedTest
    @CsvSource({ "Goblin", "Guaritore", "Leprecauno", "Mago", "Medium", "Megera", "Negromante", "Sensitiva", "Sidhe", "Strega", "Veggente" })
    public void testSegnalazioneInquisitoreMisticoAssenteAmato(String nomeRuolo)
    {
        String nomeMistico = "Irvano", nomeVittima = "Luca", nomeAngeloCustode = "Elena";
        String[][] giocatori =
            new String[][] { { nomeAngeloCustode, "Angelo custode" }, { nomeMistico, nomeRuolo }, { nomeVittima, "Inquisitore" } };
        inizializzaGiocatori(giocatori);
        segnalazioneInquisitore(nomeMistico);
        segnalazioneAngeloCustode(nomeMistico);
        incrementaVoti(nomeVittima, 2);
        verificaAccusati(nomeAngeloCustode, nomeVittima);
    }

    @ParameterizedTest
    @CsvSource({ "Goblin", "Guaritore", "Leprecauno", "Mago", "Medium", "Megera", "Negromante", "Sensitiva", "Sidhe", "Strega", "Veggente" })
    public void testSegnalazioneInquisitoreMisticoPresenteAmato(String nomeRuolo)
    {
        String nomeMistico = "Davide";
        String[][] giocatori = new String[][] { { "Antonio", "Angelo custode" }, { nomeMistico, nomeRuolo }, { "Matteo", "Inquisitore" } };
        inizializzaGiocatori(giocatori);
        segnalazioneInquisitore(nomeMistico);
        segnalazioneAngeloCustode(nomeMistico);
        for(int i = 1; i < giocatori.length; i++) incrementaVoti(giocatori[i][0], 2);
        verificaAccusati(giocatori[0][0], giocatori[2][0]);
    }

    @Test public void testAttaccoVampiroAngeloCustode()
    {
        String nomeAngelo = "Camilla", nomeVittima = "Edoardo";
        inizializzaGiocatori(new String[][] { { nomeAngelo, "Angelo custode" }, { nomeVittima, "Peccatore" } });
        segnalazioneAngeloCustode(nomeVittima);
        verificaAttaccoVampiro(nomeAngelo, RIUSCITO);
        verificaNonAmato(nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Templare" })
    public void testPossedutoAngeloCustode(String nomeRuolo)
    {
        String nomeAngeloCustode = "Marco", nomeAmato = "Giorgia";
        inizializzaGiocatori(new String[][] { { nomeAngeloCustode, "Angelo custode" }, { nomeAmato, nomeRuolo } });
        segnalazioneAngeloCustode(nomeAmato);
        verificaEsitoPassaggioPosseduto(nomeAngeloCustode, RIUSCITO);
        verificaVero(giocatori.isPosseduto(nomeAngeloCustode));
        verificaNonAmato(nomeAmato);
    }

    @Test public void testAttaccoAssassinoContadinoMostro()
    {
        String nome = "Matilde";
        inizializzaGiocatori(new String[][] { { nome, "Contadino mostro" }, { "Pino", "Assassino" } });
        verificaAttaccoAssassino(nome, MORTO);
    }

    @Test public void testAttaccoAssassinoContadinoMostroStregato()
    {
        String nome = "Matilde";
        inizializzaGiocatori(new String[][] { { nome, "Contadino mostro"}, { "Pino", "Assassino" }, { "Giulia", "Strega" } });
        protezioneStrega(nome);
        verificaAttaccoAssassino(nome, MORTO);
    }

    @Test public void testGuardia()
    {
        String[][] giocatori = new String[][] { { "Federico", "Altra guardia" }, { "Jacopo", "Assassino" } };
        inizializzaGiocatori(giocatori);
        verificaVero(isGuardia(giocatori[0][0]));
        verificaFalso(isGuardia(giocatori[1][0]));
    }

    @Test public void testCreaturaOmbra()
    {
        String[][] giocatori = new String[][]{ { "Luisa", "Prete" }, { "Matteo", "Nosferatu" } };
        inizializzaGiocatori(giocatori);
        verificaFalso(isCreaturaOmbra(giocatori[0][0]));
        verificaVero(isCreaturaOmbra(giocatori[1][0]));
    }

    @Test public void testContaGuardie()
    {
        inizializzaGiocatori(new String[][]{ { "Sara", "Guardia" }, { "Elisa", "Altra guardia" }, { "Mario", "Pazzo" } });
        verificaNumeroIntero(giocatori.getNumeroGuardie(), 2);
    }

    @Test public void testContaCreatureOmbra()
    {
        inizializzaGiocatori
        (
            new String[][]{ { "Ivan", "Lupo del branco" }, { "Giulia", "Giovane lupo" }, { "Beatrice", "Nosferatu" }, { "Mario", "Goblin" } }
        );
        verificaNumeroIntero(giocatori.getNumeroCreatureOmbra(), 3);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Azzeccagarbugli", "Bardo", "Borgomastro", "Becchino", "Bracconiere", "Cacciatore",
            "Cacciatore di vampiri", "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino normale", "Eremita", "Ghoul", "Giulietta",
            "Giullare", "Guardia", "Guaritore", "Inquisitore", "Ladra", "Mago", "Medium", "Mercante", "Monaco", "Nonna", "Oratore", "Oste",
            "Pazzo", "Prete", "Spia", "Strega", "Templare", "Traditore", "Veggente", "Viaggiatore"
        }
    )
    public void testAuraChiara(String nomeRuolo)
    {
        String nome = "Concetta";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaAuraBiancaVeggente(nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Azzeccagarbugli", "Bardo", "Borgomastro", "Becchino", "Bracconiere", "Cacciatore", "Cacciatore di vampiri",
            "Capo gilda", "Cappuccetto rosso", "Contadino eroe", "Contadino normale", "Eremita", "Ghoul", "Giulietta", "Giullare", "Guardia",
            "Guaritore", "Inquisitore", "Ladra", "Mago", "Medium", "Mercante", "Monaco", "Nonna", "Oratore", "Oste", "Pazzo", "Prete", "Spia",
            "Strega", "Templare", "Traditore", "Veggente", "Viaggiatore"
        }
    )
    public void testAuraChiaraAmato(String nomeRuolo)
    {
        String nome = "Concetta";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { "Mario", "Angelo custode" } });
        segnalazioneAngeloCustode(nome);
        verificaAuraBiancaVeggente(nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Assassino", "Bocca di rosa", "Boia", "Capo branco", "Contadino mostro", "Giovane lupo", "Guardia corrotta", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Megera", "Negromante", "Nosferatu", "Peccatore", "Posseduto", "Guardia corrotta"
        }
    )
    public void testAuraOscura(String nomeRuolo)
    {
        String nome = "Gervaso";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaAuraNeraControlloVeggente(nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Assassino", "Bocca di rosa", "Boia", "Capo branco", "Contadino mostro", "Giovane lupo", "Guardia corrotta", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Megera", "Negromante", "Nosferatu", "Peccatore", "Posseduto", "Guardia corrotta"
        }
    )
    public void testAuraOscuraAmato(String nomeRuolo)
    {
        String nome = "Gervaso";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { "Antonio", "Angelo custode" } });
        segnalazioneAngeloCustode(nome);
        verificaAuraNeraControlloVeggente(nome);
    }

    @Test public void testNumeroCriminali()
    {
        inizializzaGiocatori(new String[][] { { "Claudia", "Assassino" }, { "Pamela", "Capo gilda" } });
        verificaNumeroIntero(giocatori.getNumeroCriminali(), 2);
    }

    @Test public void testNegromantePresente()
    {
        String nome = "Giorgia";
        inizializzaGiocatori(new String[][] { { "Pino", "Capo branco" }, { nome, "Negromante" } });
        verificaVero(isNegromantePresente());
        verificaStringa(giocatori.getNomeNegromante(), nome);
    }

    @Test public void testNegromanteAssente()
    {
        inizializzaGiocatori(new String[][] { { "Salvatore", "Lupo del branco" }, { "Franca", "Mercante" } });
        verificaFalso(isNegromantePresente());
    }

    @Test public void testNumeroMistici()
    {
        inizializzaGiocatori(new String[][] { { "Tizio", "Guaritore" }, { "Caio", "Goblin" }, { "Sempronio", "Bocca di rosa" } });
        verificaNumeroIntero(giocatori.getNumeroMistici(), 2);
    }

    @Test public void testNumeroLupi()
    {
        inizializzaGiocatori(new String[][] { { "Aurora", "Lupo del branco" }, { "Elisa", "Lupo del branco" }, { "Mohamed", "Bracconiere" } });
        verificaNumeroIntero(giocatori.getNumeroLupiBranco(), 2);
    }

    @Test public void testBracconierePresente()
    {
        String nome = "Gianfranco";
        inizializzaGiocatori(new String[][] { { "Rosalba", "Bocca di rosa" }, { nome, "Bracconiere" } });
        verificaVero(isBracconierePresente());
        verificaStringa(giocatori.getNomeBracconiere(), nome);
    }

    @Test public void testBracconiereAssente()
    {
        aggiungiGiocatore("Franco", "Mercante");
        verificaFalso(isBracconierePresente());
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
        inizializzaGiocatori(new String[][] { { "Ciccio", "Bracconiere" }, { "Piera", tipoLupo }, { nomeVittima, nomeRuolo } });
        verificaPotereBracconiereNonUtilizzato();
        giocatori.utilizzaPotereBracconiere();
        verificaVero(isPotereBracconiereUtilizzato());
        verificaAttaccoLupiFallito(tipoLupo, nomeVittima);
        giocatori.riabilitaPotereBracconiere();
        verificaPotereBracconiereNonUtilizzato();
    }

    @Test public void testUtilizzoPotereBracconiere()
    {
        inizializzaGiocatori(new String[][] { { "Ciccio", "Bracconiere" }, { "Piera", "Lupo del branco" } });
        verificaPotereBracconiereNonUtilizzato();
        giocatori.utilizzaPotereBracconiere();
        verificaVero(isPotereBracconiereUtilizzato());
        giocatori.riabilitaPotereBracconiere();
        verificaPotereBracconiereNonUtilizzato();
    }

    @Test public void testLupoSolitarioAssente() { verificaFalso(giocatori.isLupoSolitarioPresente()); }

    @Test public void testLupoSolitarioPresente()
    {
        inizializzaGiocatori(new String[][] { { "Anna", "Guardia" }, { "Maurizio", "Lupo solitario" } });
        verificaVero(giocatori.isLupoSolitarioPresente());
    }

    @Test public void testCacciatoreProtettoLupoSolitario()
    {
        inizializzaGiocatori(new String[][] { { "Andrea", "Cacciatore" }, { "Piero", "Lupo solitario" } });
        verificaCacciatoreProtetto();
    }

    @Test public void testCacciatoreProtettoUnLupo()
    {
        inizializzaGiocatori(new String[][] { { "Elisa", "Cacciatore" }, { "Edoardo", "Lupo del branco" }, { "Franca", "Giullare" } });
        verificaCacciatoreProtetto();
    }

    @Test public void testCacciatoreUltimoLupoBranco()
    {
        String[][] giocatori =
            new String[][] { { "Giulia", "Capo branco" }, { "Federico", "Lupo solitario" }, { "Carmine", "Cacciatore" }, { "Luisa", "Prete" } };
        inizializzaGiocatori(giocatori);
        verificaCacciatoreProtetto();
    }

    @Test public void testCacciatoreNonProtetto()
    {
        inizializzaGiocatori(new String[][] { { "Cristian", "Cacciatore" }, { "Carmine", "Capo branco" }, { "Mario", "Lupo reietto" } });
        verificaFalso(isCacciatoreProtetto());
    }

    @Test public void testNumeroSenzaFazione()
    {
        inizializzaGiocatori(new String[][] { { "Raffaello", "Ghoul" }, { "Mattia", "Peccatore" }, { "Leonardo", "Pazzo" } });
        verificaNumeroIntero(giocatori.getNumeroSenzaFazione(), 2);
    }

    @Test public void testNomeCapoGilda()
    {
        String nome = "Barbara";
        inizializzaGiocatori(new String[][] { { nome, "Capo gilda" }, { "Alessandro", "Bocca di rosa" } });
        verificaStringa(giocatori.getNomeCapoGilda(), nome);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Giovane lupo", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testPerditaProtezioniCappuccettoRosso(String tipoLupo)
    {
        String nome = "Maria";
        inizializzaGiocatori(new String[][] { { nome, "Cappuccetto rosso" }, { "Giuseppe", tipoLupo } });
        giocatori.annullaProtezioniCappuccettoRosso();
        verificaAttaccoLupo(tipoLupo, nome, ULTIMO_LUPO_UCCIDE_CAPPUCCETTO_ROSSO);
    }

    @Test public void testNonnaPresente()
    {
        String nome = "Francesca";
        aggiungiGiocatore(nome, "Nonna");
        verificaVero(isNonnaPresente());
        verificaStringa(giocatori.getNomeNonna(), nome);
    }

    @Test public void testCappuccettoRossoPresente()
    {
        aggiungiGiocatore("Michela", "Cappuccetto rosso");
        verificaVero(isCappuccettoRossoPresente());
    }

    @Test public void testCappuccettoRossoAssente() { verificaFalso(isCappuccettoRossoPresente()); }

    @Test public void testPresenzaGuaritore()
    {
        String nome = "Giuseppina";
        aggiungiGiocatore(nome, "Guaritore");
        verificaVero(isGuaritorePresente());
        verificaStringa(giocatori.getNomeGuaritore(), nome);
        eliminaGiocatore(nome);
        verificaFalso(isGuaritorePresente());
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
    public void testControlloMago(String nomeRuolo, Misticismo misticismo)
    {
        String nome = "Mario";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaMisticismo(misticismo, nome);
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
            "Negromante, MISTICO", "Nonna, NON_MISTICO", "Nosferatu, NON_MISTICO", "Oratore, NON_MISTICO", "Oste, NON_MISTICO", "Pazzo, NON_MISTICO",
            "Peccatore, NON_MISTICO", "Posseduto, NON_MISTICO", "Prete, NON_MISTICO", "Sidhe, MISTICO", "Spia, NON_MISTICO", "Sensitiva, MISTICO",
            "Strega, MISTICO", "Templare, NON_MISTICO", "Traditore, NON_MISTICO", "Vampiro, NON_MISTICO", "Veggente, MISTICO",
            "Viaggiatore, NON_MISTICO"
        }
    )
    public void testControlloMagoAmato(String nomeRuolo, Misticismo misticismo)
    {
        String nome = "Mario";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { "Dario", "Angelo custode" } });
        segnalazioneAngeloCustode(nome);
        verificaMisticismo(misticismo, nome);
    }

    @Test public void testMagoAssente() { verificaFalso(isMagoPresente()); }

    @Test public void testMagoPresente()
    {
        String nome = "Merlino";
        aggiungiGiocatore(nome, "Mago");
        verificaVero(isMagoPresente());
        verificaStringa(giocatori.getNomeMago(), nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Angelo custode, RIUSCITO", "Assassino, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO",
            "Becchino, RIUSCITO", "Bocca di rosa, RIUSCITO", "Boia, RIUSCITO", "Borgomastro, RIUSCITO", "Bracconiere, RIUSCITO",
            "Cacciatore, RIUSCITO", "Cacciatore di vampiri, RIUSCITO", "Capo branco, RIUSCITO", "Capo gilda, RIUSCITO",
            "Cappuccetto rosso, RIUSCITO", "Contadino eroe, RIUSCITO", "Contadino discendente dei lupi, RIUSCITO", "Contadino mostro, MORTO",
            "Contadino normale, RIUSCITO", "Eremita, EREMITA_BECCATO", "Ghoul, RIUSCITO", "Giovane lupo, RIUSCITO", "Giulietta, RIUSCITO",
            "Giullare, RIUSCITO", "Goblin, RIUSCITO", "Guardia, RIUSCITO", "Guardia corrotta, RIUSCITO", "Guaritore, RIUSCITO",
            "Inquisitore, RIUSCITO", "Ladra, FALLITO", "Leprecauno, RIUSCITO", "Lupo del branco, RIUSCITO", "Lupo reietto, RIUSCITO",
            "Lupo solitario, RIUSCITO", "Mago, RIUSCITO", "Medium, RIUSCITO", "Megera, MEGERA_BECCATA", "Mercante, RIUSCITO", "Monaco, RIUSCITO",
            "Monaco, RIUSCITO", "Nonna, RIUSCITO", "Nonna, RIUSCITO", "Nosferatu, RIUSCITO", "Oratore, RIUSCITO", "Oste, RIUSCITO",
            "Pazzo, RIUSCITO", "Peccatore, RIUSCITO", "Posseduto, RIUSCITO", "Prete, RIUSCITO", "Sidhe, RIUSCITO", "Spia, RIUSCITO",
            "Strega, RIUSCITO", "Sensitiva, RIUSCITO", "Templare, RIUSCITO", "Traditore, RIUSCITO", "Vampiro, RIUSCITO", "Veggente, RIUSCITO",
            "Viaggiatore, RIUSCITO"
        }
    )
    public void testAttaccoNegromante(String nomeRuolo, EsitoAttacco esito)
    {
        String nome = "Mike";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { "Salvatore", "Negromante" } });
        verificaEsitoAttaccoNegromante(nome, esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino normale", "Ghoul", "Giovane lupo", "Giullare", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco",
            "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testFunzionamentoNegromanteControRomeo(String nomeRuolo)
    {
        String nome = "Mike";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { "Silvio", "Negromante" }, { "Romano", "Giulietta" } });
        romeizzazione(nome);
        verificaEsitoAttaccoNegromante(nome, ROMEO_BECCATO);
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
        aggiungiGiocatore(nome, nomeRuolo);
        assertThat(giocatori.controlloSensitiva(nome)).isEqualTo(esito);
    }

    @Test public void testSensitivaPresente()
    {
        String nome = "Mariangela";
        aggiungiGiocatore(nome, "Sensitiva");
        verificaVero(isSensitivaPresente());
        verificaStringa(giocatori.getNomeSensitiva(), nome);
    }

    @Test public void testSensitivaAssente() { verificaFalso(isSensitivaPresente()); }

    @Test public void testGhoulPresente()
    {
        String nome = "Tony";
        aggiungiGiocatore(nome, "Ghoul");
        verificaVero(isGhoul(nome));
        verificaVero(giocatori.isGhoulPresente());
        verificaStringa(giocatori.getNomeGhoul(), nome);
    }

    @Test public void testGhoulAssente()
    {
        String nome = "Margherita";
        aggiungiGiocatore(nome, "Cacciatore");
        verificaFalso(isGhoul(nome));
    }

    @Test public void testNosferatuPresente()
    {
        String nome = "Matilde";
        aggiungiGiocatore(nome, "Nosferatu");
        verificaVero(isNosferatu(nome));
        verificaStringa(giocatori.getNomeNosferatu(), nome);
    }

    @Test public void testLupoReiettoPresente()
    {
        aggiungiGiocatore("Giulia", "Lupo reietto");
        verificaVero(isLupoReiettoPresente());
    }

    @Test public void testLupoReiettoAssente() { verificaFalso(isLupoReiettoPresente()); }

    @Test public void testCapoBrancoPresente()
    {
        aggiungiGiocatore("Alessio", "Capo branco");
        verificaVero(isCapoBrancoPresente());
    }

    @Test public void testCapoBrancoAssente() { verificaFalso(isCapoBrancoPresente()); }

    @Test public void testLupoBrancoPresente()
    {
        aggiungiGiocatore("Morgana", "Lupo del branco");
        verificaVero(isLupoBrancoPresente());
    }

    @Test public void testLupoBrancoAssente() { verificaFalso(isLupoBrancoPresente()); }

    @Test public void testFazioneNosferatu()
    {
        String nome = "Gigio";
        aggiungiGiocatore(nome, "Nosferatu");
        verificaVero(isFazioneNosferatu(nome));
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
        aggiungiGiocatore(nome, nomeRuolo);
        verificaFalso(isFazioneNosferatu(nome));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore",
            "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Sensitiva", "Templare"
        }
    )
    public void testVampirizzazioneAngeloCustode(String nomeRuolo)
    {
        String nomeAngelo = "Milo", nomeAmato = "Tonio";
        inizializzaGiocatori(new String[][] { { nomeAmato, nomeRuolo }, { nomeAngelo, "Angelo custode" }, { "Lucio", "Vampiro" } });
        segnalazioneAngeloCustode(nomeAmato);
        verificaVero(isAmato(nomeAmato));
        verificaAttaccoVampiro(nomeAngelo, RIUSCITO);
        verificaNonAmato(nomeAmato);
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
        String nome = "Luca";
        inizializzaGiocatori(new String[][] { { "Paolo", "Vampiro" }, { nome, nomeRuolo } });
        verificaAttaccoVampiro(nome, esito);
        verificaFalso(isProgenieVampiro(nome));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Capo branco, MORTO", "Contadino mostro, MORTO", "Eremita, EREMITA_BECCATO", "Giovane lupo, MORTO", "Goblin, FALLITO",
            "Guaritore, FALLITO", "Leprecauno, FALLITO", "Lupo del branco, MORTO", "Lupo reietto, MORTO", "Lupo solitario, MORTO",
            "Mago, FALLITO", "Medium, FALLITO", "Megera, FALLITO", "Negromante, FALLITO", "Nosferatu, FALLITO", "Posseduto, TROVATO_POSSEDUTO",
            "Sidhe, FALLITO", "Strega, FALLITO", "Sensitiva, FALLITO"
        }
    )
    public void testVampirizzazioneConVampiroAmatoFallita(String nomeRuolo, EsitoAttacco esito)
    {
        String nomeVampiro = "Paolo", nome = "Luca";
        inizializzaGiocatori(new String[][] { { nomeVampiro, "Vampiro" }, { nome, nomeRuolo }, { "Biagio", "Angelo custode" } });
        segnalazioneAngeloCustode(nomeVampiro);
        verificaAttaccoVampiro(nome, esito);
        verificaFalso(isProgenieVampiro(nome));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Angelo custode, RIUSCITO", "Assassino, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO",
            "Becchino, RIUSCITO", "Bocca di rosa, RIUSCITO", "Boia, RIUSCITO", "Borgomastro, RIUSCITO", "Bracconiere, RIUSCITO",
            "Cacciatore, RIUSCITO", "Capo gilda, RIUSCITO", "Cappuccetto rosso, RIUSCITO", "Contadino eroe, RIUSCITO",
            "Contadino discendente dei lupi, RIUSCITO", "Contadino normale, RIUSCITO", "Ghoul, RIUSCITO", "Giullare, RIUSCITO",
            "Guardia, RIUSCITO", "Guardia corrotta, RIUSCITO", "Inquisitore, RIUSCITO", "Mercante, RIUSCITO", "Monaco, RIUSCITO",
            "Nonna, RIUSCITO", "Oratore, RIUSCITO", "Oste, RIUSCITO", "Pazzo, RIUSCITO", "Peccatore, RIUSCITO", "Prete, RIUSCITO",
            "Spia, RIUSCITO", "Templare, RIUSCITO", "Viaggiatore, RIUSCITO"
        }
    )
    public void testVampirizzazioneRiuscita(String nomeRuolo, EsitoAttacco esito)
    {
        String nome = "Luca";
        inizializzaGiocatori(new String[][] { { "Paolo", "Vampiro" }, { nome, nomeRuolo } });
        verificaAttaccoVampiro(nome, esito);
        verificaVero(isProgenieVampiro(nome));
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoVampiroContadinoLupizzato(String tipoLupo)
    {
        String nome = "Carlo";
        inizializzaGiocatori(new String[][] { { "Giovanni", tipoLupo }, { nome, "Contadino discendente dei lupi" }, { "Pino", "Vampiro" } });
        verificaAttaccoLupo(tipoLupo, nome, CONTADINO_LUPO_BECCATO);
        verificaAttaccoVampiro(nome, MORTO);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Guardia",
            "Goblin", "Guardia corrotta", "Guaritore", "Inquisitore", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto",
            "Prete", "Sensitiva", "Sidhe", "Spia", "Strega", "Templare", "Viaggiatore"
        }
    )
    public void testVampirizzazioneRomeoFallita(String nomeRuolo)
    {
        String nome = "Bruno";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { "Antonia", "Giulietta" }, { "Carlo", "Vampiro" } });
        romeizzazione(nome);
        verificaAttaccoVampiroFallito(nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Giulietta", "Ghoul", "Giovane lupo",
            "Giullare", "Guardia", "Goblin", "Guardia corrotta", "Guaritore", "Inquisitore", "Leprecauno", "Lupo del branco", "Lupo reietto",
            "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo",
            "Peccatore", "Posseduto", "Prete", "Sensitiva", "Sidhe", "Spia", "Templare", "Viaggiatore"
        }
    )
    public void testVampirizzazioneStregatoFallita(String nomeRuolo)
    {
        String nome = "Bruno";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { "Antonia", "Giulietta" }, { "Carlo", "Vampiro" } });
        protezioneStrega(nome);
        verificaAttaccoVampiroFallito(nome);
    }

    @Test public void testVampiroAssente() { verificaFalso(isVampiroPresente()); }

    @Test public void testVampiroPresente()
    {
        String nome = "Andrea";
        aggiungiGiocatore(nome, "Vampiro");
        verificaVero(isVampiroPresente());
        verificaStringa(giocatori.getNomeVampiro(), nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Ghoul", "Giovane lupo", "Giullare", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Mercante",
            "Monaco", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia", "Sensitiva", "Sensitiva",
            "Templare", "Vampiro"
        }
    )
    public void testMaledizione(String nomeRuolo)
    {
        String nome = "Mario";
        aggiungiGiocatore(nome, nomeRuolo);
        giocatori.maledizione(nome);
        verificaMaledetto(nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Guardia", "Guardia corrotta", "Inquisitore", "Ladra", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mercante",
            "Monaco", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia", "Templare", "Vampiro"
        }
    )
    public void testNonMistico(String nomeRuolo)
    {
        String nome = "Luigi";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaFalso(isMistico(nome));
    }

    @ParameterizedTest
    @CsvSource({ "Goblin", "Guaritore", "Leprecauno", "Mago", "Medium", "Megera", "Negromante", "Sensitiva", "Sidhe" })
    public void testMistico(String nomeRuolo)
    {
        String nome = "Salvatore";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaVero(isMistico(nome));
    }

    @ParameterizedTest @CsvSource({ "Guaritore", "Mago", "Medium", "Megera", "Sensitiva", "Strega" })
    public void testMisticiMaledetti(String nomeRuolo)
    {
        String nome = "Gianluigi";
        aggiungiGiocatore(nome, nomeRuolo);
        giocatori.maledizione(nome);
        verificaMaledetto(nome);
        giocatori.annullaMaledizione(nome);
        verificaFalso(isMaledetto(nome));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Guardia", "Guardia corrotta", "Inquisitore", "Ladra", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Megera",
            "Mercante", "Monaco", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia", "Templare",
            "Vampiro"
        }
    )
    public void testNoNegromante(String nomeRuolo)
    {
        String nome = "Claudia";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaFalso(isNegromante(nome));
    }

    @Test public void testNegromante()
    {
        String nome = "Massimiliano";
        aggiungiGiocatore(nome, "Negromante");
        verificaVero(isNegromante(nome));
        verificaStringa(giocatori.getNomeNegromante(), nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Guardia", "Guardia corrotta", "Inquisitore", "Ladra", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia",
            "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testNoStrega(String nomeRuolo)
    {
        String nome = "Claudia";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaFalso(isStrega(nome));
        verificaFalso(isStregaPresente());
    }

    @Test public void testStregaPresente()
    {
        String nome = "Antonio";
        aggiungiGiocatore(nome, "Strega");
        verificaVero(isStrega(nome));
        verificaVero(isStregaPresente());
        verificaStringa(giocatori.getNomeStrega(), nome);
    }

    @Test public void testMaledizioneMegeraNonRomeizzata()
    {
        String nome = "Elisa";
        String[][] giocatori = new String[][] { { nome, "Megera" }, { "Alemanno", "Negromante" } };
        inizializzaGiocatori(giocatori);
        this.giocatori.attaccoNegromante(nome);
        for(String[] giocatore : giocatori) verificaMaledetto(giocatore[0]);
    }

    @Test public void testVampiroAmatoNonPresente() { verificaVampiroNonAmato(); }

    @Test public void testVampiroNonAmato()
    {
        aggiungiGiocatore("Andrea", "Vampiro");
        verificaVampiroNonAmato();
    }

    @Test public void testVampiroAmatoRiuscito()
    {
        String nomeVampiro = "Antonello";
        inizializzaGiocatori(new String[][] { { "Claudio", "Angelo custode" }, { nomeVampiro, "Vampiro" } });
        segnalazioneAngeloCustode(nomeVampiro);
        verificaVero(isVampiroAmato());
    }

    @Test public void testCacciatoreDiVampiriAssente() { verificaFalso(isCacciatoreDiVampiriPresente()); }

    @Test public void testCacciatoreDiVampiriPresente()
    {
        String nome = "Rubio";
        aggiungiGiocatore(nome, "Cacciatore di vampiri");
        verificaVero(isCacciatoreDiVampiriPresente());
        verificaStringa(giocatori.getNomeCacciatoreDiVampiri(), nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro", "Bracconiere",
            "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore",
            "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testAmatoAssente(String nomeRuolo)
    {
        String nome = "Piero";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaNonAmato(nome);
        verificaAmatoAssente();
    }

    @Test public void testAmatoNonPresente()
    {
        verificaAmatoAssente();
        verificaNonAmato("Andrea");
    }

    @Test public void testAttaccoCapoBrancoNonna()
    {
        String tipoLupo = "Capo branco", nomeVittima = "Federica";
        inizializzaGiocatori(new String[][] { { "Ciro", tipoLupo }, { nomeVittima, "Nonna" } });
        verificaAttaccoLupo(tipoLupo, nomeVittima, NONNA_BECCATA);
    }

    @Test public void testNonnaCapoBranco()
    {
        String nomeNonna = "Raffaele", nomeLupo = "Gabriele";
        inizializzaGiocatori(new String[][] { { nomeNonna, "Nonna" }, { nomeLupo, "Capo branco" } });
        giocatori.assorbiRuolo(nomeNonna, "Gabriele");
        verificaVero(giocatori.isCapoBranco(nomeNonna));
    }

    @Test public void testNonnaLupoBranco()
    {
        String nomeNonna = "Raffaele", nomeLupo = "Gabriele";
        inizializzaGiocatori(new String[][] { { nomeNonna, "Nonna" }, { nomeLupo, "Lupo del branco" } });
        giocatori.assorbiRuolo(nomeNonna, "Gabriele");
        verificaVero(giocatori.isLupoBranco(nomeNonna));
    }

    @Test public void testMorteVampiroAmato()
    {
        String nomeVampiro = "Max", nomeVittima = "Daniele";
        String[][] giocatori =
            new String[][] { { nomeVampiro, "Vampiro" }, { "Nicolò", "Angelo custode" }, { nomeVittima, "Cacciatore di vampiri" } };
        inizializzaGiocatori(giocatori);
        segnalazioneAngeloCustode(nomeVampiro);
        verificaAttaccoVampiro(nomeVittima, ANGELO_CUSTODE_MORTO);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino eroe",
            "Contadino discendente dei lupi", "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta",
            "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco",
            "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Oratore", "Oste",
            "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testNosferatuAssente(String nomeRuolo)
    {
        String nome = "Antonio";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaFalso(giocatori.isNosferatu(nome));
    }

    @Test public void testAttaccoVampiroCacciatoreConGhoul()
    {
        String nomeVittima = "Baggio";
        inizializzaGiocatori(new String[][] { { "Schillaci", "Vampiro" }, { "Ferrara", "Ghoul" }, { nomeVittima, "Cacciatore di vampiri" } });
        verificaMorteGhoul(nomeVittima);
    }

    @Test public void testAttaccoVampiroControCacciatoreConGhoulAmato()
    {
        String nomeGhoul = "Ferrara", nomeVittima = "Baggio";
        inizializzaGiocatori(new String[][] { { "Schillaci", "Vampiro" }, { nomeGhoul, "Ghoul" }, { nomeVittima, "Cacciatore di vampiri" } });
        segnalazioneAngeloCustode(nomeGhoul);
        verificaMorteGhoul(nomeVittima);
    }

    @ParameterizedTest
    @CsvSource({ "Capo branco, LUPO_BRANCO", "Lupo del branco, LUPO_BRANCO", "Lupo reietto, LUPO_BRANCO", "Lupo solitario, LUPO_SOLITARIO" })
    public void testAttaccoLupiContadinoDiscendente(String tipoLupo, Fazione fazione)
    {
        String nomeContadino = "Mariangela";
        String[][] giocatori = new String[][] { { nomeContadino, "Contadino discendente dei lupi" }, { "Piera", tipoLupo } };
        inizializzaGiocatori(giocatori);
        verificaLupizzazioneContadino(tipoLupo, fazione, nomeContadino);
    }

    @ParameterizedTest
    @CsvSource({ "Capo branco, LUPO_BRANCO", "Lupo del branco, LUPO_BRANCO", "Lupo reietto, LUPO_BRANCO", "Lupo solitario, LUPO_SOLITARIO" })
    public void testAttaccoLupiContadinoDiscendenteAmato(String tipoLupo, Fazione fazione)
    {
        String nomeContadino = "Mariangela";
        String[][] giocatori =
            new String[][] { { nomeContadino, "Contadino discendente dei lupi" }, { "Piera", tipoLupo }, { "Sofia", "Angelo custode" } };
        inizializzaGiocatori(giocatori);
        segnalazioneAngeloCustode(nomeContadino);
        verificaLupizzazioneContadino(tipoLupo, fazione, nomeContadino);
    }

    @ParameterizedTest @MethodSource("getEsempioCombinazioniAmato")
    public void testAttaccoLupiAmato(String tipoLupo, String nomeRuolo)
    {
        String nomeAmato = "Lino";
        inizializzaGiocatori(new String[][] { { "Elia", "Angelo custode" }, { "Alice", tipoLupo }, { nomeAmato, nomeRuolo } });
        verificaAttaccoLupiAmato(tipoLupo, nomeAmato, ANGELO_CUSTODE_MORTO);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testSuicidioLupoAmato(String tipoLupo)
    {
        String nomeAmato = "Alice";
        inizializzaGiocatori(new String[][] { { "Elia", "Angelo custode" }, { nomeAmato, tipoLupo } });
        verificaAttaccoAngelo(tipoLupo, nomeAmato);
    }

    @ParameterizedTest @MethodSource("getEsempioCombinazioni")
    public void testAttaccoLupiAmatoAngeloCustodeRomeo(String tipoLupo, String nomeRuolo)
    {
        String nomeAngelo = "Elia", nomeAmato = "Lino";
        String[][] giocatori =
            new String[][] { { nomeAngelo, "Angelo custode" }, { "Alice", tipoLupo }, { nomeAmato, nomeRuolo }, { "Giuila", "Giulietta" } };
        inizializzaGiocatori(giocatori);
        romeizzazione(nomeAngelo);
        verificaAttaccoAngelo(tipoLupo, nomeAmato);
    }

    @ParameterizedTest @MethodSource("getEsempioCombinazioni")
    public void testAttaccoLupiAmatoAngeloCustodeStregato(String tipoLupo, String nomeRuolo)
    {
        String nomeAngelo = "Elia", nomeAmato = "Lino";
        String[][] giocatori =
            new String[][] { { nomeAngelo, "Angelo custode" }, { "Alice", tipoLupo }, { nomeAmato, nomeRuolo }, { "Giuila", "Giulietta" } };
        inizializzaGiocatori(giocatori);
        protezioneStrega(nomeAngelo);
        verificaAttaccoAngelo(tipoLupo, nomeAmato);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Giovane lupo", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testLupoAmato(String tipoLupo)
    {
        String nomeAmato = "Giancarlo";
        aggiungiGiocatore(nomeAmato, tipoLupo);
        verificaAmato(nomeAmato);
    }

    @Test public void testRomeizzazioneAngeloCustode()
    {
        String nomeRomeo = "Piero";
        inizializzaGiocatori(new String[][] { { nomeRomeo, "Angelo custode" }, { "Alberto", "Giulietta" } });
        romeizzazione(nomeRomeo);
        verificaVero(giocatori.isRomeo(nomeRomeo));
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
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { nomeInquisitore, "Inquisitore" }, { "Stefano", "Guaritore" } });
        segnalazioneInquisitore(nome);
        incrementaVoti(nome, 1);
        incrementaVoti(nomeInquisitore, 1);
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
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { nomeInquisitore, "Inquisitore" }, { nomeVittima, "Guaritore" } });
        segnalazioneInquisitore(nome);
        incrementaVoti(nomeInquisitore, 2);
        incrementaVoti(nomeVittima, 2);
        verificaAccusati(nomeInquisitore, nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Cacciatore di vampiri", "Capo branco", "Capo gilda", "Cappuccetto rosso",
            "Contadino eroe", "Contadino discendente dei lupi", "Contadino normale", "Ghoul", "Giovane lupo", "Giullare", "Guardia",
            "Guardia corrotta", "Guaritore", "Inquisitore", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Spia", "Strega",
            "Sensitiva", "Templare", "Vampiro"
        }
    )
    public void testAnnullamentoMaledizione(String nomeRuolo)
    {
        String nome = "Ermenegildo";
        aggiungiGiocatore(nome, nomeRuolo);
        giocatori.maledizione(nome);
        verificaMaledetto(nome);
        giocatori.annullaMaledizione(nome);
        verificaFalso(isMaledetto(nome));
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRosso()
    {
        String tipoLupo = "Lupo solitario", nomeVittima = "Beatrice";
        inizializzaGiocatori(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo } });
        verificaAttaccoLupo(tipoLupo, nomeVittima, ULTIMO_LUPO_UCCIDE_CAPPUCCETTO_ROSSO);
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRossoAmatoSenzaAngeloCustode()
    {
        String nomeVittima = "Leonardo", tipoLupo = "Lupo solitario", nomeAngelo = "Gianni";
        inizializzaGiocatori(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { nomeAngelo, "Angelo custode" } });
        segnalazioneAngeloCustode(nomeVittima);
        eliminaGiocatore(nomeAngelo);
        verificaAttaccoLupo(tipoLupo, nomeVittima, ULTIMO_LUPO_UCCIDE_CAPPUCCETTO_ROSSO);
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRossoAmatoConAngeloCustode()
    {
        String nomeVittima = "Leonardo", tipoLupo = "Lupo solitario", nomeAngelo = "Gianni";
        inizializzaGiocatori(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { nomeAngelo, "Angelo custode" } });
        segnalazioneAngeloCustode(nomeVittima);
        verificaAttaccoLupo(tipoLupo, nomeVittima, ULTIMO_LUPO_SVEGLIA_CAPPUCCETTO_ROSSO);
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRossoStregato()
    {
        String nomeVittima = "Leonardo", tipoLupo = "Lupo solitario", nomeStrega = "Gianni";
        inizializzaGiocatori(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { nomeStrega, "Giulietta" } });
        protezioneStrega(nomeVittima);
        verificaAttaccoLupo(tipoLupo, nomeVittima, ULTIMO_LUPO_SVEGLIA_CAPPUCCETTO_ROSSO);
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRossoRomeo()
    {
        String nomeVittima = "Leonardo", tipoLupo = "Lupo solitario", nomeGiulietta = "Gianni";
        inizializzaGiocatori(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { nomeGiulietta, "Giulietta" } });
        romeizzazione(nomeVittima);
        verificaAttaccoLupo(tipoLupo, nomeVittima, ULTIMO_LUPO_SVEGLIA_CAPPUCCETTO_ROSSO);
    }

    @Test public void testAttaccoLupoSolitarioCappuccettoRossoNonna()
    {
        String tipoLupo = "Lupo solitario", nomeVittima = "Beatrice";
        inizializzaGiocatori(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { "Virgilio", "Nonna" } });
        verificaAttaccoLupo(tipoLupo, nomeVittima, ULTIMO_LUPO_SVEGLIA_CAPPUCCETTO_ROSSO);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoUltimoLupoCappuccettoRosso(String tipoLupo)
    {
        String nomeVittima = "Beatrice";
        inizializzaGiocatori(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { "Virgilio", "Nonna" } });
        verificaAttaccoLupo(tipoLupo, nomeVittima, ULTIMO_LUPO_SVEGLIA_CAPPUCCETTO_ROSSO);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoUltimoLupoCappuccettoRossoSenzaNonna(String tipoLupo)
    {
        String nomeVittima = "Beatrice";
        inizializzaGiocatori(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo } });
        verificaAttaccoLupo(tipoLupo, nomeVittima, ULTIMO_LUPO_UCCIDE_CAPPUCCETTO_ROSSO);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoUltimoLupoCappuccettoRossoAmato(String tipoLupo)
    {
        String nomeVittima = "Beatrice";
        String[][] giocatori =
            new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { "Virgilio", "Nonna" }, { "Adele", "Angelo custode" } };
        inizializzaGiocatori(giocatori);
        segnalazioneAngeloCustode(nomeVittima);
        verificaAttaccoLupo(tipoLupo, nomeVittima, ULTIMO_LUPO_SVEGLIA_CAPPUCCETTO_ROSSO);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoUltimoLupoCappuccettoRossoAmatoSenzaNonna(String tipoLupo)
    {
        String nomeVittima = "Beatrice";
        inizializzaGiocatori(new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Dante", tipoLupo }, { "Adele", "Angelo custode" } });
        segnalazioneAngeloCustode(nomeVittima);
        verificaAttaccoLupo(tipoLupo, nomeVittima, ULTIMO_LUPO_SVEGLIA_CAPPUCCETTO_ROSSO);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testGildataContadinoLupizzato(String tipoLupo)
    {
        String nome = "Carlo";
        inizializzaGiocatori(new String[][] { { "Giovanni", tipoLupo }, { nome, "Contadino discendente dei lupi" }, { "Pino", "Capo gilda" } });
        verificaAttaccoLupo(tipoLupo, nome, CONTADINO_LUPO_BECCATO);
        verificaMortePostGildata(nome);
    }

    @Test public void testCriminalizzazioneBecchino()
    {
        String nomeVittima = "Giulia";
        inizializzaGiocatori(new String[][] { { nomeVittima, "Becchino" }, { "Tania", "Capo gilda" } });
        riconosciNegromante();
        verificaEsitoGildata(nomeVittima, FALLITO);
    }

    @Test public void testPassaPossedutoPrete()
    {
        String nome = "Lorella";
        inizializzaGiocatori(new String[][] { { nome, "Prete" }, { "Ale", "Posseduto" } });
        verificaEsitoPassaggioPosseduto(nome, PRETE_BECCATO);
    }

    @Test public void testCacciatoreAssente() { verificaFalso(isCacciatorePresente()); }

    @Test public void testCacciatorePresente()
    {
        String nome = "Giancarlo";
        aggiungiGiocatore(nome, "Cacciatore");
        verificaVero(isCacciatorePresente());
        verificaStringa(giocatori.getNomeCacciatore(), nome);
    }

    @Test public void testNonnaAssente() { verificaFalso(isNonnaPresente()); }

    @Test public void testIsEremita()
    {
        String nome = "Massimo";
        aggiungiGiocatore(nome, "Eremita");
        verificaVero(isEremita(nome));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Contadino normale", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore",
            "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sensitiva", "Sidhe",
            "Spia", "Strega", "Templare", "Vampiro"
        }
    )
    public void testNoEremita(String nomeRuolo)
    {
        String nome = "Giancarlo";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaNonEremita(nome);
    }

    @Test public void testEremitaAssente() { verificaNonEremita("Elia"); }

    @Test public void testIsCacciatore()
    {
        String nome = "Massimo";
        aggiungiGiocatore(nome, "Cacciatore");
        verificaVero(isCacciatore(nome));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sensitiva",
            "Sidhe", "Spia", "Strega", "Templare", "Vampiro"
        }
    )
    public void testNoCacciatore(String nomeRuolo)
    {
        String nome = "Giancarlo";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaFalso(isCacciatore(nome));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sensitiva",
            "Sidhe", "Spia", "Strega", "Templare"
        }
    )
    public void testNoVampiro(String nomeRuolo)
    {
        String nome = "Marilina";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaFalso(isVampiro(nome));
    }

    @Test public void testVampiro()
    {
        String nome = "Simona";
        aggiungiGiocatore(nome, "Vampiro");
        verificaVero(isVampiro(nome));
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto" })
    public void attaccoLupiCacciatoreRiuscito(String tipoLupo)
    {
        String nomeVittima = "Giacomo";
        inizializzaGiocatori(new String[][] { { "Aldo", tipoLupo }, { "Giovanni", "Giovane lupo" }, { nomeVittima, "Cacciatore" } });
        verificaAttaccoLupoRiuscito(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto" })
    public void attaccoLupiCacciatoreFallito(String tipoLupo)
    {
        String nomeVittima = "Tom";
        inizializzaGiocatori(new String[][] { { "Andrew", tipoLupo }, { nomeVittima, "Cacciatore" } });
        verificaAttaccoLupiFallito(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sensitiva",
            "Sidhe", "Spia", "Strega", "Templare", "Vampiro"
        }
    )
    public void testNoLupoExNonna(String nomeRuolo)
     {
         String nome = "Federico";
         aggiungiGiocatore(nome, nomeRuolo);
         verificaFalso(giocatori.isLupoExNonna(nome));
     }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testLupoExNonna(String tipoLupo)
    {
        String nomeNonna = "Francesca", nomeLupo = "Pino";
        inizializzaGiocatori(new String[][] { { nomeNonna, "Nonna" }, { nomeLupo, tipoLupo } });
        verificaAttaccoLupo(tipoLupo, nomeNonna, NONNA_BECCATA);
        verificaVero(giocatori.isLupoExNonna(nomeNonna));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Angelo custode, RIUSCITO", "Assassino, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO",
            "Becchino, RIUSCITO", "Cacciatore, RIUSCITO", "Cappuccetto rosso, ULTIMO_LUPO_UCCIDE_CAPPUCCETTO_ROSSO",
            "Giulietta, GIULIETTA_BECCATA", "Lupo del branco, RIUSCITO", "Lupo reietto, FALLITO", "Lupo solitario, FALLITO",
            "Traditore, TRADITORE_BECCATO"
        }
    )
    public void testAttaccoCapoBranco(String nomeRuolo, EsitoAttacco esito)
    {
        String tipoLupo = "Capo branco", nomeVittima = "Damiano";
        inizializzaGiocatori(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo }, { "Carluccio", "Giovane lupo"} });
        verificaAttaccoLupo(tipoLupo, nomeVittima, esito);
    }

    @Test public void testAttaccoCapoBrancoGiovaneLupo()
    {
        String tipoLupo = "Capo branco", nomeVittima = "Damiano";
        inizializzaGiocatori(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, "Giovane lupo"} });
        verificaAttaccoLupoRiuscito(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testSuicidioLupo(String tipoLupo)
    {
        String nomeVittima = "Antonio";
        inizializzaGiocatori(new String[][] { { nomeVittima, tipoLupo }, { "Damiano", "Cacciatore" }, { "Carluccio", "Giovane lupo"} });
        verificaAttaccoLupoRiuscito(tipoLupo, nomeVittima);
    }

    @Test public void testAttaccoGiovaneLupoRomeoCapoBranco()
    {
        String tipoLupo = "Capo branco", nomeVittima = "Damiano";
        inizializzaGiocatori(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, "Giovane lupo"} });
        romeizzazione(nomeVittima);
        verificaRomeoBeccato(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testSuicidioLupoRomeo(String tipoLupo)
    {
        String nomeVittima = "Antonio";
        inizializzaGiocatori(new String[][] { { nomeVittima, tipoLupo }, { "Damiano", "Cacciatore" }, { "Carluccio", "Giulietta"} });
        romeizzazione(nomeVittima);
        verificaRomeoBeccato(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testSuicidioLupoAmatoRomeo(String tipoLupo)
    {
        String nomeVittima = "Antonio";
        inizializzaGiocatori(new String[][] { { nomeVittima, tipoLupo }, { "Damiano", "Angelo custode" }, { "Carluccio", "Giulietta"} });
        segnalazioneAngeloCustode(nomeVittima);
        romeizzazione(nomeVittima);
        verificaRomeoBeccato(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testSuicidioLupoRomeoGiuliettaAmato(String tipoLupo)
    {
        String nomeVittima = "Antonio", nomeGiulietta = "Carluccio";
        inizializzaGiocatori(new String[][] { { nomeVittima, tipoLupo }, { "Damiano", "Angelo custode" }, { nomeGiulietta, "Giulietta"} });
        segnalazioneAngeloCustode(nomeGiulietta);
        romeizzazione(nomeVittima);
        verificaRomeoBeccato(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @MethodSource("getEsempioCombinazioni")
    public void testAttaccoLupiStregato(String tipoLupo, String nomeRuolo)
    {
        String nomeVittima = "Damiano";
        inizializzaGiocatori(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo }, { "Carluccio", "Strega"} });
        protezioneStrega(nomeVittima);
        verificaAttaccoGiocatoreStregato(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @MethodSource("getEsempioCombinazioni")
    public void testAttaccoLupiRomeo(String tipoLupo, String nomeRuolo)
    {
        String nomeVittima = "Damiano";
        inizializzaGiocatori(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo }, { "Carluccio", "Giulietta" } });
        romeizzazione(nomeVittima);
        verificaRomeoBeccato(tipoLupo, nomeVittima);
    }

    @Test public void testAttaccoGiovaneLupoStregatoCapoBranco()
    {
        String tipoLupo = "Capo branco", nomeVittima = "Damiano";
        inizializzaGiocatori(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, "Giovane lupo" } });
        protezioneStrega(nomeVittima);
        verificaAttaccoGiocatoreStregato(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testSuicidioLupoStregato(String tipoLupo)
    {
        String nomeVittima = "Antonio";
        inizializzaGiocatori(new String[][] { { nomeVittima, tipoLupo }, { "Damiano", "Cacciatore" }, { "Carluccio", "Strega"} });
        protezioneStrega(nomeVittima);
        verificaAttaccoGiocatoreStregato(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Angelo custode, RIUSCITO", "Assassino, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO",
            "Becchino, RIUSCITO", "Bocca di rosa, RIUSCITO", "Boia, RIUSCITO", "Borgomastro, RIUSCITO", "Bracconiere, RIUSCITO",
            "Cacciatore di vampiri, RIUSCITO", "Capo gilda, RIUSCITO", "Contadino eroe, MORTO",
            "Contadino discendente dei lupi, CONTADINO_LUPO_BECCATO", "Contadino mostro, MORTO", "Contadino normale, RIUSCITO",
            "Eremita, EREMITA_BECCATO", "Ghoul, RIUSCITO", "Giovane lupo, RIUSCITO", "Giulietta, GIULIETTA_BECCATA", "Giullare, RIUSCITO",
            "Goblin, RIUSCITO", "Guardia, RIUSCITO", "Guardia corrotta, RIUSCITO", "Guaritore, RIUSCITO", "Inquisitore, RIUSCITO",
            "Ladra, LADRA_BECCATA", "Leprecauno, RIUSCITO", "Lupo reietto, FALLITO", "Lupo solitario, FALLITO", "Mago, RIUSCITO",
            "Medium, RIUSCITO", "Medium, RIUSCITO", "Megera, RIUSCITO", "Mercante, RIUSCITO", "Monaco, RIUSCITO", "Negromante, RIUSCITO",
            "Nosferatu, RIUSCITO", "Oratore, RIUSCITO", "Oste, RIUSCITO", "Pazzo, RIUSCITO", "Peccatore, RIUSCITO",
            "Posseduto, TROVATO_POSSEDUTO", "Prete, RIUSCITO", "Sidhe, RIUSCITO", "Spia, RIUSCITO", "Strega, RIUSCITO", "Sensitiva, RIUSCITO",
            "Templare, RIUSCITO", "Traditore, TRADITORE_BECCATO", "Vampiro, RIUSCITO", "Veggente, RIUSCITO", "Viaggiatore, RIUSCITO"
        }
    )
    public void testAttaccoLupoBranco(String nomeRuolo, EsitoAttacco esito)
    {
        String tipoLupo = "Lupo del branco", nomeVittima = "Damiano";
        inizializzaGiocatori(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo } });
        verificaAttaccoLupo(tipoLupo, nomeVittima, esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Angelo custode, RIUSCITO", "Assassino, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO",
            "Becchino, RIUSCITO", "Bocca di rosa, RIUSCITO", "Boia, RIUSCITO", "Borgomastro, RIUSCITO", "Bracconiere, RIUSCITO",
            "Cacciatore di vampiri, RIUSCITO", "Capo gilda, RIUSCITO", "Contadino eroe, MORTO",
            "Contadino discendente dei lupi, CONTADINO_LUPO_BECCATO", "Contadino mostro, MORTO", "Contadino normale, RIUSCITO",
            "Eremita, EREMITA_BECCATO", "Ghoul, RIUSCITO", "Giovane lupo, RIUSCITO", "Giulietta, GIULIETTA_BECCATA", "Giullare, RIUSCITO",
            "Goblin, RIUSCITO", "Guardia, RIUSCITO", "Guardia corrotta, RIUSCITO", "Guaritore, RIUSCITO", "Inquisitore, RIUSCITO",
            "Leprecauno, RIUSCITO", "Lupo solitario, FALLITO", "Mago, RIUSCITO", "Medium, RIUSCITO", "Medium, RIUSCITO", "Megera, RIUSCITO",
            "Mercante, RIUSCITO", "Monaco, RIUSCITO", "Negromante, RIUSCITO", "Nosferatu, RIUSCITO", "Oratore, RIUSCITO", "Oste, RIUSCITO",
            "Pazzo, RIUSCITO", "Peccatore, RIUSCITO", "Posseduto, TROVATO_POSSEDUTO", "Prete, RIUSCITO", "Sidhe, RIUSCITO", "Spia, RIUSCITO",
            "Strega, RIUSCITO", "Sensitiva, RIUSCITO", "Templare, RIUSCITO", "Traditore, TRADITORE_BECCATO", "Vampiro, RIUSCITO",
            "Veggente, RIUSCITO", "Viaggiatore, RIUSCITO"
        }
    )
    public void testAttaccoLupoReietto(String nomeRuolo, EsitoAttacco esito)
    {
        String tipoLupo = "Lupo reietto", nomeVittima = "Damiano";
        inizializzaGiocatori(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo } });
        verificaAttaccoLupo(tipoLupo, nomeVittima, esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, RIUSCITO", "Angelo custode, RIUSCITO", "Assassino, RIUSCITO", "Azzeccagarbugli, RIUSCITO", "Bardo, RIUSCITO",
            "Becchino, RIUSCITO", "Bocca di rosa, RIUSCITO", "Boia, RIUSCITO", "Borgomastro, RIUSCITO", "Bracconiere, RIUSCITO",
            "Cacciatore di vampiri, RIUSCITO", "Capo gilda, RIUSCITO", "Contadino eroe, MORTO",
            "Contadino discendente dei lupi, CONTADINO_LUPO_BECCATO", "Contadino mostro, MORTO", "Contadino normale, RIUSCITO",
            "Eremita, EREMITA_BECCATO", "Ghoul, RIUSCITO", "Giovane lupo, RIUSCITO", "Giulietta, GIULIETTA_BECCATA", "Giullare, RIUSCITO",
            "Goblin, RIUSCITO", "Guardia, RIUSCITO", "Guardia corrotta, RIUSCITO", "Guaritore, RIUSCITO", "Inquisitore, RIUSCITO",
            "Leprecauno, RIUSCITO", "Mago, RIUSCITO", "Medium, RIUSCITO", "Medium, RIUSCITO", "Megera, RIUSCITO", "Mercante, RIUSCITO",
            "Monaco, RIUSCITO", "Negromante, RIUSCITO", "Nosferatu, RIUSCITO", "Oratore, RIUSCITO", "Oste, RIUSCITO", "Pazzo, RIUSCITO",
            "Peccatore, RIUSCITO", "Posseduto, TROVATO_POSSEDUTO", "Prete, RIUSCITO", "Sidhe, RIUSCITO", "Spia, RIUSCITO", "Strega, RIUSCITO",
            "Sensitiva, RIUSCITO", "Templare, RIUSCITO", "Traditore, TRADITORE_BECCATO", "Vampiro, RIUSCITO", "Veggente, RIUSCITO",
            "Viaggiatore, RIUSCITO"
        }
    )
    public void testAttaccoLupoSolitario(String nomeRuolo, EsitoAttacco esito)
    {
        String tipoLupo = "Lupo solitario", nomeVittima = "Damiano";
        inizializzaGiocatori(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo } });
        verificaAttaccoLupo(tipoLupo, nomeVittima, esito);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore di vampiri", "Capo gilda", "Contadino eroe", "Contadino discendente dei lupi", "Contadino mostro",
            "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Leprecauno", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sidhe", "Spia", "Strega",
            "Sensitiva", "Templare", "Vampiro", "Veggente", "Viaggiatore"
        }
    )
    public void testAttaccoRomeoLupoBranco(String nomeRuolo)
    {
        String tipoLupo = "Lupo del branco", nomeVittima = "Damiano";
        inizializzaGiocatori(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, nomeRuolo }, { "Carluccio", "Giovane lupo"} });
        romeizzazione(nomeVittima);
        verificaRomeoBeccato(tipoLupo, nomeVittima);
    }

    @Test public void testAttaccoGiuliettaCapoBranco()
    {
        String tipoLupo = "Capo branco", nomeVittima = "Damiano";
        inizializzaGiocatori(new String[][] { { "Antonio", tipoLupo }, { nomeVittima, "Giulietta" } });
        verificaAttaccoLupo(tipoLupo, nomeVittima, GIULIETTA_BECCATA);
    }

    @Test public void testDoppioAttaccoLupiLadra()
    {
        String nomeLadra = "Lucio", tipoLupo = "Capo branco";
        inizializzaGiocatori(new String[][] { { nomeLadra, "Ladra" }, { "Paola", tipoLupo } });
        verificaAttaccoLupo(tipoLupo, nomeLadra, LADRA_BECCATA);
        verificaAttaccoLupoRiuscito(tipoLupo, nomeLadra);
    }

    @Test public void testAttaccoCapoBrancoLupoBrancoAmato()
    {
        String tipoLupo = "Capo branco", nomeAmato = "Matteo";
        inizializzaGiocatori(new String[][]{ { "Andrea", tipoLupo }, { nomeAmato, "Lupo del branco" }, { "Michele", "Angelo custode" } });
        verificaAttaccoAngelo(tipoLupo, nomeAmato);
    }

    @Test public void testAttaccoLupiCappuccettoRossoConNonna()
    {
        String tipoLupo = "Capo branco", nomeVittima = "Elisa";
        String[][] giocatori =
            new String[][] { { nomeVittima, "Cappuccetto rosso" }, { "Elena", "Nonna" }, { "Alessia", tipoLupo }, { "Alex", "Giovane lupo" } };
        inizializzaGiocatori(giocatori);
        verificaAttaccoLupiFallito(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo branco", "Capo gilda", "Contadino discendente dei lupi", "Contadino eroe", "Contadino mostro",
            "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore",
            "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera", "Mercante",
            "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sensitiva", "Sidhe",
            "Spia", "Strega", "Templare", "Vampiro"
        }
    )
    public void testNoCappuccettoRosso(String nomeRuolo)
    {
        String nome = "Piera";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaFalso(isCappuccettoRosso(nome));
    }

    @Test public void testCappuccettoRosso()
    {
        String nome = "Carmen";
        aggiungiGiocatore(nome, "Cappuccetto rosso");
        verificaVero(isCappuccettoRosso(nome));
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
        inizializzaGiocatori(new String[][] { { nomeVittima, nomeRuolo }, { "Davide", "Capo gilda" } });
        verificaEsitoGildata(nomeVittima, RIUSCITO);
        verificaVero(giocatori.isCriminale(nomeVittima));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Capo branco", "Capo gilda", "Cappuccetto rosso", "Contadino discendente dei lupi", "Contadino eroe",
            "Contadino mostro", "Contadino normale", "Eremita", "Ghoul", "Giovane lupo", "Giullare", "Goblin", "Guardia", "Guardia corrotta",
            "Guaritore", "Inquisitore", "Ladra", "Leprecauno", "Lupo del branco", "Lupo reietto", "Lupo solitario", "Mago", "Medium", "Megera",
            "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Posseduto", "Prete", "Sensitiva",
            "Sidhe", "Spia", "Strega", "Templare", "Vampiro"
        }
    )
    public void testGiuliettaAssente(String nomeRuolo)
    {
        String nome = "Alessandro";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaFalso(isGiulietta(nome));
        verificaFalso(isGiuliettaPresente());
    }

    @Test public void testGiuliettaPresente()
    {
        String nome = "Carmine";
        aggiungiGiocatore(nome, "Giulietta");
        verificaVero(isGiulietta(nome));
        verificaStringa(giocatori.getNomeGiulietta(), nome);
        verificaVero(isGiuliettaPresente());
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto" })
    public void testLupizzazioneLupiBranco(String tipoLupo)
    {
        String nomeContadino = "Gilberto";
        inizializzaGiocatori(new String[][] { { nomeContadino, "Contadino discendente dei lupi" }, { "Tania", tipoLupo } });
        verificaAttaccoLupo(tipoLupo, nomeContadino, CONTADINO_LUPO_BECCATO);
        verificaFazione(nomeContadino, LUPO_BRANCO);
        verificaAuraNeraControlloVeggente(nomeContadino);
    }

    @Test public void testLupizzazioneLupoSolitario()
    {
        String nomeContadino = "Gilberto", tipoLupo = "Lupo solitario";
        inizializzaGiocatori(new String[][] { { nomeContadino, "Contadino discendente dei lupi" }, { "Tania", tipoLupo } });
        verificaAttaccoLupo(tipoLupo, nomeContadino, CONTADINO_LUPO_BECCATO);
        verificaFazione(nomeContadino, LUPO_SOLITARIO);
        verificaAuraNeraControlloVeggente(nomeContadino);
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
        String nome = "Grazia";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaCorrettoPassaggioPosseduto(nome);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Assassino", "Azzeccagarbugli", "Bardo", "Becchino", "Cacciatore", "Capo branco", "Cappuccetto rosso",
            "Contadino discendente dei lupi"
        }
    )
    public void testPassaPossedutoFallitoRomeo(String nomeRuolo)
    {
        String nome = "Grazia", nomeGiulietta = "Maria Grazia", nomePosseduto = "Giancarlo";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { nomePosseduto, "Posseduto" }, { nomeGiulietta, "Giulietta" } });
        romeizzazione(nome);
        assertThat(giocatori.passaPosseduto(nome)).isEqualTo(ROMEO_BECCATO);
    }

    @ParameterizedTest
    @CsvSource({ "Assassino", "Azzeccagarbugli", "Bardo", "Cacciatore", "Capo branco", "Cappuccetto rosso", "Contadino discendente dei lupi" })
    public void testPassaPossedutoFallitoStregato(String nomeRuolo)
    {
        String nome = "Grazia", nomeGiulietta = "Maria Grazia", nomePosseduto = "Giancarlo";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { nomePosseduto, "Posseduto" }, { nomeGiulietta, "Strega" } });
        protezioneStrega(nome);
        verificaEsitoPassaggioPosseduto(nome, STREGATO_BECCATO);
    }

    @ParameterizedTest @CsvSource( { "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" } )
    public void testAttaccoLupiEremita(String tipoLupo)
    {
        String nomeEremita = "Steve";
        inizializzaGiocatori(new String[][] { { nomeEremita, "Eremita" }, { "Tony", tipoLupo } });
        verificaAttaccoLupo(tipoLupo, nomeEremita, EREMITA_BECCATO);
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
        inizializzaGiocatori(giocatori);
        romeizzazione(nomeRomeo);
        verificaAttaccoVampiro(nomeGiulietta, GIULIETTA_BECCATA);
        verificaFalso(this.giocatori.isProtetto(nomeRomeo));
        verificaFalso(this.giocatori.isRomeo(nomeRomeo));
        verificaFazione(nomeGiulietta, VAMPIRO);
        verificaVero(isProgenieVampiro(nomeGiulietta));
    }

    @ParameterizedTest @CsvSource({ "Assassino" }) public void testGildataFallita(String nomeRuolo)
    {
        String nomeVittima = "Francesco";
        inizializzaGiocatori(new String[][] { { nomeVittima, nomeRuolo }, { "Ivan", "Capo gilda" } });
        verificaEsitoGildata(nomeVittima, FALLITO);
    }

    @ParameterizedTest @CsvSource
    (
        { "Altra guardia", "Capo branco", "Giovane lupo", "Guardia", "Lupo del branco", "Lupo reietto", "Lupo solitario" }
    )
    public void testMortePostGildata(String nomeRuolo)
    {
        String nome = "Vittoria";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { "Sandra", "Capo gilda" } });
        verificaMortePostGildata(nome);
    }

    @ParameterizedTest @CsvSource
    (
        { "Altra guardia", "Capo branco", "Giovane lupo", "Guardia", "Lupo del branco", "Lupo reietto", "Lupo solitario" }
    )
    public void testMorteCapoGildaAmatoPostGildata(String nomeRuolo)
    {
        String nome = "Vittoria", nomeCapoGilda = "Sandra";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { nomeCapoGilda, "Capo gilda" }, { "Fabrizio", "Angelo custode" } });
        segnalazioneAngeloCustode(nomeCapoGilda);
        verificaMortePostGildata(nome);
    }

    @ParameterizedTest @CsvSource({ "Altra guardia" }) public void testMortePostGildataRomeo(String nomeRuolo)
    {
        String nome = "Vittoria";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { "Sandra", "Capo gilda" }, { "Pedro", "Giulietta" } });
        romeizzazione(nome);
        verificaMortePostGildata(nome);
    }

    @ParameterizedTest @CsvSource({ "Altra guardia" }) public void testMortePostGildataStregato(String nomeRuolo)
    {
        String nome = "Vittoria";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { "Sandra", "Capo gilda" }, { "Pedro", "Strega" } });
        protezioneStrega(nome);
        verificaMortePostGildata(nome);
    }

    @ParameterizedTest @CsvSource({ "Altra guardia" }) public void testMortePostGildataAmato(String nomeRuolo)
    {
        String nome = "Vittoria";
        inizializzaGiocatori(new String[][] { { nome, nomeRuolo }, { "Sandra", "Capo gilda" }, { "Pedro", "Angelo custode" } });
        segnalazioneAngeloCustode(nome);
        verificaMortePostGildata(nome);
    }

    @ParameterizedTest @CsvSource({ "Nosferatu", "Vampiro" })
    public void testTrasferimentoAttaccoAssassinoGhoul(String nomeRuolo)
    {
        String nomeVittima = "Giacomo";
        inizializzaGiocatori(new String[][] { { "Aldo", "Ghoul" }, { "Giovanni", "Assassino" }, { nomeVittima, nomeRuolo } });
        verificaAttaccoAssassino(nomeVittima, GHOUL_MORTO);
    }

    @ParameterizedTest
    @CsvSource({ "Altra guardia", "Angelo custode", "Assassino", "Azzeccagarbugli", "Bardo", "Ghoul", "Pazzo", "Giullare", "Peccatore" })
    public void testVittoriaPosseduto(String nomeAltroRuolo)
    {
        String[][] giocatori = new String[][] { { "Alessandro", "Posseduto" }, { "Marco", nomeAltroRuolo } };
        Partita partita = new Partita(giocatori);
        inizializzaGiocatori(giocatori);
        assertThat(this.giocatori.getEsitoPartita("Alessandro", partita)).isEqualTo(VITTORIA);
        assertThat(this.giocatori.getEsitoPartita("Marco", partita)).isEqualTo(SCONFITTA);
    }

    @ParameterizedTest
    @CsvSource({ "Cacciatore di vampiri", "Capo branco", "Giovane lupo", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testMorteGhoulPostVampirizzazione(String nomeRuoloVittima)
    {
        String nomeCacciatore = "Terzo", nomeGhoul = "Quarto";
        String[][] giocatori =
            new String[][] { { "Primo", "Oste" }, { "Secondo", "Vampiro" }, { nomeCacciatore, nomeRuoloVittima }, { nomeGhoul, "Ghoul" } };
        inizializzaGiocatori(giocatori);
        verificaAttaccoVampiro(nomeCacciatore, GHOUL_MORTO);
    }

    @ParameterizedTest
    @CsvSource({ "Cacciatore di vampiri", "Capo branco", "Giovane lupo", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testMorteGhoulAmatoPostVampirizzazione(String nomeRuoloVittima)
    {
        String nomeCacciatore = "Terzo", nomeGhoul = "Quarto";
        String[][] giocatori = new String[][]
        {
            { "Primo", "Angelo custode" }, { "Secondo", "Vampiro" }, { nomeCacciatore, nomeRuoloVittima }, { nomeGhoul, "Ghoul" }
        };
        inizializzaGiocatori(giocatori);
        segnalazioneAngeloCustode(nomeGhoul);
        verificaAttaccoVampiro(nomeCacciatore, GHOUL_MORTO);
    }

    @Test public void testMorteGhoulCacciatoreVampiroAmato()
    {
        String nomeCacciatore = "Terzo", nomeGhoul = "Quarto", nomeVampiro = "Secondo";
        String[][] giocatori = new String[][]
        {
            { "Primo", "Oste" }, { nomeVampiro, "Vampiro" }, { nomeCacciatore, "Cacciatore di vampiri" }, { nomeGhoul, "Ghoul" },
            { "Barbara", "Angelo custode" }
        };
        inizializzaGiocatori(giocatori);
        segnalazioneAngeloCustode(nomeVampiro);
        verificaAttaccoVampiro(nomeCacciatore, GHOUL_MORTO);
    }

    @ParameterizedTest @MethodSource("getAbbinamentiLupoContadino")
    public void testAttaccoLupoAmatoContadino(String tipoLupo, String tipoContadino)
    {
        String nomeLupo = "Frank", nomeVittima = "John";
        inizializzaGiocatori(new String[][] { { nomeLupo, tipoLupo }, { "Hal", "Angelo custode" }, { nomeVittima, tipoContadino } });
        segnalazioneAngeloCustode(nomeLupo);
        verificaAttaccoLupo(tipoLupo, nomeVittima, MORTO);
    }

    @ParameterizedTest @MethodSource("getAbbinamentiLupoContadino")
    public void testAttaccoLupoAmatoContadinoRomeo(String tipoLupo, String tipoContadino)
    {
        String nomeLupo = "Frank", nomeVittima = "John";
        String[][] giocatori =
            new String[][] { { nomeLupo, tipoLupo }, { "Hal", "Angelo custode" }, { nomeVittima, tipoContadino }, { "Piera", "Giulietta" } };
        inizializzaGiocatori(giocatori);
        segnalazioneAngeloCustode(nomeLupo);
        romeizzazione(nomeVittima);
        verificaAttaccoLupo(tipoLupo, nomeVittima, ROMEO_BECCATO);
    }

    @ParameterizedTest @MethodSource("getAbbinamentiLupoContadino")
    public void testAttaccoLupoAmatoContadinoStregato(String tipoLupo, String tipoContadino)
    {
        String nomeLupo = "Frank", nomeVittima = "John";
        String[][] giocatori =
            new String[][] { { nomeLupo, tipoLupo }, { "Hal", "Strega" }, { nomeVittima, tipoContadino }, { "Piera", "Giulietta" } };
        inizializzaGiocatori(giocatori);
        segnalazioneAngeloCustode(nomeLupo);
        protezioneStrega(nomeVittima);
        verificaAttaccoGiocatoreStregato(tipoLupo, nomeVittima);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoFallitoEremita(String tipoLupo)
    {
        String nomeAmato = "Salvatore";
        inizializzaGiocatori(new String[][] { { "Mario", tipoLupo }, { nomeAmato, "Eremita" }, { "Maddalena", "Angelo custode" } });
        segnalazioneAngeloCustode(nomeAmato);
        verificaAttaccoLupiFallito(tipoLupo, nomeAmato);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testTriploAttaccoLadraAmata(String tipoLupo)
    {
        String nomeLadra = "Arsenio", nomeAngelo = "Gabriele";
        inizializzaGiocatori(new String[][] { { "Damiano", tipoLupo }, { nomeLadra, "Ladra" }, { nomeAngelo, "Angelo custode" } });
        segnalazioneAngeloCustode(nomeLadra);
        verificaAttaccoLupo(tipoLupo, nomeLadra, LADRA_BECCATA);
        verificaAttaccoLupo(tipoLupo, nomeLadra, ANGELO_CUSTODE_MORTO);
        eliminaGiocatore(nomeAngelo);
        verificaAttaccoLupoRiuscito(tipoLupo, nomeLadra);
    }

    @ParameterizedTest @CsvSource({ "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
    public void testAttaccoLupiTraditoreAmato(String tipoLupo)
    {
        String nomeTraditore = "Giuda";
        inizializzaGiocatori(new String[][] { { "Lucio", tipoLupo }, { nomeTraditore, "Traditore" }, { "Gabriele", "Angelo custode" } });
        verificaAttaccoLupiAmato(tipoLupo, nomeTraditore, TRADITORE_BECCATO);
    }

    @Test public void testRiconoscimentoNegromante()
    {
        String nomeBecchino = "Simone";
        inizializzaGiocatori(new String[][] { { "Alessandro", "Negromante" }, { nomeBecchino, "Becchino" } });
        riconosciNegromante();
        verificaFazione(nomeBecchino, NEGROMANTE);
        verificaAuraBiancaVeggente(nomeBecchino);
    }

    @Test public void testBecchinoPresente()
    {
        String nomeBecchino = "Stefano";
        aggiungiGiocatore(nomeBecchino, "Becchino");
        verificaVero(isBecchino(nomeBecchino));
        verificaStringa(giocatori.getNomeBecchino(), nomeBecchino);
        verificaVero(isBecchinoPresente());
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
    public void testBecchinoAssente(String nomeRuolo)
    {
        String nome = "Andrea";
        aggiungiGiocatore(nome, nomeRuolo);
        verificaFalso(isBecchinoPresente());
        verificaNonBecchino(nome);
        verificaNonBecchino("Gianmarco");
    }

    private boolean isBecchinoPresente() { return giocatori.isBecchinoPresente(); }

    private void verificaNonBecchino(String nome) { verificaFalso(isBecchino(nome)); }

    private boolean isBecchino(String nome) { return giocatori.isBecchino(nome); }

    private void riconosciNegromante() { giocatori.riconosciNegromante(); }

    private void verificaAuraBiancaVeggente(String nome) { verificaAuraControlloVeggente(nome, BIANCA); }

    private void verificaAttaccoLupiAmato(String tipoLupo, String nomeVittima, EsitoAttacco esito)
    {
        segnalazioneAngeloCustode(nomeVittima);
        verificaAttaccoLupo(tipoLupo, nomeVittima, esito);
    }

    private void verificaMisticismo(Misticismo misticismo, String nome)
    {
        assertThat(giocatori.controlloMago(nome)).isEqualTo(misticismo);
    }

    private void verificaLupizzazioneContadino(String tipoLupo, Fazione fazione, String nomeContadino)
    {
        verificaAttaccoLupo(tipoLupo, nomeContadino, CONTADINO_LUPO_BECCATO);
        verificaAuraNeraControlloVeggente(nomeContadino);
        verificaFazione(nomeContadino, fazione);
    }

    private void verificaAttaccoGiocatoreStregato(String tipoLupo, String nomeVittima)
    {
        verificaAttaccoLupo(tipoLupo, nomeVittima, STREGATO_BECCATO);
    }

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

    private void verificaMortePostGildata(String nome) { verificaEsitoGildata(nome, MORTO); }

    private boolean isStregaPresente() { return giocatori.isStregaPresente(); }

    private boolean isStrega(String nome) { return giocatori.isStrega(nome); }

    private void verificaRomeoBeccato(String tipoLupo, String nomeVittima)
    {
        verificaAttaccoLupo(tipoLupo, nomeVittima, ROMEO_BECCATO);
    }

    private void verificaEsitoAttaccoNegromante(String nome, EsitoAttacco esito)
    {
        verificaAttacco(giocatori.attaccoNegromante(nome), esito);
    }

    private void eliminaGiocatore(String nome) { giocatori.eliminaGiocatore(nome); }

    private void verificaCorrettoPassaggioPosseduto(String nome)
    {
        verificaEsitoPassaggioPosseduto(nome, RIUSCITO);
        verificaFazione(nome, POSSEDUTO);
        verificaAuraNeraControlloVeggente(nome);
        verificaVero(giocatori.isPosseduto(nome));
    }

    private void verificaAuraNeraControlloVeggente(String nome) { verificaAuraControlloVeggente(nome, NERA); }

    private void verificaFazione(String nome, Fazione fazione)
    {
        assertThat(giocatori.getFazione(nome)).isEqualTo(fazione);
    }

    private void verificaAuraControlloVeggente(String nome, Aura aura)
    {
        assertThat(giocatori.controlloVeggente(nome)).isEqualTo(aura);
    }

    private void verificaEsitoPassaggioPosseduto(String nome, EsitoAttacco esito)
    {
        verificaAttacco(giocatori.passaPosseduto(nome), esito);
    }

    private boolean isGiuliettaPresente() { return giocatori.isGiuliettaPresente(); }

    private boolean isGiulietta(String nome) { return giocatori.isGiulietta(nome); }

    private void verificaEsitoGildata(String nomeVittima, EsitoAttacco esito)
    {
        verificaAttacco(giocatori.gildata(nomeVittima), esito);
    }

    private boolean isCappuccettoRosso(String nome) { return giocatori.isCappuccettoRosso(nome); }

    private void verificaAttaccoAngelo(String tipoLupo, String nomeAmato)
    {
        verificaAmato(nomeAmato);
        verificaAttaccoLupo(tipoLupo, nomeAmato, ANGELO_CUSTODE_MORTO);
    }

    private void verificaAttaccoVampiroFallito(String nome) { verificaAttaccoVampiro(nome, FALLITO); }

    private boolean isProgenieVampiro(String nome) { return giocatori.isProgenieVampiro(nome); }

    private void verificaAttaccoLupiFallito(String tipoLupo, String nomeVittima)
    {
        verificaAttaccoLupo(tipoLupo, nomeVittima, FALLITO);
    }

    private void verificaAttaccoLupoRiuscito(String tipoLupo, String nomeVittima)
    {
        verificaAttaccoLupo(tipoLupo, nomeVittima, RIUSCITO);
    }

    private void segnalazioneAzzeccagarbugli(String nome) { giocatori.segnalazioneAzzeccagarbugli(nome); }

    private void protezioneStrega(String nomeVittima) { giocatori.protezioneStrega(nomeVittima); }

    private boolean isVampiro(String nome) { return giocatori.isVampiro(nome); }

    private boolean isCacciatore(String nome) { return giocatori.isCacciatore(nome); }

    private void verificaNonEremita(String nome) { verificaFalso(isEremita(nome)); }

    private boolean isEremita(String nome) { return giocatori.isEremita(nome); }

    private boolean isCacciatorePresente() { return giocatori.isCacciatorePresente(); }

    private void verificaCacciatoreProtetto() { verificaVero(isCacciatoreProtetto()); }

    private boolean isCacciatoreProtetto() { return giocatori.isCacciatoreProtetto(); }

    private void verificaAmato(String nomeAmato)
    {
        segnalazioneAngeloCustode(nomeAmato);
        verificaVero(giocatori.isAmato(nomeAmato));
    }

    private static Stream<Arguments> getEsempioCombinazioniAmato()
    {
        List<Arguments> abbinamenti = new ArrayList<>(getEsempioCombinazioni().toList());
        for(String tipoLupo : new String[] { "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" })
            abbinamenti.add(Arguments.of(tipoLupo, "Contadino eroe"));
        return
            abbinamenti.stream().filter
            (
    argomenti -> !argomenti.get()[1].toString().equals("Angelo custode") && !argomenti.get()[1].toString().equals("Eremita")
            );
    }

    private static Stream<Arguments> getEsempioCombinazioni()
    {
        String[] tipiLupo = { "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" };
        String[] nomiRuoli =
        {
            "Altra guardia", "Assassino", "Angelo custode", "Azzeccagarbugli", "Bardo", "Becchino", "Bocca di rosa", "Boia", "Borgomastro",
            "Bracconiere", "Cacciatore", "Cacciatore di vampiri", "Capo gilda", "Contadino eroe", "Contadino mostro", "Contadino normale",
            "Ghoul", "Giulietta", "Giullare", "Goblin", "Guardia", "Guardia corrotta", "Guaritore", "Inquisitore", "Leprecauno", "Mago",
            "Medium", "Megera", "Mercante", "Monaco", "Negromante", "Nonna", "Nosferatu", "Oratore", "Oste", "Pazzo", "Peccatore", "Prete",
            "Sidhe", "Spia", "Strega", "Sensitiva", "Templare", "Vampiro"
        };
        List<Arguments> argomenti = new ArrayList<>();
        for(String tipoLupo : tipiLupo) for(String nomeRuolo : nomiRuoli) argomenti.add(Arguments.of(tipoLupo, nomeRuolo));
        return argomenti.stream();
    }

    private void verificaMorteGhoul(String nomeVittima) { verificaAttaccoVampiro(nomeVittima, GHOUL_MORTO); }

    private void romeizzazione(String nome) { giocatori.romeizzazione(nome); }

    private void verificaAmatoAssente() { verificaFalso(isAmatoPresente()); }

    private boolean isCacciatoreDiVampiriPresente() { return giocatori.isCacciatoreDiVampiriPresente(); }

    private void verificaVampiroNonAmato() { verificaFalso(isVampiroAmato()); }

    private boolean isVampiroAmato() { return giocatori.isVampiroAmato(); }

    private void verificaAssassinioAmato(String nome)
    {
        segnalazioneAngeloCustode(nome);
        verificaAttaccoAssassino(nome, ANGELO_CUSTODE_MORTO);
    }

    private boolean isNegromante(String nome) { return giocatori.isNegromante(nome); }

    private void verificaMaledetto(String nome) { verificaVero(isMaledetto(nome)); }

    private boolean isMaledetto(String nome) { return giocatori.isMaledetto(nome); }

    private boolean isMistico(String nome) { return giocatori.isMistico(nome); }

    private void verificaAttaccoVampiro(String nomeVittima, EsitoAttacco esito)
    {
        verificaAttacco(attaccoVampiro(nomeVittima), esito);
    }

    private boolean isVampiroPresente() { return giocatori.isVampiroPresente(); }

    private EsitoAttacco attaccoVampiro(String nome) { return giocatori.attaccoVampiro(nome); }

    private boolean isFazioneNosferatu(String nome) { return giocatori.isFazioneNosferatu(nome); }

    private boolean isAmatoPresente() { return giocatori.isAmatoPresente(); }

    private boolean isLupoBrancoPresente() { return giocatori.isLupoBrancoPresente(); }

    private boolean isCapoBrancoPresente() { return giocatori.isCapoBrancoPresente(); }

    private boolean isLupoReiettoPresente() { return giocatori.isLupoReiettoPresente(); }

    private boolean isNosferatu(String nome) { return giocatori.isNosferatu(nome); }

    private boolean isGhoul(String nome) { return giocatori.isGhoul(nome); }

    private boolean isSensitivaPresente() { return giocatori.isSensitivaPresente(); }

    private boolean isMagoPresente() { return giocatori.isMagoPresente(); }

    private boolean isGuaritorePresente() { return giocatori.isGuaritorePresente(); }

    private boolean isCappuccettoRossoPresente() { return giocatori.isCappuccettoRossoPresente(); }

    private boolean isNonnaPresente() { return giocatori.isNonnaPresente(); }

    private void verificaStringa(String valore, String risultato) { assertThat(valore).isEqualTo(risultato); }

    private void verificaPotereBracconiereNonUtilizzato() { verificaFalso(isPotereBracconiereUtilizzato()); }

    private boolean isPotereBracconiereUtilizzato() { return giocatori.isPotereBracconiereUtilizzato(); }

    private boolean isBracconierePresente() { return giocatori.isBracconierePresente(); }

    private boolean isNegromantePresente() { return giocatori.isNegromantePresente(); }

    private void inizializzaGiocatori(String[][] giocatori)
    {
        for(String[] giocatore : giocatori) aggiungiGiocatore(giocatore[0], giocatore[1]);
    }

    private void verificaNumeroIntero(int valore, int risultato) { assertThat(valore).isEqualTo(risultato); }

    private void verificaFalso(boolean valore) { assertThat(valore).isFalse(); }

    private boolean isCreaturaOmbra(String nome) { return giocatori.isCreaturaOmbra(nome); }

    private boolean isGuardia(String nome) { return giocatori.isGuardia(nome); }

    private void aggiungiGiocatore(String nomeGiocatore, String nomeRuolo)
    {
        giocatori.aggiungiGiocatore(nomeGiocatore, new Giocatore(getRuolo(nomeRuolo)));
    }

    private void verificaAccusati(String... soluzioni)
    {
        int numeroSoluzioni = soluzioni.length;
        Giocatori ballottaggio = getBallottaggio();
        verificaNumeroIntero(ballottaggio.getNumeroGiocatori(), numeroSoluzioni);
        for(int i = 0; i < numeroSoluzioni; i++) verificaGiocatoreAccusato(ballottaggio, i, soluzioni[i]);
    }

    private void verificaAttaccoAssassino(String nome, EsitoAttacco esito)
    {
        verificaAttacco(giocatori.attaccoAssassino(nome), esito);
    }

    private void verificaVero(boolean valore) { assertThat(valore).isTrue(); }

    private void segnalazioneAngeloCustode(String nome) { giocatori.segnalazioneAngeloCustode(nome); }

    private void segnalazioneInquisitore(String nome) { giocatori.segnalazioneInquisitore(nome); }

    private void incrementaVoti(String nome, int voti) { giocatori.incrementaVoti(nome, voti); }

    private void verificaGiocatoreAccusato(Giocatori ballottaggio, int posizione, String nome)
    {
        verificaNomeGiocatore(ballottaggio.getNomeGiocatore(posizione), nome);
    }

    private void verificaNomeGiocatore(String valore, String risultato) { assertThat(valore).isEqualTo(risultato); }

    private Giocatori getBallottaggio() { return giocatori.getBallottaggio(); }

    private Ruolo getRuolo(String nome) { return FACTORY.getRuolo(nome); }

    private void verificaAttaccoLupo(String nomeLupo, String nome, EsitoAttacco esito)
    {
        assertThat(giocatori.attaccoLupi(getRuolo(nomeLupo), nome)).isEqualTo(esito);
    }

    private void verificaNonAmato(String nome) { assertThat(isAmato(nome)).isFalse(); }

    private boolean isAmato(String nome) { return giocatori.isAmato(nome); }

    private void verificaAttacco(EsitoAttacco valore, EsitoAttacco risultato)
    {
        assertThat(valore).isEqualTo(risultato);
    }

}