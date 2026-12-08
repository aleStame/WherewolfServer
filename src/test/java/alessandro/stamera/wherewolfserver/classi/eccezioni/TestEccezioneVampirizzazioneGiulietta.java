package alessandro.stamera.wherewolfserver.classi.eccezioni;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public final class TestEccezioneVampirizzazioneGiulietta
{

    @Test public void testMessaggioErrore()
    {
        String messaggioErrore = "A seguito della vampirizzazione di Giulietta (Luca), Paolo non è più Romeo.";
        assertThat(new EccezioneVampirizzazioneGiulietta("Luca", "Paolo").getMessage()).isEqualTo(messaggioErrore);
    }

}