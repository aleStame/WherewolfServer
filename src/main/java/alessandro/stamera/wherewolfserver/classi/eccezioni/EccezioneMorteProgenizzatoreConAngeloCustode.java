package alessandro.stamera.wherewolfserver.classi.eccezioni;

public final class EccezioneMorteProgenizzatoreConAngeloCustode extends IllegalStateException
{

    public EccezioneMorteProgenizzatoreConAngeloCustode
    (
        String nomeRuoloVittima, String nomeVittima, String nomeAngeloCustode, String nomeRuoloProgenizzatore, String nomeProgenizzatore
    )
    {
        super
        (
            "Impossibile vampirizzare il " + nomeRuoloVittima + " (" + nomeVittima + ").\nAvvisa l'Angelo custode (" + nomeAngeloCustode + ") del " +
            nomeRuoloProgenizzatore + " Amato (" + nomeProgenizzatore + ") della sua morte."
        );
    }

}