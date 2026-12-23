package alessandro.stamera.wherewolfserver.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

public final class TestUtente
{
    private static final String ESEMPIO_USERNAME = "alessandro", ESEMPIO_PASSWORD = "passwordsupersegreta";

    private Utente esempio;

    @BeforeEach public void setUp() { esempio = new Utente(ESEMPIO_USERNAME, ESEMPIO_PASSWORD); }

    @Test public void username() { assertThat(esempio.getUsername()).isEqualTo(ESEMPIO_USERNAME); }

    @Test public void cambioPasswordRiuscito() { assertThatNoException().isThrownBy(() -> esempio.cambiaPassword("nuovapassword")); }

    @Test public void controlloPasswordGiusta() { controllaCondizioneVera(controlloPassword("passwordsupersegreta")); }

    @Test public void controlloPasswordErrata() { controllaCondizioneFalsa(controlloPassword("passwordcasuale")); }

    private void controllaCondizioneVera(boolean condizione) { assertThat(condizione).isTrue(); }

    private void controllaCondizioneFalsa(boolean condizione) { assertThat(condizione).isFalse(); }

    private boolean controlloPassword(String password) { return esempio.controlloPassword(password); }

}