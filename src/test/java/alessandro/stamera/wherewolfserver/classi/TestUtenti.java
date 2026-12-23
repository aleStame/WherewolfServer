package alessandro.stamera.wherewolfserver.classi;

import alessandro.stamera.wherewolfserver.repository.UtenteRepository;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

@SpringBootTest public final class TestUtenti
{

    @Autowired private UtenteRepository repo;

    @Autowired private PasswordEncoder encoder;

    @Autowired private Utenti utenti;

    @Test public void loginNonRiuscito()
    {
        registrazione("andrea", "pwdsbagliata");
        assertThat(login("utentefinto", "pwdfinta")).isFalse();
    }

    @Test public void loginRiuscito()
    {
        String username = "andrea", password = "andrea1998";
        registrazione(username, password);
        assertThat(login(username, password)).isTrue();
    }

    @Test public void registrazioneRiuscita()
    {
        verificaNoEccezione(() -> registrazione("pinuccio", "pwdpinuccio"));
    }

    @Test public void registrazioneNonRiuscita()
    {
        registrazione("marco", "passworddimarco");
        verificaEccezione(() -> registrazione("marco", "passworddimarco"), "ERRORE!!! Nome utente già inserito");
    }

    @Test public void testCambioPasswordRiuscito()
    {
        registrazione("marco", "passwordsecret");
        verificaNoEccezione(() -> cambioPassword("marco", "passwordsecret", "newpwd"));
    }

    @ParameterizedTest @CsvSource
    (
        {
            "bruce, batmanbeyond, batmanbeyond, ERRORE!!! Password uguale alla precedente",
            "andrea, skibidiboppi, ped32312231, ERRORE!!! Inserire la password attuale corretta"
        }
    )
    public void cambioPasswordNonRiuscito(String username, String vecchiaPassword, String nuovaPassword, String risultato)
    {
        registrazione(username, "batmanbeyond");
        verificaEccezione(() -> cambioPassword(username, vecchiaPassword, nuovaPassword), risultato);
        repo.deleteAll();
    }

    @Test public void disiscrizioneRiuscita()
    {
        registrazione("andrea", "andrea1998");
        verificaNoEccezione(() -> disiscrizione("andrea", "andrea1998"));
    }

    @ParameterizedTest
    @CsvSource({ "marco, passwordcasual, ERRORE!!! Inserire la password corretta", "sulpicio, batmanbeyond, ERRORE!!! Utente non esistente" })
    public void disiscrizioneNonRiuscita(String username, String password, String risultato)
    {
        registrazione("marco", "passworddimarco");
        verificaEccezione(() -> disiscrizione(username, password), risultato);
        repo.deleteAll();
    }

    @AfterEach public void svuotaDatabase() { repo.deleteAll(); }

    private boolean login(String username, String password) { return utenti.login(username, password); }

    public void verificaNoEccezione(ThrowingCallable operazione) { assertThatNoException().isThrownBy(operazione); }

    public void verificaEccezione(ThrowingCallable operazione, String risultato)
    {
        assertThatIllegalArgumentException().isThrownBy(operazione).withMessage(risultato);
    }

    private void registrazione(String username, String password) { utenti.registrazione(username, password); }

    private void cambioPassword(String username, String vecchiaPassword, String nuovaPassword)
    {
        utenti.cambioPassword(username, vecchiaPassword, nuovaPassword);
    }

    private void disiscrizione(String username, String password) { utenti.disiscrizione(username, password); }

}