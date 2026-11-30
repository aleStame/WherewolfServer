package alessandro.stamera.wherewolfserver.classi.eccezioni;

public final class EccezioneMorteProgenizzatoreConAngeloCustode extends IllegalArgumentException
{

    private final String nomeRuoloVittima, nomeVittima, nomeAngeloCustode, nomeRuoloProgenizzatore, nomeProgenizzatore;

    public EccezioneMorteProgenizzatoreConAngeloCustode
    (
        String nomeRuoloVittima, String nomeVittima, String nomeAngeloCustode, String nomeRuoloProgenizzatore, String nomeProgenizzatore
    )
    {
        this.nomeRuoloVittima = nomeRuoloVittima;
        this.nomeVittima = nomeVittima;
        this.nomeAngeloCustode = nomeAngeloCustode;
        this.nomeRuoloProgenizzatore = nomeRuoloProgenizzatore;
        this.nomeProgenizzatore = nomeProgenizzatore;
    }

    @Override public String getMessage()
    {
        return
            "Impossibile " + getVerboProgenizzatore() + " il " + nomeRuoloVittima + " (" + nomeVittima + ").\nAvvisa l'Angelo custode (" +
            nomeAngeloCustode + ") del " + nomeRuoloProgenizzatore + " Amato (" + nomeProgenizzatore + ") della sua morte.";
    }

    private String getVerboProgenizzatore()
    {
        String verbo = "";
        switch(nomeRuoloProgenizzatore)
        {
            case "Vampiro" -> verbo = "vampirizzare";
            case "Nosferatu" -> verbo = "progenizzare";
        }
        return verbo;
    }

}