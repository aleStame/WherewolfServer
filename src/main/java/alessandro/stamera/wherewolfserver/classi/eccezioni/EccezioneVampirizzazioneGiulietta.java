package alessandro.stamera.wherewolfserver.classi.eccezioni;

public class EccezioneVampirizzazioneGiulietta extends IllegalStateException
{

    public EccezioneVampirizzazioneGiulietta(String nomeGiulietta, String nomeRomeo)
    {
        super("A seguito della vampirizzazione di Giulietta (" + nomeGiulietta + "), " + nomeRomeo + " non è più Romeo.");
    }

}