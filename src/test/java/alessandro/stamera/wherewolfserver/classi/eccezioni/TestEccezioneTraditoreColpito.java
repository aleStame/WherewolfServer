package alessandro.stamera.wherewolfserver.classi.eccezioni;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public final class TestEccezioneTraditoreColpito
{

    @Test public void testMessaggioErrore()
    {
        String soluzione = "I Lupi hanno deciso di attaccare il Traditore (Enrico).\nEnrico si sveglia e riconosce i Lupi.";
        assertThat(new EccezioneTraditoreColpito("Enrico").getMessage()).isEqualTo(soluzione);
    }

}