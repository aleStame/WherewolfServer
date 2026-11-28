package alessandro.stamera.wherewolfserver.classi.eccezioni;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.stream.Stream;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

public final class TestEccezioneMorteProgenizzatoreConAngeloCustode
{

    @ParameterizedTest @MethodSource("getEsempiMessaggiErrore")
    public void testMessaggioErrore(String nomeRuoloVittima, String messaggioErrore)
    {
        EccezioneMorteProgenizzatoreConAngeloCustode eccezione = new EccezioneMorteProgenizzatoreConAngeloCustode
        (
            nomeRuoloVittima, "Giuliano", "Luca", "Vampiro", "Michele"
        );
        assertThat(eccezione.getMessage()).isEqualTo(messaggioErrore);
    }

    private static Stream<Arguments> getEsempiMessaggiErrore()
    {
        String[][] argomenti =
        {
            {
                "Capo branco",
                "Impossibile vampirizzare il Capo branco (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) della sua morte."
            },
            {
                "Lupo del branco",
                "Impossibile vampirizzare il Lupo del branco (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) della sua " +
                "morte."
            },
            {
                "Lupo reietto",
                "Impossibile vampirizzare il Lupo reietto (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) della sua morte."
            },
            {
                "Lupo solitario",
                "Impossibile vampirizzare il Lupo solitario (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) della sua " +
                "morte."
            },
            {
                "Cacciatore di vampiri",
                "Impossibile vampirizzare il Cacciatore di vampiri (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) " +
                "della sua morte."
            },
            {
                "Contadino mostro",
                "Impossibile vampirizzare il Contadino mostro (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) della " +
                "sua morte."
            }
        };
        List<Arguments> lista = new ArrayList<>();
        for(String[] coppia : argomenti) lista.add(Arguments.of(coppia[0], coppia[1]));
        return lista.stream();
    }

}