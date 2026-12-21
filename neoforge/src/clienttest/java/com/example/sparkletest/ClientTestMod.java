package com.example.sparkletest;

import com.example.sparkle.PedestalBlockEntity;
import com.example.sparkle.PedestalScreen;
import com.example.sparkle.SparkleAddon;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.BooleanSupplier;

/**
 * Plays the real NeoForge game: Survival world, learns Sparkle, presses its key with no screen open, then right-clicks the
 * pedestal block, clicks the button on its screen, and checks the block entity on the server. Same checks as the Fabric test.
 */
@Mod("easy_sort_sparkle_clienttest")
public class ClientTestMod {

	public ClientTestMod() {
		if (FMLEnvironment.getDist() == Dist.CLIENT && Boolean.getBoolean("easysort.clienttest")) {
			NeoForge.EVENT_BUS.addListener(Driver::tick);
		}
	}

	static final class Driver {

		/** A step runs every tick until it returns true. A step that takes too long fails the test. */
		private record Step(String name, int maxTicks, BooleanSupplier action) {
		}

		private static final Deque<Step> STEPS = new ArrayDeque<>();
		private static int ticks;
		private static int stepTicks;
		private static int wait = 100;
		private static boolean started;
		private static boolean planned;
		private static int countBefore;
		private static BlockPos pedestal;

		static void tick(ClientTickEvent.Post event) {
			Minecraft mc = Minecraft.getInstance();
			ticks++;
			if (mc.options.getFinalSoundSourceVolume(SoundSource.MASTER) > 0) {
				mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0);
			}
			if (wait > 0) {
				wait--;
				return;
			}
			try {
				if (!started) {
					if (mc.gui.screen() == null) {
						return;
					}
					started = true;
					log("creating a world");
					CreateWorldScreen.testWorld(mc, () -> { });
					wait = 40;
					return;
				}
				if (!planned) {
					if (find("Yes") != null && find("No") != null) {
						click(find("Yes"));
						wait = 300;
					} else if (mc.gui.screen() instanceof CreateWorldScreen) {
						AbstractWidget mode = findStarting("Game Mode:");
						if (mode != null && !mode.getMessage().getString().contains("Survival")) {
							click(mode);
						} else {
							click(find("Create New World"));
							wait = 300;
						}
						wait = Math.max(wait, 20);
					} else if (mc.player != null && mc.level != null && mc.gui.screen() == null) {
						plan(mc);
						planned = true;
						wait = 60;
					}
					return;
				}
				Step step = STEPS.peek();
				if (step == null) {
					finish(null);
					return;
				}
				if (step.action.getAsBoolean()) {
					STEPS.poll();
					stepTicks = 0;
				} else if (++stepTicks > step.maxTicks) {
					throw new AssertionError("timed out in step: " + step.name);
				}
			} catch (Throwable error) {
				finish(error);
			}
		}

		private static void plan(Minecraft mc) {
			once("bind the key", () -> {
				for (KeyMapping mapping : mc.options.keyMappings) {
					if (mapping.getName().equals("key.easy_sort_sparkle.sparkle")) {
						mapping.setKey(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_J));
						KeyMapping.resetMapping();
					}
				}
			});
			// 1. Without the talent the key does nothing.
			pause(10);
			tap(mc, InputConstants.KEY_J);
			pause(5);
			once("locked", () -> check(SparkleAddon.SPARKLES.get() == 0, "the key must do nothing before the talent is learned"));

			// 2. With the talent, no screen open: the key works.
			once("learn", () -> command("easysort talent grant @a easy_sort_sparkle:sparkle"));
			pause(20);
			once("no screen", () -> check(mc.gui.screen() == null, "no screen should be open"));
			tap(mc, InputConstants.KEY_J);
			pause(10);
			once("key works while playing", () -> check(SparkleAddon.SPARKLES.get() == 1, "the key should work while playing, got " + SparkleAddon.SPARKLES.get()));

			// 3. The block, block entity, menu and screen registered through the API.
			// The commands here run from the world spawn, so go there first, then build next to the player.
			once("go to the spawn", () -> command("tp @a 0 ~ 0"));
			pause(20);
			once("place the pedestal", () -> {
				var server = mc.getSingleplayerServer();
				pedestal = server.submit(() -> {
					var player = server.getPlayerList().getPlayers().get(0);
					BlockPos pos = player.blockPosition().offset(2, 0, 0);
					player.level().setBlockAndUpdate(pos, SparkleAddon.PEDESTAL.get().defaultBlockState());
					return pos;
				}).join();
			});
			pause(5);
			once("look at it", () -> {
				// Turn the player's head to the middle of the block, like moving the mouse.
				var eye = mc.player.getEyePosition();
				double dx = pedestal.getX() + 0.5 - eye.x, dy = pedestal.getY() + 0.5 - eye.y, dz = pedestal.getZ() + 0.5 - eye.z;
				mc.player.setYRot((float) Math.toDegrees(Math.atan2(-dx, dz)));
				mc.player.setXRot((float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))));
			});
			pause(5);
			once("debug", () -> log("player " + mc.player.blockPosition() + " yaw " + mc.player.getYRot() + " pitch " + mc.player.getXRot() + " pedestal " + pedestal
					+ " block there: " + mc.level.getBlockState(pedestal) + " hit: " + mc.hitResult.getType() + " " + (mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult b ? b.getBlockPos() : "")));
			once("right click", () -> {
				long window = mc.getWindow().handle();
				MouseButtonInfo right = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_RIGHT, 0);
				mc.mouseHandler.onButton(window, right, 1);
				mc.mouseHandler.onButton(window, right, 0);
			});
			until("the pedestal screen opens", 100, () -> mc.gui.screen() instanceof PedestalScreen);
			pause(5);
			once("click the button", () -> {
				check(find("Add a sparkle") != null, "the screen should have its button");
				click(find("Add a sparkle"));
			});
			pause(10);
			once("the block entity changed", () -> {
				var server = mc.getSingleplayerServer();
				int saved = server.submit(() -> ((PedestalBlockEntity) server.overworld().getBlockEntity(pedestal)).sparkles()).join();
				check(saved == 1, "the click should change the block entity on the server, got " + saved);
				check(((PedestalScreen) mc.gui.screen()).getMenu().sparkles() == 1, "the client should see the number");
			});

			// 4. The add-on's own handbook opens with a right click.
			once("close the pedestal screen", () -> mc.player.closeContainer());
			once("hold the book, remove the block", () -> {
				var server = mc.getSingleplayerServer();
				server.submit(() -> {
					var player = server.getPlayerList().getPlayers().get(0);
					player.level().setBlockAndUpdate(pedestal, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
					player.getInventory().setItem(player.getInventory().getSelectedSlot(), new net.minecraft.world.item.ItemStack(
							net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("easy_sort_sparkle", "handbook"))));
				}).join();
			});
			pause(10);
			once("right click", () -> {
				long window = mc.getWindow().handle();
				MouseButtonInfo right = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_RIGHT, 0);
				mc.mouseHandler.onButton(window, right, 1);
				mc.mouseHandler.onButton(window, right, 0);
			});
			until("the handbook opens", 100, () -> mc.gui.screen() != null && mc.gui.screen().getClass().getSimpleName().equals("HandbookScreen"));
		}

		private static void once(String name, Runnable action) {
			STEPS.add(new Step(name, 10, () -> {
				action.run();
				return true;
			}));
		}

		private static void until(String name, int maxTicks, BooleanSupplier condition) {
			STEPS.add(new Step(name, maxTicks, condition));
		}

		private static void pause(int count) {
			int[] left = {count};
			STEPS.add(new Step("pause", count + 10, () -> --left[0] <= 0));
		}

		/** Holds the key for three ticks, like a quick press. */
		private static void hold(Minecraft mc, int key) {
			int[] left = {3};
			STEPS.add(new Step("hold the key", 20, () -> {
				long window = mc.getWindow().handle();
				if (left[0] == 3) {
					mc.keyboardHandler.keyPress(window, 1, new KeyEvent(key, 0, 0));
				}
				if (--left[0] <= 0) {
					mc.keyboardHandler.keyPress(window, 0, new KeyEvent(key, 0, 0));
					return true;
				}
				return false;
			}));
		}

		/** Down and up in the same tick: the fastest tap there is. */
		private static void tap(Minecraft mc, int key) {
			STEPS.add(new Step("tap the key", 10, () -> {
				long window = mc.getWindow().handle();
				mc.keyboardHandler.keyPress(window, 1, new KeyEvent(key, 0, 0));
				mc.keyboardHandler.keyPress(window, 0, new KeyEvent(key, 0, 0));
				return true;
			}));
		}

		private static void command(String command) {
			var server = Minecraft.getInstance().getSingleplayerServer();
			server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command));
		}

		private static void click(AbstractWidget widget) {
			Minecraft mc = Minecraft.getInstance();
			long window = mc.getWindow().handle();
			double scale = mc.getWindow().getGuiScale();
			mc.mouseHandler.onMove(window, (widget.getX() + widget.getWidth() / 2.0) * scale, (widget.getY() + widget.getHeight() / 2.0) * scale, 0, 0);
			MouseButtonInfo left = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0);
			mc.mouseHandler.onButton(window, left, 1);
			mc.mouseHandler.onButton(window, left, 0);
		}

		private static AbstractWidget find(String text) {
			var screen = Minecraft.getInstance().gui.screen();
			if (screen == null) {
				return null;
			}
			for (var child : screen.children()) {
				if (child instanceof AbstractWidget widget && widget.getMessage().getString().equals(text)) {
					return widget;
				}
			}
			return null;
		}

		private static AbstractWidget findStarting(String text) {
			var screen = Minecraft.getInstance().gui.screen();
			for (var child : screen.children()) {
				if (child instanceof AbstractWidget widget && widget.getMessage().getString().startsWith(text)) {
					return widget;
				}
			}
			return null;
		}

		private static void check(boolean condition, String message) {
			if (!condition) {
				throw new AssertionError(message);
			}
		}

		private static void log(String text) {
			System.out.println("[sparkle-clienttest] " + text);
			try {
				Files.writeString(Minecraft.getInstance().gameDirectory.toPath().resolve("clienttest-log.txt"), text + "\n",
						java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
			} catch (IOException ignored) {
			}
		}

		private static void finish(Throwable error) {
			try {
				Files.writeString(Minecraft.getInstance().gameDirectory.toPath().resolve("clienttest-result.txt"),
						error == null ? "PASSED\n" : "FAILED: " + error + "\n");
			} catch (IOException ignored) {
			}
			log(error == null ? "PASSED" : "FAILED: " + error);
			if (error != null) {
				error.printStackTrace();
			}
			Minecraft.getInstance().stop();
			new Thread(() -> {
				try {
					Thread.sleep(8000);
				} catch (InterruptedException ignored) {
				}
				Runtime.getRuntime().halt(error == null ? 0 : 1);
			}).start();
		}
	}
}
