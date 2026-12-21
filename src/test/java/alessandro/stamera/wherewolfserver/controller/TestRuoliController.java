package alessandro.stamera.wherewolfserver.controller;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class TestRuoliController
{

    @ParameterizedTest @CsvSource
    (
        {
            "Altra guardia, Villaggio", "Angelo custode, Amanti", "Assassino, Criminali", "Azzeccagarbugli, Città", "Bardo, Villaggio",
            "Becchino, Villaggio", "Bocca di rosa, Città", "Boia, Inquisizione", "Borgomastro, Città", "Bracconiere, Villaggio",
            "Cacciatore, Villaggio", "Cacciatore di vampiri, Villaggio", "Capo branco, Lupo del branco", "Capo gilda, Criminali",
            "Cappuccetto rosso, Villaggio", "Contadino eroe, Villaggio", "Contadino discendente dei lupi, Villaggio", "Contadino mostro, Villaggio",
            "Contadino normale, Villaggio", "Eremita, Villaggio", "Ghoul, -", "Giovane lupo, Lupi del branco", "Giulietta, Amanti", "Giullare, -",
            "Goblin, -", "Guardia, Villaggio", "Guardia corrotta, Criminali", "Guaritore, Villaggio", "Inquisitore, Inquisizione",
            "Ladra, Criminali", "Leprecauno, -", "Lupo del branco, Lupi del branco", "Lupo reietto, Lupi del branco",
            "Lupo solitario, Lupo solitario", "Mago, Villaggio", "Medium, Villaggio", "Megera, -", "Mercante, Città", "Monaco, Villaggio",
            "Negromante, Negromante", "Nonna, Villaggio", "Nosferatu, Nosferatu", "Oratore, Città", "Oste, Villaggio", "Pazzo, -",
            "Peccatore, Villaggio", "Posseduto, Posseduto", "Prete, Villaggio", "Sidhe, -", "Spia, Criminali", "Strega, Villaggio",
            "Sensitiva, Villaggio", "Templare, Inquisizione", "Traditore, -", "Vampiro, Vampiro", "Veggente, Veggente", "Viaggiatore, -"
        }
    )
    public void testStringaFazione(String nomeRuolo, String stringaFazione)
    {
        assertThat(new RuoliController().getFazione(nomeRuolo)).isEqualTo(stringaFazione);
    }

}