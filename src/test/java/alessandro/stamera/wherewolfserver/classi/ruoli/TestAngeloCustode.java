package alessandro.stamera.wherewolfserver.classi.ruoli;

import alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita;
import alessandro.stamera.wherewolfserver.classi.gestione_partita.Partita;
import alessandro.stamera.wherewolfserver.classi.ruoli.classi_generiche.Ruolo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita.SCONFITTA;
import static alessandro.stamera.wherewolfserver.classi.attributi_ruolo.EsitoPartita.VITTORIA;
import static alessandro.stamera.wherewolfserver.classi.gestione_partita.Partita.FACTORY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestAngeloCustode
{

    private static final String NOME = "Angelo custode";

    private Ruolo ruolo;

    @BeforeEach public void setUp() { ruolo = FACTORY.getRuolo(NOME); }

    @Test public void testNome() { verificaStringa(ruolo.getNome(), NOME); }

    @Test public void testDescrizione()
    {
        String soluzione =
            "La prima notte indica un giocatore, l'Amato, che viene avvisato. Se quel giocatore dovesse essere accusato, l'Angelo custode sarà " +
            "accusato al suo posto. Se dovesse essere attaccato e ucciso durante la notte, sarà invece attaccato, avvisato e ucciso l'Angelo " +
            "custode.";
        verificaStringa(ruolo.getDescrizione(), soluzione);
    }

    @Test public void testAngeloCustode() { verificaVero(ruolo.isAngeloCustode()); }

    @Test public void testGiulietta() { verificaFalso(ruolo.isGiulietta()); }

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
    public void testVittoria(String nomeRuolo)
    {
        String nome = "Ezio";
        Partita partita = new Partita(new String[][] { { "Cesare", "Angelo custode" }, { nome, nomeRuolo } });
        partita.segnalazioneAngeloCustode(nome);
        verificaEsitoPartita(partita, VITTORIA);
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
    public void testVittoriaAngeloCustodeEliminato(String nomeRuolo)
    {
        String nome = "Ezio", nomeAngelo = "Cesare";
        Partita partita = new Partita(new String[][] { { nomeAngelo, "Angelo custode" }, { nome, nomeRuolo } });
        partita.segnalazioneAngeloCustode(nome);
        partita.incrementaVoti(nomeAngelo, 2);
        partita.terminaVotazioni();
        partita.incrementaVoti(nomeAngelo, 2);
        partita.terminaBallottaggio();
        verificaEsitoPartita(partita, VITTORIA);
    }

    @ParameterizedTest @MethodSource("getEsempiPartitaPersa")
    public void testSconfitta(Partita partita) { verificaEsitoPartita(partita, SCONFITTA); }

    @Test public void testConsigliGioco()
    {
        String messaggio =
            "La vostra partita sarà interamente concentrata sul giocatore che scegliete di proteggere. La vostra abilità gli darà una seconda " +
            "possibilità nel caso che venga attaccato o Accusato, ma la protezione migliore che potrete dargli sarà quella di rafforzare la sua " +
            "credibilità durante il giorno.\nChe poi sia un villico, un Criminale o una Creatura dell’Ombra poco importa. Ricordate che, avendo " +
            "il doppio di possibilità di essere Accusati, presto anche voi dovrete crearvi un alibi, in quanto, se diceste chi siete la vostra " +
            "credibilità verso chi state proteggendo sarebbe del tutto compromessa.";
        verificaStringa(ruolo.getConsigli(), messaggio);
    }

    private void verificaVero(boolean valore) { assertThat(valore).isTrue(); }

    private void verificaEsitoPartita(Partita partita, EsitoPartita esito)
    {
        assertThat(ruolo.getEsitoPartita(partita)).isEqualTo(esito);
    }

    private static Stream<Arguments> getEsempiPartitaPersa()
    {
        return Stream.of
        (
            Arguments.of(getEsempioPartitaSenzaAmato()), Arguments.of(getEsempioPartitaViaggio()),
            Arguments.of(getPartitaSeiGiocatoriViaggiatoreAmatoNonEliminatoSconfitto()), Arguments.of(getPartitaSetteGiocatoriViaggiatoreAmato()),
            Arguments.of(getPartitaSeiGiocatoriViaggiatoreAmatoEliminatoSconfitto())
        );
    }

    private static Partita getPartitaSeiGiocatoriViaggiatoreAmatoNonEliminatoSconfitto()
    {
        String nomeViaggiatore = "Buffy";
        String[][] giocatori =
        {
            { nomeViaggiatore, "Viaggiatore" }, { "Oz", "Capo branco" }, { "Spike", "Assassino" }, { "Nathan", "Prete" }, { "Xander", "Guardia" },
            { "Willow", "Angelo custode" }
        };
        Partita partita = new Partita(giocatori);
        partita.segnalazioneAngeloCustode(nomeViaggiatore);
        partita.terminaNotte();
        return partita;
    }

    private static Partita getPartitaSetteGiocatoriViaggiatoreAmato()
    {
        String nomeAssassino = "Spike", tipoLupo = "Capo branco", nomeMedium = "Giles", nomeViaggiatore = "Buffy";
        String[][] giocatori =
        {
            { nomeViaggiatore, "Viaggiatore" }, { "Oz", tipoLupo }, { nomeAssassino, "Assassino" }, { "Nathan", "Prete" }, { "Xander", "Guardia" },
            { "Willow", "Angelo custode" }, { nomeMedium, "Medium" }
        };
        Partita partita = new Partita(giocatori);
        int numeroVoti = 6;
        partita.segnalazioneAngeloCustode(nomeViaggiatore);
        partita.incrementaVoti(nomeAssassino, numeroVoti);
        partita.terminaVotazioni();
        partita.incrementaVoti(nomeAssassino, numeroVoti);
        partita.terminaBallottaggio();
        partita.attaccoLupi(tipoLupo, nomeMedium);
        partita.terminaNotte();
        partita.terminaNotte();
        return partita;
    }

    private static Partita getEsempioPartitaSenzaAmato()
    {
        return new Partita(new String[][] { { "Antonio", "Boia" }, { "Sebastiano", "Templare" } });
    }

    private static Partita getEsempioPartitaViaggio()
    {
        Partita partita = mock(Partita.class);
        when(partita.isViaggioPartito()).thenReturn(true);
        when(partita.isViaggiatoreAmato()).thenReturn(true);
        return partita;
    }

    private void verificaStringa(String valore, String soluzione) { assertThat(valore).isEqualTo(soluzione); }

    private void verificaFalso(boolean valore) { assertThat(valore).isFalse(); }

    private static Partita getPartitaSeiGiocatoriViaggiatoreAmatoEliminatoSconfitto()
    {
        String nomeViaggiatore = "Buffy";
        String[][] giocatori =
        {
            { nomeViaggiatore, "Viaggiatore" }, { "Oz", "Capo branco" }, { "Spike", "Assassino" }, { "Nathan", "Prete" }, { "Xander", "Guardia" },
            { "Willow", "Angelo custode" }
        };
        Partita partita = new Partita(giocatori);
        partita.segnalazioneAngeloCustode(nomeViaggiatore);
        String messaggioErrore =
            "L'attacco dell'amato (Buffy) da parte dell'Assassino (Spike) causa la morte del suo Angelo custode (Willow).\nAvvisa Willow " +
            "dell'attacco subito.";
        assertThatIllegalStateException().isThrownBy(() -> partita.attaccoAssassino(nomeViaggiatore)).withMessage(messaggioErrore);
        partita.terminaNotte();
        return partita;
    }

}