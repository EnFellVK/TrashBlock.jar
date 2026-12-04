package api.hbm.fluidmk2;
import com.hbm.inventory.fluid.FluidType;
import net.minecraftforge.common.util.ForgeDirection;
public interface IFluidConnectorMK2 { default boolean canConnect(FluidType type, ForgeDirection direction) { return direction != ForgeDirection.UNKNOWN; } }
