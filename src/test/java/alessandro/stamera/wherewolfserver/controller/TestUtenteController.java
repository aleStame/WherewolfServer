package alessandro.stamera.wherewolfserver.controller;

import alessandro.stamera.wherewolfserver.repository.UtenteRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest public final class TestUtenteController
{

    @Autowired private UtenteController controller;

    @Autowired private UtenteRepository repo;

    @ParameterizedTest @CsvSource({ "andrea, andrea1998", "marco, passwordsecret" })
    public void loginCorretto(String username, String password)
    {
        assertThat(controller.registrazione(username, password)).isEqualTo("Registrazione avvenuta correttamente");
        assertThat(controller.login(username, password, new MockHttpSession()).getBody()).isEqualTo("Login eseguito correttamente");
    }

    @Test public void loginNonRiuscito()
    {
        assertThat(controller.login("andrea", "pwdsbagliata", new MockHttpSession()).getBody())
            .isEqualTo("ERRORE!!! Username o password errate");
    }

    @Test public void registrazione()
    {
        String username = "Marco", password = "passworddimarco";
        assertThat(controller.registrazione(username, password)).isEqualTo("Registrazione avvenuta correttamente");
        assertThat(controller.registrazione(username, "nonloso")).isEqualTo("ERRORE!!! Nome utente già inserito");
    }

    @ParameterizedTest @CsvSource
    (
        {
            "elia, passwordsecret, newpwd, Password cambiata correttamente",
            "bruce, batmanbeyond, batmanbeyond, ERRORE!!! Password uguale alla precedente",
            "andrea, skibidiboppi, ped32312231, ERRORE!!! Inserire la password attuale corretta"
        }
    )
    public void cambioPassword(String username, String vecchiaPassword, String nuovaPassword, String risultato)
    {
        assertThat(controller.registrazione("elia", "passwordsecret")).isEqualTo("Registrazione avvenuta correttamente");
        assertThat(controller.registrazione("bruce", "batmanbeyond")).isEqualTo("Registrazione avvenuta correttamente");
        assertThat(controller.registrazione("andrea", "randompwd")).isEqualTo("Registrazione avvenuta correttamente");
        assertThat(controller.cambioPassword(username, vecchiaPassword, nuovaPassword)).isEqualTo(risultato);
        repo.deleteAll();
    }

    @AfterEach public void svuotaDatabase() { repo.deleteAll(); }

    /*@ParameterizedTest @CsvSource
    (
        {
            "andrea, andrea1998, Disiscrizione avvenuta correttamente", "marco, passwordcasual, ERRORE!!! Inserire la password corretta",
            "sulpicio, batmanbeyond, ERRORE!!! Utente non esistente", "sigismondo, pwdfantasiosa, ERRORE!!! Utente non esistente"
        }
    )
    public void disiscrizione(String username, String password, String risultato) throws Exception
    {
        controllaRisultato(post("/utenti/disiscrizione?username=" + username + "&password=" + password), risultato);
    }*/

}