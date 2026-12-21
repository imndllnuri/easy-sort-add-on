package com.example.sparkle;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Client only. A grey box, a button, and the number from the server. */
public class PedestalScreen extends AbstractContainerScreen<PedestalMenu> {

	public PedestalScreen(PedestalMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 80);
	}

	@Override
	protected void init() {
		super.init();
		addRenderableWidget(Button.builder(Component.translatable("easy_sort_sparkle.pedestal.press"),
				button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, PedestalMenu.BUTTON))
				.bounds(leftPos + 8, topPos + 30, 100, 20).build());
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
		super.extractBackground(graphics, mouseX, mouseY, partial);
		graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
		graphics.text(font, Component.translatable("easy_sort_sparkle.pedestal.count", menu.sparkles()), leftPos + 8, topPos + 58, 0xFF404040, false);
	}
}
