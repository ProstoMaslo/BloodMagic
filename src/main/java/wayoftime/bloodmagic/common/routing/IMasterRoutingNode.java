package wayoftime.bloodmagic.common.routing;

import java.util.List;

import net.minecraft.core.BlockPos;

public interface IMasterRoutingNode extends IRoutingNode
{
	void addNodeToList(IRoutingNode node);

}
