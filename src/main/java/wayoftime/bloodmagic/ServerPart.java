package wayoftime.bloodmagic;

/**
 * Tells whether this jar holds the server half: the classes listed in {@code proguard/server-only-classes.txt}, which
 * the client jar is built without.
 */
public final class ServerPart
{
	private static final boolean PRESENT = ServerPart.class.getResource("command/CommandBloodMagic.class") != null;

	private ServerPart()
	{
	}

	public static boolean present()
	{
		return PRESENT;
	}
}
