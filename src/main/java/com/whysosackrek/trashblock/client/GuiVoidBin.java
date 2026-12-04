package com.whysosackrek.trashblock.client;

import com.whysosackrek.trashblock.container.ContainerVoidBin;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import org.lwjgl.opengl.GL11;

import java.io.IOException;

public class GuiVoidBin extends GuiContainer {
    private final ContainerVoidBin binContainer;

    public GuiVoidBin(ContainerVoidBin container) {
        super(container);
        this.binContainer = container;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    public void initGui() {
        this.xSize = Math.max(176, this.width / 3);
        this.ySize = Math.max(166, this.height / 3);
        super.initGui();
        binContainer.layoutSlots(xSize, ySize);
    }

    @Override
    protected void drawSlot(Slot slot) {
        if (slot.slotNumber == 0) {
            int oldX = slot.xDisplayPosition;
            int oldY = slot.yDisplayPosition;
            slot.xDisplayPosition = oldX + 3;
            slot.yDisplayPosition = oldY + 3;
            super.drawSlot(slot);
            slot.xDisplayPosition = oldX;
            slot.yDisplayPosition = oldY;
            return;
        }
        super.drawSlot(slot);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        Slot trashSlot = (Slot) inventorySlots.inventorySlots.get(0);
        int slotLeft = guiLeft + trashSlot.xDisplayPosition;
        int slotTop = guiTop + trashSlot.yDisplayPosition;
        if (mouseX >= slotLeft && mouseX < slotLeft + 22
                && mouseY >= slotTop && mouseY < slotTop + 22) {
            handleMouseClick(trashSlot, 0, mouseButton, 0);
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1F, 1F, 1F, 1F);
        int left = guiLeft;
        int top = guiTop;
        drawRect(left, top, left + xSize, top + ySize, 0xE8202225);
        drawRect(left, top, left + xSize, top + 2, 0xFF777D82);
        drawRect(left, top, left + 2, top + ySize, 0xFF777D82);
        drawRect(left + xSize - 2, top, left + xSize, top + ySize, 0xFF111315);
        drawRect(left, top + ySize - 2, left + xSize, top + ySize, 0xFF111315);

        int slotX = left + xSize / 2 - 11;
        int slotY = top + 25;
        drawRect(slotX, slotY, slotX + 22, slotY + 22, 0xFF090A0B);
        drawRect(slotX + 1, slotY + 1, slotX + 21, slotY + 21, 0xFF777D82);
        drawRect(slotX + 2, slotY + 2, slotX + 20, slotY + 20, 0xFF25292D);

        int invTop = top + ySize - 86;
        drawRect(left + 7, invTop - 5, left + xSize - 7, top + ySize - 5, 0x553F454A);
        fontRendererObj.drawString("VoidBin", left + 8, top + 8, 0xFFFFFF);
        fontRendererObj.drawString("Inventory", left + 8, invTop - 14, 0xD0D0D0);
    }
}
