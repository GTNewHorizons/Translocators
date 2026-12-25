package codechicken.translocator;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;

import codechicken.lib.packet.PacketCustom;
import codechicken.lib.packet.PacketCustom.IServerPacketHandler;

public class TranslocatorSPH implements IServerPacketHandler {

    public static Object channel = Translocator.instance;

    @Override
    public void handlePacket(PacketCustom packet, EntityPlayerMP sender, INetHandlerPlayServer handler) {
        switch (packet.getType()) {
            case 1:
                placeGrid(sender, packet.readInt(), packet.readInt(), packet.readInt(), packet.readUByte());
                break;
            case 2:
                craftGrid(sender, packet.readInt(), packet.readInt(), packet.readInt());
                break;
        }
    }

    private void placeGrid(EntityPlayerMP player, int x, int y, int z, int side) {
        if (canReach(player, x, y, z)) {
            Translocator.blockCraftingGrid.placeBlock(player.worldObj, player, x, y, z, side);
        }
    }

    private void craftGrid(EntityPlayerMP player, int x, int y, int z) {
        if (!canReach(player, x, y, z)) return;

        TileEntity tile = player.worldObj.getTileEntity(x, y, z);
        if (tile instanceof TileCraftingGrid && player.worldObj.canMineBlock(player, x, y, z)
                && !ForgeEventFactory.onPlayerInteract(player, Action.RIGHT_CLICK_BLOCK, x, y, z, 1, player.worldObj)
                        .isCanceled()) {
            ((TileCraftingGrid) tile).craft(player);
        }
    }

    private boolean canReach(EntityPlayerMP player, int x, int y, int z) {
        double reach = player.theItemInWorldManager.getBlockReachDistance() + 1;
        return player.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) < reach * reach;
    }
}
