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
    public void testMessaggioErrore(String nomeRuoloVittima, String nomeRuoloProgenizzatore, String messaggioErrore)
    {
        EccezioneMorteProgenizzatoreConAngeloCustode eccezione = new EccezioneMorteProgenizzatoreConAngeloCustode
        (
            nomeRuoloVittima, "Giuliano", "Luca", nomeRuoloProgenizzatore, "Michele"
        );
        assertThat(eccezione.getMessage()).isEqualTo(messaggioErrore);
    }

    private static Stream<Arguments> getEsempiMessaggiErrore()
    {
        String[][] argomenti =
        {
            {
                "Capo branco", "Vampiro",
                "Impossibile vampirizzare il Capo branco (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) della sua morte."
            },
            {
                "Lupo del branco", "Vampiro",
                "Impossibile vampirizzare il Lupo del branco (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) della sua " +
                "morte."
            },
            {
                "Giovane lupo", "Vampiro",
                "Impossibile vampirizzare il Giovane lupo (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) della sua " +
                "morte."
            },
            {
                "Lupo reietto", "Vampiro",
                "Impossibile vampirizzare il Lupo reietto (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) della sua morte."
            },
            {
                "Lupo solitario", "Vampiro",
                "Impossibile vampirizzare il Lupo solitario (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) della sua " +
                "morte."
            },
            {
                "Cacciatore di vampiri", "Vampiro",
                "Impossibile vampirizzare il Cacciatore di vampiri (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) " +
                "della sua morte."
            },
            {
                "Contadino mostro", "Vampiro",
                "Impossibile vampirizzare il Contadino mostro (Giuliano).\nAvvisa l'Angelo custode (Luca) del Vampiro Amato (Michele) della " +
                "sua morte."
            },
            {
                "Capo branco", "Nosferatu",
                "Impossibile progenizzare il Capo branco (Giuliano).\nAvvisa l'Angelo custode (Luca) del Nosferatu Amato (Michele) della " +
                "sua morte."
            },
            {
                "Lupo del branco", "Nosferatu",
                "Impossibile progenizzare il Lupo del branco (Giuliano).\nAvvisa l'Angelo custode (Luca) del Nosferatu Amato (Michele) della " +
                "sua morte."
            },
            {
                "Giovane lupo", "Nosferatu",
                "Impossibile progenizzare il Giovane lupo (Giuliano).\nAvvisa l'Angelo custode (Luca) del Nosferatu Amato (Michele) della sua " +
                "morte."
            },
            {
                "Lupo reietto", "Nosferatu",
                "Impossibile progenizzare il Lupo reietto (Giuliano).\nAvvisa l'Angelo custode (Luca) del Nosferatu Amato (Michele) della " +
                "sua morte."
            },
            {
                "Lupo solitario", "Nosferatu",
                "Impossibile progenizzare il Lupo solitario (Giuliano).\nAvvisa l'Angelo custode (Luca) del Nosferatu Amato (Michele) della " +
                "sua morte."
            },
            {
                "Cacciatore di vampiri", "Nosferatu",
                "Impossibile progenizzare il Cacciatore di vampiri (Giuliano).\nAvvisa l'Angelo custode (Luca) del Nosferatu Amato " +
                "(Michele) della sua morte."
            },
            {
                "Contadino mostro", "Nosferatu",
                "Impossibile progenizzare il Contadino mostro (Giuliano).\nAvvisa l'Angelo custode (Luca) del Nosferatu Amato (Michele) " +
                "della sua morte."
            }
        };
        List<Arguments> lista = new ArrayList<>();
        for(String[] coppia : argomenti) lista.add(Arguments.of(coppia[0], coppia[1], coppia[2]));
        return lista.stream();
    }

}