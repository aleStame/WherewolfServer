package alessandro.stamera.wherewolfserver.classi.eccezioni;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public final class TestEccezioneRogoSaltato
{

    @Test public void testMessaggioErrore()
    {
        String messaggioErrore = "Il Villaggio non ha trovato accordo su chi mandare al rogo: non viene bruciato nessuno!";
        assertThat(new EccezioneRogoSaltato().getMessage()).isEqualTo(messaggioErrore);

    }

}