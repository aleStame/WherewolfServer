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

}