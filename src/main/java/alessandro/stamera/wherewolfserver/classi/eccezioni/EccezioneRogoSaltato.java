package alessandro.stamera.wherewolfserver.classi.eccezioni;

public final class EccezioneRogoSaltato extends IllegalArgumentException
{

    public EccezioneRogoSaltato()
    {
        super("Il Villaggio non ha trovato accordo su chi mandare al rogo: non viene bruciato nessuno!");
    }

}
