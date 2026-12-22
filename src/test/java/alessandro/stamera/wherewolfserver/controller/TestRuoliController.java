package alessandro.stamera.wherewolfserver.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

public class TestRuoliController
{

    private RuoliController controller;

    @BeforeEach public void setUp() { controller = new RuoliController(); }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, Villaggio", "Angelo custode, Amanti", "Assassino, Criminali", "Azzeccagarbugli, Città", "Bardo, Villaggio",
            "Becchino, Villaggio", "Bocca di rosa, Città", "Boia, Inquisizione", "Borgomastro, Città", "Bracconiere, Villaggio",
            "Cacciatore, Villaggio", "Cacciatore di vampiri, Villaggio", "Capo branco, Lupi del branco", "Capo gilda, Criminali",
            "Cappuccetto rosso, Villaggio", "Contadino eroe, Villaggio", "Contadino discendente dei lupi, Villaggio", "Contadino mostro, Villaggio",
            "Contadino normale, Villaggio", "Eremita, Villaggio", "Ghoul, -", "Giovane lupo, Lupi del branco", "Giulietta, Amanti", "Giullare, -",
            "Goblin, -", "Guardia, Villaggio", "Guardia corrotta, Criminali", "Guaritore, Villaggio", "Inquisitore, Inquisizione",
            "Ladra, Criminali", "Leprecauno, -", "Lupo del branco, Lupi del branco", "Lupo reietto, Lupi del branco",
            "Lupo solitario, Lupo solitario", "Mago, Villaggio", "Medium, Villaggio", "Megera, -", "Mercante, Città", "Monaco, Villaggio",
            "Negromante, Negromante", "Nonna, Villaggio", "Nosferatu, Nosferatu", "Oratore, Città", "Oste, Villaggio", "Pazzo, -",
            "Peccatore, Villaggio", "Posseduto, Posseduto", "Prete, Villaggio", "Sidhe, -", "Spia, Criminali", "Strega, Villaggio",
            "Sensitiva, Villaggio", "Templare, Inquisizione", "Traditore, -", "Vampiro, Vampiro", "Veggente, Villaggio", "Viaggiatore, -"
        }
    )
    public void testStringaFazione(String nomeRuolo, String stringaFazione)
    {
        assertThat(controller.getFazione(nomeRuolo)).isEqualTo(stringaFazione);
    }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, Bianca", "Angelo custode, Bianca", "Assassino, Nera", "Azzeccagarbugli, Bianca", "Bardo, Bianca", "Becchino, Bianca",
            "Bocca di rosa, Nera", "Boia, Nera", "Borgomastro, Bianca", "Bracconiere, Bianca", "Cacciatore, Bianca",
            "Cacciatore di vampiri, Bianca", "Capo branco, Nera", "Capo gilda, Bianca", "Cappuccetto rosso, Bianca", "Contadino eroe, Bianca",
            "Contadino discendente dei lupi, Bianca", "Contadino mostro, Bianca", "Contadino normale, Bianca", "Eremita, Bianca", "Ghoul, Bianca",
            "Giovane lupo, Nera", "Giulietta, Bianca", "Giullare, Bianca", "Goblin, Nera", "Guardia, Bianca", "Guardia corrotta, Nera",
            "Guaritore, Bianca", "Inquisitore, Bianca", "Ladra, Bianca", "Leprecauno, Bianca", "Lupo del branco, Nera", "Lupo reietto, Nera",
            "Lupo solitario, Nera", "Mago, Bianca", "Medium, Bianca", "Megera, Nera", "Mercante, Bianca", "Monaco, Bianca", "Negromante, Nera",
            "Nonna, Bianca", "Nosferatu, Nera", "Oratore, Bianca", "Oste, Bianca", "Pazzo, Bianca", "Peccatore, Nera", "Posseduto, Nera",
            "Prete, Bianca", "Sidhe, Bianca", "Spia, Bianca", "Strega, Bianca", "Sensitiva, Bianca", "Templare, Bianca", "Traditore, Bianca",
            "Vampiro, Nera", "Veggente, Bianca", "Viaggiatore, Bianca"
        }
    )
    public void testAura(String nomeRuolo, String aura) { assertThat(controller.getAura(nomeRuolo)).isEqualTo(aura); }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, 2", "Angelo custode, 2", "Assassino, 2", "Azzeccagarbugli, 2", "Bardo, 1", "Becchino, 3", "Bocca di rosa, 2", "Boia, 3",
            "Borgomastro, 2", "Bracconiere, 3", "Cacciatore, 1", "Cacciatore di vampiri, 2", "Capo branco, 1", "Capo gilda, 2",
            "Cappuccetto rosso, 1", "Contadino eroe, 1", "Contadino discendente dei lupi, 1", "Contadino mostro, 1", "Contadino normale, 1",
            "Eremita, 1", "Ghoul, 2", "Giovane lupo, 3", "Giulietta, 2", "Giullare, 1", "Goblin, 1", "Guardia, 2", "Guardia corrotta, 2",
            "Guaritore, 1", "Inquisitore, 3", "Ladra, 2", "Leprecauno, 1", "Lupo del branco, 1", "Lupo reietto, 3", "Lupo solitario, 3", "Mago, 1",
            "Medium, 1", "Megera, 3", "Mercante, 2", "Monaco, 1", "Negromante, 3", "Nonna, 1", "Nosferatu, 3", "Oratore, 2", "Oste, 1", "Pazzo, 1",
            "Peccatore, 1", "Posseduto, 3", "Prete, 1", "Sidhe, 1", "Spia, 2", "Strega, 1", "Sensitiva, 1", "Templare, 3", "Traditore, 1",
            "Vampiro, 2", "Veggente, 1", "Viaggiatore, 3"
        }
    )
    public void testLune(String nomeRuolo, int lune) { assertThat(controller.getLune(nomeRuolo)).isEqualTo(lune); }

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, false", "Angelo custode, false", "Assassino, false", "Azzeccagarbugli, false", "Bardo, false", "Becchino, false",
            "Bocca di rosa, false", "Boia, false", "Borgomastro, false", "Bracconiere, false", "Cacciatore, false", "Cacciatore di vampiri, false",
            "Capo branco, false", "Capo gilda, false", "Cappuccetto rosso, false", "Contadino eroe, false", "Contadino discendente dei lupi, false",
            "Contadino mostro, false", "Contadino normale, false", "Eremita, false", "Ghoul, false", "Giovane lupo, false", "Giulietta, false",
            "Giullare, false", "Goblin, true", "Guardia, false", "Guardia corrotta, false", "Guaritore, true", "Inquisitore, false", "Ladra, false",
            "Leprecauno, true", "Lupo del branco, false", "Lupo reietto, false", "Lupo solitario, false", "Mago, true", "Medium, true",
            "Megera, true", "Mercante, false", "Monaco, false", "Negromante, true", "Nonna, false", "Nosferatu, false", "Oratore, false",
            "Oste, false", "Pazzo, false", "Peccatore, false", "Posseduto, false", "Prete, false", "Sidhe, true", "Spia, false", "Strega, true",
            "Sensitiva, true", "Templare, false", "Traditore, false", "Vampiro, false", "Veggente, true", "Viaggiatore, false"
        }
    )
    public void testMistico(String nomeRuolo, boolean mistico) { assertThat(controller.isMistico(nomeRuolo)).isEqualTo(mistico); }

}