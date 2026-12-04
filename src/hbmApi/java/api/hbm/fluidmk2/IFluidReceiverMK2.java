package api.hbm.fluidmk2;
import com.hbm.inventory.fluid.FluidType;
import api.hbm.energymk2.IEnergyReceiverMK2;
public interface IFluidReceiverMK2 extends IFluidUserMK2 {
 long transferFluid(FluidType type, int pressure, long amount);
 long getDemand(FluidType type, int pressure);
 default long getReceiverSpeed(FluidType type, int pressure) { return 1000000000L; }
 default int[] getReceivingPressureRange(FluidType type) { return DEFAULT_PRESSURE_RANGE; }
 default IEnergyReceiverMK2.ConnectionPriority getFluidPriority() { return IEnergyReceiverMK2.ConnectionPriority.NORMAL; }
 int[] DEFAULT_PRESSURE_RANGE = new int[] {0, 0};
}
