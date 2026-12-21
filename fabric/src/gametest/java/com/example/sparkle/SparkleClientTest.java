package com.example.sparkle;

import com.easysort.api.EasySortApi;
import com.easysort.core.talent.DeskLayout;
import com.easysort.core.talent.Talent;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;

/**
 * Proves the add-on works in a real game window: the talent can be learned, and the key and the
 * button run the handler on the server. Run it with: xvfb-run -a ./gradlew runClientGameTest
 */
public class SparkleClientTest implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();

			// Easy Sort loaded this add-on, and its things exist.
			check(Talent.byId("easy_sort_sparkle:sparkle") == SparkleAddon.SPARKLE, "the Sparkle talent should be registered");
			check(DeskLayout.tabs().contains(SparkleAddon.TAB), "the Sparkle tab should be on the desk");

			// Bind the key (they start unbound), then open the inventory.
			context.computeOnClient(client -> {
				for (KeyMapping mapping : client.options.keyMappings) {
					if (mapping.getName().equals("key.easy_sort_sparkle.sparkle")) {
						mapping.setKey(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_J));
						KeyMapping.resetMapping();
					}
				}
				return null;
			});
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitTicks(5);
			check(context.computeOnClient(c -> c.gui.screen() instanceof AbstractContainerScreen<?>), "the inventory should open");

			// Without the talent nothing happens.
			context.getInput().pressKey(InputConstants.KEY_J);
			context.waitTicks(5);
			check(SparkleAddon.SPARKLES.get() == 0, "the key must do nothing before the talent is learned");
			context.takeScreenshot("sparkle-locked");

			// Learn it (the talent command is for testing; players use the Scribing Desk).
			world.getServer().runCommand("easysort talent grant @a easy_sort_sparkle:sparkle");
			context.waitTicks(10);
			check(world.getServer().computeOnServer(s -> {
				ServerPlayer player = s.getPlayerList().getPlayers().get(0);
				return EasySortApi.hasTalent(player, SparkleAddon.SPARKLE);
			}), "the player should have the talent now");

			context.getInput().pressKey(InputConstants.KEY_J);
			context.waitTicks(5);
			check(SparkleAddon.SPARKLES.get() == 1, "the key should work once the talent is learned");

			// The button does the same: find it on the screen and click it with the mouse.
			AbstractWidget button = context.computeOnClient(client -> {
				for (var child : client.gui.screen().children()) {
					if (child instanceof AbstractWidget widget && widget.getMessage().getString().equals("Sparkle")) {
						return widget;
					}
				}
				return null;
			});
			check(button != null, "the Sparkle button should be on the inventory screen");
			double scale = context.computeOnClient(client -> (double) client.getWindow().getGuiScale());
			context.getInput().setCursorPos((button.getX() + button.getWidth() / 2.0) * scale, (button.getY() + button.getHeight() / 2.0) * scale);
			context.waitTick();
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
			context.waitTicks(5);
			check(SparkleAddon.SPARKLES.get() == 2, "the button should work too");
			check(context.computeOnClient(client -> client.player.hasEffect(MobEffects.GLOWING)), "the handler should have made the player glow");
			context.takeScreenshot("sparkle-unlocked");

			// A key with no screen open: close the inventory and press it while playing.
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitTicks(5);
			check(context.computeOnClient(c -> c.gui.screen() == null), "the inventory should close");
			context.getInput().pressKey(InputConstants.KEY_J);
			context.waitTicks(5);
			check(SparkleAddon.SPARKLES.get() == 3, "the key should work while playing, with no screen open");

			// The block, block entity, menu and screen the add-on registered through Easy Sort.
			net.minecraft.core.BlockPos pedestal = world.getServer().computeOnServer(s -> {
				ServerPlayer player = s.getPlayerList().getPlayers().get(0);
				net.minecraft.core.BlockPos pos = player.blockPosition().offset(2, 0, 0);
				player.level().setBlockAndUpdate(pos, SparkleAddon.PEDESTAL.get().defaultBlockState());
				return pos;
			});
			context.waitTicks(5);
			context.getInput().lookAt(pedestal);
			context.waitTick();
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(10);
			check(context.computeOnClient(c -> c.gui.screen() instanceof PedestalScreen), "right-clicking the pedestal should open its screen");
			AbstractWidget press = context.computeOnClient(client -> {
				for (var child : client.gui.screen().children()) {
					if (child instanceof AbstractWidget widget && widget.getMessage().getString().equals("Add a sparkle")) {
						return widget;
					}
				}
				return null;
			});
			check(press != null, "the pedestal screen should have its button");
			context.takeScreenshot("sparkle-pedestal");
			context.getInput().setCursorPos((press.getX() + press.getWidth() / 2.0) * scale, (press.getY() + press.getHeight() / 2.0) * scale);
			context.waitTick();
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
			context.waitTicks(5);
			int saved = world.getServer().computeOnServer(s -> ((PedestalBlockEntity) s.overworld().getBlockEntity(pedestal)).sparkles());
			check(saved == 1, "the click should change the block entity on the server, got " + saved);
			check(context.computeOnClient(c -> ((PedestalScreen) c.gui.screen()).getMenu().sparkles() == 1), "the client should see the new number");

			// The add-on's own handbook: read it with a right click, with the table of contents of this add-on.
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitTicks(3);
			world.getServer().computeOnServer(s -> {
				ServerPlayer player = s.getPlayerList().getPlayers().get(0);
				player.level().setBlockAndUpdate(pedestal, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
				player.getInventory().setItem(player.getInventory().getSelectedSlot(), new net.minecraft.world.item.ItemStack(
						net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("easy_sort_sparkle", "handbook"))));
				return null;
			});
			context.waitTicks(5);
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(10);
			Object book = context.computeOnClient(client -> client.gui.screen());
			check(book != null && book.getClass().getSimpleName().equals("HandbookScreen"), "the Sparkle handbook should open, got " + book);
			context.takeScreenshot("sparkle-handbook");
		}
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
