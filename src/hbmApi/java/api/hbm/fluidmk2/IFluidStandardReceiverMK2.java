package api.hbm.fluidmk2;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;

public interface IFluidStandardReceiverMK2 extends IFluidReceiverMK2 {
    FluidTank[] getReceivingTanks();

    @Override
    default long getDemand(FluidType type, int pressure) {
        long amount = 0;
        for (FluidTank tank : getReceivingTanks()) {
            if (tank.getTankType() == type && tank.getPressure() == pressure) {
                amount += tank.getMaxFill() - tank.getFill();
            }
        }
        return amount;
    }

    @Override
    default long transferFluid(FluidType type, int pressure, long amount) {
        for (FluidTank tank : getReceivingTanks()) {
            if (tank.getTankType() == type && tank.getPressure() == pressure) {
                int accepted = (int) Math.min(amount, tank.getMaxFill() - tank.getFill());
                tank.setFill(tank.getFill() + accepted);
                amount -= accepted;
            }
        }
        return amount;
    }

    @Override
    default int[] getReceivingPressureRange(FluidType type) {
        for (FluidTank tank : getReceivingTanks()) {
            if (tank.getTankType() == type) return new int[] {tank.getPressure(), tank.getPressure()};
        }
        return DEFAULT_PRESSURE_RANGE;
    }
}
