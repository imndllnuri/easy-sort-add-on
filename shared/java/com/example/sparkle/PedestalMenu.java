package com.example.sparkle;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** No slots, only a number the server sends to the client and one button. */
public class PedestalMenu extends AbstractContainerMenu {

	public static final int BUTTON = 0;

	private final PedestalBlockEntity pedestal;
	private final ContainerData data;

	/** The client's side: the server fills the number in. */
	public PedestalMenu(int id, Inventory inventory) {
		this(id, inventory, null);
	}

	PedestalMenu(int id, Inventory inventory, PedestalBlockEntity pedestal) {
		super(SparkleAddon.PEDESTAL_MENU.get(), id);
		this.pedestal = pedestal;
		this.data = pedestal == null ? new SimpleContainerData(1) : new ContainerData() {
			@Override
			public int get(int index) {
				return pedestal.sparkles();
			}

			@Override
			public void set(int index, int value) {
			}

			@Override
			public int getCount() {
				return 1;
			}
		};
		addDataSlots(data);
	}

	public int sparkles() {
		return data.get(0);
	}

	/** The button was pressed. This runs on the server. */
	@Override
	public boolean clickMenuButton(Player player, int button) {
		if (button != BUTTON || pedestal == null || !stillValid(player)) {
			return false;
		}
		pedestal.addSparkle();
		return true;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean stillValid(Player player) {
		return pedestal == null || (!pedestal.isRemoved() && player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pedestal.getBlockPos())) < 64);
	}
}
