package alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche;

import alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita;
import alessandro.stamera.wherewolfserver.classi.gestione_partita.Partita;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita.*;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita.SCONFITTA;
import static java.util.Arrays.stream;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doCallRealMethod;

@ExtendWith(MockitoExtension.class) public final class TestUomini
{

    @Mock Uomini ruolo;

    @ParameterizedTest @MethodSource("getEsempiEsitiPartita")
    public void testEsitoPartita(Partita partita, EsitoPartita esito) { verificaEsitoPartita(partita, esito); }

    @ParameterizedTest @MethodSource("getArgomentiPartiteVinte")
    public void testVittoria(Partita partita) { verificaEsitoPartita(partita, VITTORIA); }

    @ParameterizedTest @MethodSource("getArgomentiPartitePerse")
    public void testSconfitta(Partita partita) { verificaPartitaPersa(partita); }

    @ParameterizedTest @MethodSource("getCombinazioniPosseduto")
    public void testEsitoPartitaPosseduto(String nomeRuolo, String tipoLupo)
    {
        verificaPartitaPersa(getEsempioVittoriaPosseduto(nomeRuolo, tipoLupo));
    }

    private void verificaPartitaPersa(Partita partita) { verificaEsitoPartita(partita, SCONFITTA); }

    private static Stream<Arguments> getArgomentiPartitePerse()
    {
        Arguments[] argomenti =
        {
            Arguments.of(new Partita(new String[][] { { "Ben", "Azzeccagarbugli" }, { "Steve", "Capo branco" } })),
            Arguments.of(new Partita(new String[][] { { "Shuri", "Azzeccagarbugli" }, { "Scott", "Contadino mostro" } })),
            Arguments.of(new Partita(new String[][] { { "Kamala", "Azzeccagarbugli" }, { "Logan", "Giovane lupo" } })),
            Arguments.of(new Partita(new String[][] { { "Charles", "Azzeccagarbugli" }, { "Peppe", "Lupo del branco" } })),
            Arguments.of(new Partita(new String[][] { { "Richard", "Azzeccagarbugli" }, { "Pippo", "Lupo reietto" } })),
            Arguments.of(new Partita(new String[][] { { "Ermenegildo", "Azzeccagarbugli" }, { "Keith", "Lupo solitario" } })),
            Arguments.of(new Partita(new String[][] { { "Daniele", "Azzeccagarbugli" }, { "Ron", "Negromante" } })),
            Arguments.of(new Partita(new String[][] { { "James", "Azzeccagarbugli" }, { "Harry", "Nosferatu" } })),
            Arguments.of(new Partita(new String[][] { { "Carlo", "Azzeccagarbugli" }, { "Cristiano", "Posseduto" } })),
            Arguments.of(new Partita(new String[][] { { "Samira", "Azzeccagarbugli" }, { "Megan", "Traditore" } })),
            Arguments.of(new Partita(new String[][] { { "Davide", "Azzeccagarbugli" }, { "Rocco", "Vampiro" } })),
            Arguments.of(new Partita(new String[][] { { "Alessio", "Bardo" }, { "Martino", "Capo branco" } })),
            Arguments.of(new Partita(new String[][] { { "Gianni", "Bardo" }, { "Claudio", "Contadino mostro" } })),
            Arguments.of(new Partita(new String[][] { { "Stefano", "Bardo" }, { "Pietro", "Giovane lupo" } })),
            Arguments.of(new Partita(new String[][] { { "Augusto", "Bardo" }, { "Ezio", "Lupo del branco" } })),
            Arguments.of(new Partita(new String[][] { { "Giulio", "Bardo" }, { "Cesare", "Lupo reietto" } })),
            Arguments.of(new Partita(new String[][] { { "Eva", "Bardo" }, { "Alice", "Lupo solitario" } })),
            Arguments.of(new Partita(new String[][] { { "Raimondo", "Bardo" }, { "Sandra", "Negromante" } })),
            Arguments.of(new Partita(new String[][] { { "Caterina", "Bardo" }, { "Simona", "Nosferatu" } })),
            Arguments.of(new Partita(new String[][] { { "Matteo", "Bardo" }, { "Sara", "Posseduto" } })),
            Arguments.of(new Partita(new String[][] { { "Michele", "Bardo" }, { "Gabriele", "Traditore" } })),
            Arguments.of(new Partita(new String[][] { { "Alessandro", "Bardo" }, { "Daniele", "Vampiro" } })),
        };
        return stream(argomenti);
    }

    private static Stream<Arguments> getCombinazioniPosseduto()
    {
        String[] nomiRuoli = { "Altra guardia", "Azzeccagarbugli" };
        String[] tipiLupi = { "Capo branco", "Lupo del branco", "Lupo reietto", "Lupo solitario" };
        Arguments[] argomenti = new Arguments[nomiRuoli.length * tipiLupi.length];
        int i = 0;
        for(String nomeRuolo : nomiRuoli) for(String tipoLupo : tipiLupi)
        {
            argomenti[i] = Arguments.of(nomeRuolo, tipoLupo);
            i++;
        }
        return stream(argomenti);
    }

    private static Partita getEsempioVittoriaPosseduto(String nomeRuolo, String tipoLupo)
    {
        String nomePosseduto = "Franco", nomeVittima = "Giulio", nomeLupo = "Ciccio";
        String[][] giocatori =
            new String[][] { { nomePosseduto, "Posseduto" }, { nomeLupo, tipoLupo }, { "Pina", "Megera" }, { nomeVittima, nomeRuolo } };
        Partita partita = new Partita(giocatori);
        passaPosseduto(tipoLupo, partita, nomePosseduto, nomeVittima);
        eliminaGiocatoreBallottaggio(partita, nomeLupo);
        return partita;
    }

    private static void passaPosseduto(String tipoLupo, Partita partita, String nomePosseduto, String nomeVittima)
    {
        partita.attaccoLupi(tipoLupo, nomePosseduto);
        partita.passaPosseduto(nomeVittima);
        partita.terminaNotte();
    }

    private static void eliminaGiocatoreBallottaggio(Partita partita, String nomeLupo)
    {
        partita.incrementaVoti(nomeLupo, 2);
        partita.terminaVotazioni();
        partita.incrementaVoti(nomeLupo, 2);
        partita.terminaBallottaggio();
        partita.terminaNotte();
    }

    private static Stream<Arguments> getArgomentiPartiteVinte() { return stream(getEsempiPartiteVinte()); }

    private static Arguments[] getEsempiPartiteVinte()
    {
        Partita[] partite = getPartiteVinte();
        Arguments[] argomenti = new Arguments[partite.length];
        for(int i = 0; i < partite.length; i++) argomenti[i] = Arguments.of(partite[i]);
        return argomenti;
    }

    private static Partita[] getPartiteVinte()
    {
        return new Partita[]
        {
            new Partita(new String[][] { { "Alessandro", "Altra guardia" }, { "Marco", "Guardia" }, { "Maurizio", "Assassino" } }),
            new Partita(new String[][] { { "Rachele", "Altra guardia" }, { "Carlo", "Guardia" }, { "Maurizio", "Capo gilda" } }),
            new Partita(new String[][] { { "Fausta", "Altra guardia" }, { "Andrea", "Guardia" }, { "Maurizio", "Guardia corrotta" } }),
            new Partita(new String[][] { { "Aldo", "Altra guardia" }, { "Giovanni", "Guardia" }, { "Giacomo", "Ladra" } }),
            new Partita(new String[][] { { "Sam", "Altra guardia" }, { "Heinz", "Guardia" }, { "Walter", "Spia" } }),
            new Partita(new String[][] { { "Rino", "Altra guardia" }, { "Santo", "Bardo" }, { "Immanuel", "Assassino" } }),
            new Partita(new String[][] { { "Dario", "Bardo" }, { "Filippo", "Guardia" }, { "Romina", "Assassino" } }),
            new Partita(new String[][] { { "Sandro", "Bardo" }, { "Giorgia", "Guardia" }, { "Romina", "Capo gilda" } }),
            new Partita(new String[][] { { "Mike", "Altra guardia" }, { "Sam", "Bardo" }, { "John", "Capo gilda" } }),
            new Partita(new String[][] { { "Hillary", "Bardo" }, { "Donna", "Guardia" }, { "Meg", "Guardia corrotta" } }),
            new Partita(new String[][] { { "Don", "Bardo" }, { "Samantha", "Guardia" }, { "Meg", "Guardia corrotta" } }),
            new Partita(new String[][] { { "Daniel", "Bardo" }, { "Bill", "Guardia" }, { "Sal", "Ladra" } }),
            new Partita(new String[][] { { "Daisy", "Bardo" }, { "Peach", "Guardia" }, { "Carmine", "Ladra" } }),
            new Partita(new String[][] { { "Terzo", "Bardo" }, { "Secondo", "Guardia" }, { "Primo", "Spia" } }),
            new Partita(new String[][] { { "Danilo", "Bardo" }, { "Dana", "Guardia" }, { "Daniele", "Spia" } }),
            new Partita(new String[][] { { "Tommaso", "Altra guardia" }, { "Antonio", "Guardia" }, { "Aurora", "Capo gilda" } }),
            new Partita(new String[][] { { "Raffaele", "Altra guardia" }, { "Andrea", "Guardia" }, { "Elene", "Guardia corrotta" } }),
            new Partita(new String[][] { { "Francesco", "Altra guardia" }, { "Matteo", "Guardia" }, { "Monica", "Spia" } }),
            new Partita(new String[][] { { "Michele", "Altra guardia" }, { "Giulia", "Guardia" }, { "Sara", "Ladra" } }),
            new Partita(new String[][] { { "Renzo", "Azzeccagarbugli" }, { "Lucia", "Altra guardia" } }),
            new Partita(new String[][] { { "Francesca", "Bardo" }, { "Enrico", "Altra guardia" } }),
            new Partita(new String[][] { { "Anna", "Azzeccagarbugli" }, { "Sofia", "Angelo custode" } }),
            new Partita(new String[][] { { "Harry", "Bardo" }, { "Megan", "Angelo custode" } }),
            new Partita(new String[][] { { "Valeria", "Azzeccagarbugli" }, { "Adriano", "Assassino" } }),
            new Partita(new String[][] { { "Valeria", "Azzeccagarbugli" }, { "Adriano", "Bardo" } }),
            new Partita(new String[][] { { "Nadia", "Azzeccagarbugli" }, { "Michele", "Becchino" } }),
            new Partita(new String[][] { { "Salvatore", "Bardo" }, { "Stana", "Becchino" } }),
            new Partita(new String[][] { { "Carlo", "Azzeccagarbugli" }, { "Vanessa", "Bocca di rosa" } }),
            new Partita(new String[][] { { "Nathan", "Bardo" }, { "David", "Bocca di rosa" } }),
            new Partita(new String[][] { { "Valeria", "Azzeccagarbugli" }, { "Katia", "Boia" } }),
            new Partita(new String[][] { { "Stefano", "Bardo" }, { "Brenda", "Boia" } }),
            new Partita(new String[][] { { "Claudio", "Azzeccagarbugli" }, { "Michelle", "Borgomastro" } }),
            new Partita(new String[][] { { "Joseph", "Bardo" }, { "Bruno", "Borgomastro" } }),
            new Partita(new String[][] { { "Ale", "Azzeccagarbugli" }, { "Franz", "Bracconiere" } }),
            new Partita(new String[][] { { "Laura", "Bardo" }, { "Lillo", "Bracconiere" } }),
            new Partita(new String[][] { { "Ale", "Azzeccagarbugli" }, { "Franz", "Cacciatore" } }),
            new Partita(new String[][] { { "Cleo", "Bardo" }, { "Dani", "Cacciatore" } }),
            new Partita(new String[][] { { "Gigi", "Azzeccagarbugli" }, { "Ross", "Cacciatore di vampiri" } }),
            new Partita(new String[][] { { "Nino", "Bardo" }, { "Dino", "Cacciatore di vampiri" } }),
            new Partita(new String[][] { { "Christian", "Azzeccagarbugli" }, { "Massimo", "Capo gilda" } }),
            new Partita(new String[][] { { "Bruno", "Azzeccagarbugli" }, { "Max", "Cappuccetto rosso" } }),
            new Partita(new String[][] { { "Wanda", "Bardo" }, { "Paul", "Cappuccetto rosso" } }),
            new Partita(new String[][] { { "Ely", "Azzeccagarbugli" }, { "Noemi", "Contadino discendente dei lupi" } }),
            new Partita(new String[][] { { "Massimo", "Bardo" }, { "Tullio", "Contadino discendente dei lupi" } }),
            new Partita(new String[][] { { "Gaia", "Azzeccagarbugli" }, { "Chiara", "Contadino eroe" } }),
            new Partita(new String[][] { { "William", "Bardo" }, { "Gianna", "Contadino eroe" } }),
            new Partita(new String[][] { { "Laura", "Azzeccagarbugli" }, { "Claudia", "Contadino normale" } }),
            new Partita(new String[][] { { "Anna", "Bardo" }, { "Piera", "Contadino normale" } }),
            new Partita(new String[][] { { "Robert", "Azzeccagarbugli" }, { "Chris", "Eremita" } }),
            new Partita(new String[][] { { "Leonardo", "Bardo" }, { "Giorgio", "Eremita" } }),
            new Partita(new String[][] { { "Patrick", "Azzeccagarbugli" }, { "Ian", "Ghoul" } }),
            new Partita(new String[][] { { "Samuele", "Bardo" }, { "Raffaele", "Ghoul" } }),
            new Partita(new String[][] { { "Rebecca", "Azzeccagarbugli" }, { "Florence", "Giulietta" } }),
            new Partita(new String[][] { { "Tonio", "Bardo" }, { "Florence", "Giulietta" } }),
            new Partita(new String[][] { { "Timothee", "Azzeccagarbugli" }, { "Odessa", "Giullare" } }),
            new Partita(new String[][] { { "Cristiano", "Bardo" }, { "Barbara", "Giullare" } }),
            new Partita(new String[][] { { "Gabriella", "Azzeccagarbugli" }, { "Raf", "Goblin" } }),
            new Partita(new String[][] { { "Arturo", "Bardo" }, { "Riccardo", "Goblin" } }),
            new Partita(new String[][] { { "Francesco", "Azzeccagarbugli" }, { "Margherita", "Guardia" } }),
            new Partita(new String[][] { { "Carmen", "Bardo" }, { "Enzo", "Guardia" } }),
            new Partita(new String[][] { { "Irvano", "Azzeccagarbugli" }, { "Aurora", "Guardia corrotta" } }),
            new Partita(new String[][] { { "Jim", "Azzeccagarbugli" }, { "Laura", "Guaritore" } }),
            new Partita(new String[][] { { "Bruce", "Bardo" }, { "Ozwald", "Guaritore" } }),
            new Partita(new String[][] { { "Alessandro", "Azzeccagarbugli" }, { "Damiano", "Inquisitore" } }),
            new Partita(new String[][] { { "Alfred", "Bardo" }, { "Selina", "Inquisitore" } }),
            new Partita(new String[][] { { "Antonio", "Azzeccagarbugli" }, { "Sebastiano", "Eremita" } }),
            new Partita(new String[][] { { "Elena", "Azzeccagarbugli" }, { "Giovanni", "Ladra" } }),
            new Partita(new String[][] { { "Jasmine", "Bardo" }, { "Adriano", "Ladra" } }),
            new Partita(new String[][] { { "Sean", "Azzeccagarbugli" }, { "James", "Leprecauno" } }),
            new Partita(new String[][] { { "Loredana", "Bardo" }, { "Mario", "Leprecauno" } }),
            new Partita(new String[][] { { "Cedric", "Azzeccagarbugli" }, { "Lucio", "Mago" } }),
            new Partita(new String[][] { { "Ornella", "Bardo" }, { "Pasquale", "Mago" } }),
            new Partita(new String[][] { { "Luciano", "Azzeccagarbugli" }, { "Lucia", "Medium" } }),
            new Partita(new String[][] { { "Aurora", "Bardo" }, { "Eros", "Medium" } }),
            new Partita(new String[][] { { "Nanni", "Azzeccagarbugli" }, { "Luciana", "Megera" } }),
            new Partita(new String[][] { { "Gabriella", "Bardo" }, { "Valentina", "Megera" } }),
            new Partita(new String[][] { { "Kevin", "Azzeccagarbugli" }, { "Lucilla", "Mercante" } }),
            new Partita(new String[][] { { "Gennaro", "Bardo" }, { "Ciro", "Mercante" } }),
            new Partita(new String[][] { { "Filippo", "Azzeccagarbugli" }, { "Loredana", "Monaco" } }),
            new Partita(new String[][] { { "Ermenegildo", "Bardo" }, { "Sigismondo", "Monaco" } }),
            new Partita(new String[][] { { "Sarah", "Azzeccagarbugli" }, { "David", "Nonna" } }),
            new Partita(new String[][] { { "Fiona", "Bardo" }, { "Patrick", "Nonna" } }),
            new Partita(new String[][] { { "Alyson", "Azzeccagarbugli" }, { "Amber", "Oratore" } }),
            new Partita(new String[][] { { "Emily", "Bardo" }, { "Martin", "Oratore" } }),
            new Partita(new String[][] { { "Charisma", "Azzeccagarbugli" }, { "Lucius", "Oste" } }),
            new Partita(new String[][] { { "Max", "Bardo" }, { "Jean", "Oste" } }),
            new Partita(new String[][] { { "Addolorata", "Azzeccagarbugli" }, { "Carmela", "Pazzo" } }),
            new Partita(new String[][] { { "Maccio", "Bardo" }, { "Herbert", "Pazzo" } }),
            new Partita(new String[][] { { "Barbara", "Azzeccagarbugli" }, { "Annunziata", "Peccatore" } }),
            new Partita(new String[][] { { "Paolo", "Bardo" }, { "Stefano", "Peccatore" } }),
            new Partita(new String[][] { { "Camilla", "Azzeccagarbugli" }, { "Daria", "Prete" } }),
            new Partita(new String[][] { { "Camilla", "Bardo" }, { "Daria", "Prete" } }),
            new Partita(new String[][] { { "Carmine", "Azzeccagarbugli" }, { "Mattia", "Sensitiva" } }),
            new Partita(new String[][] { { "Ivan", "Bardo" }, { "Alberto", "Sensitiva" } }),
            new Partita(new String[][] { { "Giordano", "Azzeccagarbugli" }, { "Mario", "Strega" } }),
            new Partita(new String[][] { { "Nuccia", "Bardo" }, { "Italia", "Strega" } }),
            new Partita(new String[][] { { "Aldo", "Azzeccagarbugli" }, { "Giacomo", "Templare" } }),
            new Partita(new String[][] { { "Ercole", "Bardo" }, { "Xena", "Templare" } }),
            new Partita(new String[][] { { "Giovanni", "Azzeccagarbugli" }, { "Marina", "Veggente" } }),
            new Partita(new String[][] { { "Giovanni", "Bardo" }, { "Marina", "Veggente" } })
        };
    }

    private static Stream<Arguments> getEsempiEsitiPartita()
    {
        Partita[] noProgenie = getPartiteSenzaProgenie(), progenie = getPartiteConProgenie(), maledetti = getPartiteConMaledetti();
        Partita[] partite = new Partita[noProgenie.length + progenie.length + maledetti.length];
        int i = 0;
        for(Partita partita : noProgenie)
        {
            partite[i] = partita;
            i++;
        }
        for(Partita partita : progenie)
        {
            partite[i] = partita;
            i++;
        }
        for(Partita partita : maledetti)
        {
            partite[i] = partita;
            i++;
        }
        return
            Stream.of
            (
                Arguments.of(partite[0], SCONFITTA), Arguments.of(partite[1], NON_FINITO), Arguments.of(partite[2], NON_FINITO),
                Arguments.of(partite[3], NON_FINITO), Arguments.of(partite[4], NON_FINITO), Arguments.of(partite[5], NON_FINITO),
                Arguments.of(partite[6], NON_FINITO), Arguments.of(partite[7], SCONFITTA), Arguments.of(partite[8], SCONFITTA),
                Arguments.of(partite[9], SCONFITTA), Arguments.of(partite[10], SCONFITTA), Arguments.of(partite[11], SCONFITTA),
                Arguments.of(partite[12], SCONFITTA), Arguments.of(partite[13], SCONFITTA), Arguments.of(partite[14], SCONFITTA),
                Arguments.of(partite[15], NON_FINITO), Arguments.of(partite[16], NON_FINITO), Arguments.of(partite[17], SCONFITTA),
                Arguments.of(partite[18], SCONFITTA), Arguments.of(partite[19], NON_FINITO), Arguments.of(partite[20], NON_FINITO),
                Arguments.of(partite[21], SCONFITTA), Arguments.of(partite[22], SCONFITTA), Arguments.of(partite[23], NON_FINITO),
                Arguments.of(partite[24], SCONFITTA), Arguments.of(partite[25], SCONFITTA), Arguments.of(partite[26], SCONFITTA)
            );
    }

    private static Partita[] getPartiteConMaledetti()
    {
        return new Partita[]
        {
            getPartitaVeggenteMaledetta(), getPartitaMagoMaledetto(), getPartitaSensitivaMaledetta(), getPartitaStregaMaledetta()
        };
    }

    private static Partita getPartitaVeggenteMaledetta()
    {
        String nomeMegera = "Emilia";
        Partita partita = new Partita(new String[][] { { "Emilio", "Veggente" }, { nomeMegera, "Megera" } });
        partita.controlloVeggente(nomeMegera);
        return partita;
    }

    private static Partita getPartitaMagoMaledetto()
    {
        String nomeMegera = "Francesca";
        Partita partita = new Partita(new String[][] { { "Emilio", "Mago" }, { nomeMegera, "Megera" } });
        partita.controlloMago(nomeMegera);
        return partita;
    }

    private static Partita getPartitaSensitivaMaledetta()
    {
        String nomeMegera = "Nadia";
        Partita partita = new Partita(new String[][] { { nomeMegera, "Megera" }, { "Giuseppe", "Sensitiva" } });
        partita.controlloSensitiva(nomeMegera);
        return partita;
    }

    private static Partita getPartitaStregaMaledetta()
    {
        String nomeMegera = "Amelia";
        Partita partita = new Partita(new String[][] { { nomeMegera, "Megera" }, { "Ermenegildo", "Strega" } });
        partita.protezioneStrega(nomeMegera);
        return partita;
    }

    private static Partita[] getPartiteSenzaProgenie()
    {
        return new Partita[]
        {
            new Partita(new String[][] { { "Aurora", "Capo branco" }, { "Giulia", "Nosferatu" } }),
            new Partita(new String[][] { { "Pino", "Capo branco" }, { "Dino", "Assassino" }, { "Morgan", "Guardia" } }),
            new Partita(new String[][] { { "Francesca", "Lupo del branco" }, { "Ermenegildo", "Assassino" }, { "Bugo", "Altra guardia" } }),
            new Partita(new String[][] { { "Pino", "Giovane lupo" }, { "Adam", "Assassino" }, { "Rosario", "Guardia" } }),
            new Partita(new String[][] { { "Matteo", "Lupo reietto" }, { "Omar", "Assassino" }, { "Amedeo", "Altra guardia" } }),
            new Partita(new String[][] { { "Saverio", "Capo branco" }, { "Desmond", "Assassino" }, { "Emanuela", "Guardia" } }),
            new Partita(new String[][] { { "Paola", "Lupo solitario" }, { "Paolo", "Assassino" }, { "Valeria", "Altra guardia" } }),
            new Partita(new String[][] { { "Anna", "Capo branco" }, { "Romana", "Traditore" } }),
            new Partita(new String[][] { { "Fabrizio", "Lupo del branco" }, { "Paola", "Traditore" } }),
            new Partita(new String[][] { { "Anna", "Giovane lupo" }, { "Romana", "Traditore" } }),
            new Partita(new String[][] { { "Ezio", "Lupo reietto" }, { "Enzo", "Traditore" } }),
            new Partita(new String[][] { { "Claudia", "Lupo solitario" }, { "Massimo", "Traditore" } }),
            new Partita(new String[][] { { "John", "Vampiro" }, { "Jack", "Ghoul" } }),
            new Partita(new String[][] { { "Hal", "Nosferatu" }, { "Guy", "Ghoul" } }),
            new Partita(new String[][] { { "Ilaria", "Peccatore" }, { "Kamala", "Posseduto" } }),
            new Partita(new String[][] { { "Selvaggia", "Negromante" }, { "Camilla", "Assassino" }, { "Valentina", "Guardia" } }),
            new Partita(new String[][] { { "Edoardo", "Contadino mostro" }, { "Giorgia", "Assassino" }, { "Jolanda", "Altra guardia" } })
        };
    }

    private static Partita[] getPartiteConProgenie()
    {
        Partita[] partite = new Partita[8];
        String[] nomiVittime = { "Dario", "Elena", "Alessandro", "Giuseppina", "Giulia", "Aurora", "Dino", "Sandra", "John", "Jack" };
        partite[0] = getPartitaConAttaccoVampiro(new String[][] { { "Mario", "Vampiro" }, { nomiVittime[0], "Giullare" } }, nomiVittime[0]);
        String nomeVampiro = "Alberto";
        partite[1] = getPartitaConAttaccoVampiroEliminato
        (
            nomeVampiro, new String[][] { { nomiVittime[1], "Peccatore" }, { nomiVittime[2], "Pazzo" }, { nomeVampiro, "Vampiro" } },
            nomiVittime[1], nomiVittime[2]
        );
        partite[2] = getPartitaConAttaccoVampiro
        (
            new String[][] { { "Michela", "Vampiro" }, { nomiVittime[3], "Pazzo" }, { "Maria", "Assassino" } }, nomiVittime[3]
        );
        partite[3] = getPartitaConAttaccoVampiro
        (
            new String[][] { { "Michela", "Vampiro" }, { nomiVittime[3], "Pazzo" }, { "Maria", "Assassino" }, { "Adamo", "Ghoul" } }, nomiVittime[3]
        );
        String[] tipoLupo = { "Capo branco", "Lupo del branco" };
        partite[4] = getPartitaConAttaccoNosferatu
        (
            tipoLupo[0], new String[][] { { nomiVittime[4], tipoLupo[0] }, { nomiVittime[5], "Angelo custode" }, { "Emma", "Nosferatu" } },
            nomiVittime[5], nomiVittime[4]
        );
        partite[5] = getPartitaConAttaccoNosferatu
        (
            tipoLupo[0],
            new String[][] { { nomiVittime[4], tipoLupo[0] }, { nomiVittime[5], "Angelo custode" }, { "Emma", "Nosferatu" }, { "Eva", "Ghoul" } },
            nomiVittime[5], nomiVittime[4]
        );
        partite[6] = getPartitaConAttaccoNosferatu
        (
            tipoLupo[1],
            new String[][]
            {
                { nomiVittime[6], tipoLupo[1] }, { nomiVittime[7], "Oratore" }, { "Gaia", "Nosferatu" }, { "Leo", "Assassino" }
            },
            nomiVittime[7], nomiVittime[6]
        );
        String nomeNosferatu = "Annalisa";
        partite[7] = getPartitaConAttaccoNosferatuEliminato
        (
            tipoLupo[1],
            new String[][] { { nomiVittime[8], tipoLupo[1] }, { nomiVittime[9], "Borgomastro" }, { nomeNosferatu, "Nosferatu" } },
            nomiVittime[9], nomiVittime[9], nomeNosferatu
        );
        return partite;
    }

    private static Partita getPartitaConAttaccoNosferatuEliminato
    (
        String tipoLupo, String[][] ruoli, String nomeVittima, String nomeLupo, String nomeNosferatu
    )
    {
        Partita partita = getPartitaConAttaccoNosferatu(tipoLupo, ruoli, nomeVittima, nomeLupo);
        partita.incrementaVoti(nomeNosferatu, 2);
        partita.terminaVotazioni();
        partita.incrementaVoti(nomeNosferatu, 2);
        partita.terminaBallottaggio();
        return partita;
    }

    private static Partita getPartitaConAttaccoNosferatu
    (
        String tipoLupo, String[][] ruoli, String nomeVittima, String nomeLupo
    )
    {
        Partita partita = new Partita(ruoli);
        partita.attaccoLupi(tipoLupo, nomeVittima);
        partita.progenizzazioneNosferatu(nomeVittima);
        partita.incrementaVoti(nomeLupo, 2);
        partita.terminaVotazioni();
        partita.incrementaVoti(nomeLupo, 2);
        partita.terminaBallottaggio();
        return partita;
    }

    private static Partita getPartitaConAttaccoVampiroEliminato
    (
        String nomeVampiro, String[][] ruoli, String... nomiVittime
    )
    {
        Partita partita = getPartitaConAttaccoVampiro(ruoli, nomiVittime);
        partita.incrementaVoti(nomeVampiro, 2);
        partita.terminaVotazioni();
        partita.incrementaVoti(nomeVampiro, 2);
        partita.terminaBallottaggio();
        return partita;
    }

    private static Partita getPartitaConAttaccoVampiro(String[][] ruoli, String... nomiVittime)
    {
        Partita partita = new Partita(ruoli);
        for(String nomeVittima : nomiVittime) partita.attaccoVampiro(nomeVittima);
        return partita;
    }

    private void verificaEsitoPartita(Partita partita, EsitoPartita esito)
    {
        doCallRealMethod().when(ruolo).getEsitoPartita(partita);
        assertThat(ruolo.getEsitoPartita(partita)).isEqualTo(esito);
    }

}