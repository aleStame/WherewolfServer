package alessandro.stamera.wherewolfserver.classi.eccezioni;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public final class TestEccezioneMorteProgenizzatoreConAngeloCustode
{

    @ParameterizedTest @CsvSource
    (
        {
            "'Capo branco', 'Impossibile vampirizzare il Capo branco (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) " +
            "della sua morte.'",
            "'Lupo del branco', 'Impossibile vampirizzare il Lupo del branco (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato " +
            "(Michele) della sua morte.'",
            "'Lupo reietto', 'Impossibile vampirizzare il Lupo reietto (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) " +
            "della sua morte.'",
            "'Lupo solitario', 'Impossibile vampirizzare il Lupo solitario (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato " +
            "(Michele) della sua morte.'",
            "'Cacciatore di vampiri', 'Impossibile vampirizzare il Cacciatore di vampiri (Giuliano).\nAvvisa il Vampiro (Michele) della sua " +
            "morte.'",
            "'Contadino mostro', 'Impossibile vampirizzare il Capo branco (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele)" +
            " della sua morte.'"
        }
    )
    public void testMessaggioErrore(String nomeRuoloVittima, String messaggioErrore)
    {
        EccezioneMorteProgenizzatoreConAngeloCustode eccezione =
            new EccezioneMorteProgenizzatoreConAngeloCustode(nomeRuoloVittima, "Giuliano", "Vampiro", "Michele");
        assertThat(eccezione.getMessage()).isEqualTo(messaggioErrore);
    }

}