package com.example.sparkle;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Keeps one number: how many times the button was pressed. It is saved with the world. */
public class PedestalBlockEntity extends BlockEntity {

	private int sparkles;

	public PedestalBlockEntity(BlockPos pos, BlockState state) {
		super(SparkleAddon.PEDESTAL_ENTITY.get(), pos, state);
	}

	public int sparkles() {
		return sparkles;
	}

	public void addSparkle() {
		sparkles++;
		setChanged();
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("sparkles", sparkles);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		sparkles = input.getIntOr("sparkles", 0);
	}
}
