package wayoftime.bloodmagic.network;

/**
 * What the client does with the packets the server sends it. The implementation is
 * client-only code, so it is set by the client entry point and common code never
 * names it.
 */
public interface ClientPayloadHandler
{
	void arcTanks(ARCTanksPacket packet);

	void alchemyTableFlags(AlchemyTableFlagPacket packet);

	void demonAura(DemonAuraClientPacket packet);

	void health(SetClientHealthPacket packet);

	void velocity(SetClientVelocityPacket packet);

	void noSpamChat(NoSpamChatPacket packet);
}
