package com.hbm.inventory.fluid.tank;

import com.hbm.inventory.fluid.FluidType;

public class FluidTank {
    public static final FluidTank[] EMPTY_ARRAY = new FluidTank[0];
    private FluidType type;
    private int fill;
    private final int maxFill;
    private int pressure;

    public FluidTank(FluidType type, int maxFill) {
        this.type = type;
        this.maxFill = maxFill;
    }

    public FluidType getTankType() { return type; }
    public void setTankType(FluidType type) { this.type = type; }
    public int getFill() { return fill; }
    public void setFill(int fill) { this.fill = fill; }
    public int getMaxFill() { return maxFill; }
    public int getPressure() { return pressure; }
}
