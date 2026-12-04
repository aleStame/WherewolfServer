package alessandro.stamera.wherewolfserver.classi.eccezioni;

public final class EccezioneTraditoreColpito extends IllegalArgumentException
{

    public EccezioneTraditoreColpito(String nomeTraditore)
    {
        super("I Lupi hanno deciso di attaccare il Traditore (" + nomeTraditore + ").\nEnrico si sveglia e riconosce i Lupi.");
    }

}
