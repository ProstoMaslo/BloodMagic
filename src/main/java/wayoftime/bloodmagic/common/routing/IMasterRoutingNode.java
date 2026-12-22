package wayoftime.bloodmagic.common.routing;

import java.util.List;

import net.minecraft.core.BlockPos;

public interface IMasterRoutingNode extends IRoutingNode
{
	void addNodeToList(IRoutingNode node);

	void addConnections(BlockPos pos, List<BlockPos> connectionList);

	void addConnection(BlockPos pos1, BlockPos pos2);

	void removeConnection(BlockPos pos1, BlockPos pos2);
}
