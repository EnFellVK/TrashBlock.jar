package api.hbm.fluidmk2;
import api.hbm.tile.ILoadedTile;
import com.hbm.inventory.fluid.tank.FluidTank;
public interface IFluidUserMK2 extends IFluidConnectorMK2, ILoadedTile { FluidTank[] getAllTanks(); }
