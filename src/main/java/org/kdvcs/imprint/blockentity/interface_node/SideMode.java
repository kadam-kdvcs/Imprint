package org.kdvcs.imprint.blockentity.interface_node;

public enum SideMode {
    DISABLED,
    ITEM,
    FLUID,
    BOTH;

    public SideMode next() {
        return switch (this) {
            case DISABLED -> ITEM;
            case ITEM -> FLUID;
            case FLUID -> BOTH;
            case BOTH -> DISABLED;
        };
    }

    public boolean allowsItem() {
        return this == ITEM || this == BOTH;
    }

    public boolean allowsFluid() {
        return this == FLUID || this == BOTH;
    }
}