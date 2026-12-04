package com.hbm.inventory.fluid;

import java.util.ArrayList;
import java.util.List;

public final class Fluids {
    public static final FluidType NONE = new FluidType();
    public static final List<FluidType> metaOrder = new ArrayList<FluidType>();
    public static final List<FluidType> customFluids = new ArrayList<FluidType>();
    public static final List<FluidType> foreignFluids = new ArrayList<FluidType>();
    private Fluids() { }
}
