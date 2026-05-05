package org.kdvcs.imprint.blockentity.interface_node;

public enum InterfaceMode {
    INPUT,
    OUTPUT;

    public InterfaceMode next() {
        return this == INPUT ? OUTPUT : INPUT;
    }
}