package com.example.sparkle;

import com.easysort.api.EasySortAddon;
import com.easysort.api.EasySortApi;
import com.easysort.api.EasySortRegistrar;
import com.easysort.api.Registered;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import com.easysort.core.action.AddonAction;
import com.easysort.core.talent.DeskLayout;
import com.easysort.core.talent.Talent;
import com.easysort.core.talent.Upgrade;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * The whole add-on. Easy Sort calls {@link #register} once while the game loads. Everything is
 * added here, with the registrar. After this the lists are frozen: nothing can be added later.
 *
 * <p>Ids are "easy_sort_sparkle:name". The mod id comes from the registrar, so you only write the name.
 */
public class SparkleAddon implements EasySortAddon {

	public static DeskLayout.Tab TAB;
	public static Talent SPARKLE;
	public static Talent BIG_SPARKLE;
	public static Upgrade SPARKLE_POWER;
	public static AddonAction SPARKLE_ACTION;

	// Things you ask for now and get later: call get() when the game is running, never inside register().
	public static Registered<PedestalBlock> PEDESTAL;
	public static Registered<BlockEntityType<PedestalBlockEntity>> PEDESTAL_ENTITY;
	public static Registered<MenuType<PedestalMenu>> PEDESTAL_MENU;

	/** Counts how many times the button or key worked. Only the tests read this. */
	public static final AtomicInteger SPARKLES = new AtomicInteger();

	@Override
	public void register(EasySortRegistrar registrar) {
		// A new page of the desk. Its title is the language key "easy_sort_sparkle.desk.tab.sparkle".
		TAB = registrar.tab("sparkle");

		// Every add-on needs a handbook. This one has one chapter of its own ("basics"); the talents and the upgrade
		// get their chapters by themselves. The texts are in the language file, and the model in assets/.../items/handbook.json.
		registrar.book("basics");

		// A talent in the first row. Learning it costs 3 XP levels, 1 gold nugget and paper (paper is always added).
		SPARKLE = registrar.talent("sparkle").tier(1).xpLevels(3).material("minecraft:gold_nugget", 1)
				.place(TAB, "shine", 0, 0).register();

		// A talent below it. The parent must be on the same tab, in a higher row number than the parent's row.
		BIG_SPARKLE = registrar.talent("big_sparkle").parent(SPARKLE).tier(2).xpLevels(6).material("minecraft:gold_ingot", 1)
				.place(TAB, "shine", 0, 1).register();

		// An upgrade with two steps. Each step costs XP levels and one gold ingot.
		SPARKLE_POWER = registrar.upgrade("sparkle_power").needs(SPARKLE).steps(4, 8).material("minecraft:gold_ingot", 1)
				.place(TAB, "shine", 1, 0).register();

		// A block with an item, a block entity that keeps data, and a menu. Easy Sort makes them for you
		// on Fabric and NeoForge, so this code is the same for both. The screen is in SparkleClient.
		var content = registrar.content();
		PEDESTAL = content.blockWithItem("pedestal", PedestalBlock::new,
				p -> p.mapColor(MapColor.GOLD).strength(2.0F).sound(SoundType.METAL));
		PEDESTAL_ENTITY = content.blockEntity("pedestal", PedestalBlockEntity::new, PEDESTAL);
		PEDESTAL_MENU = content.menu("pedestal", PedestalMenu::new);

		// A button on the inventory screens and a key in Controls. It needs the Sparkle talent.
		// The handler runs on the server, after Easy Sort has checked the talent and the screen.
		SPARKLE_ACTION = registrar.action("sparkle").talent(SPARKLE).inGame()
				.icon("...##...",
						"...##...",
						"..####..",
						"########",
						".######.",
						"..####..",
						".##..##.",
						"#......#")
				.handler((player, menu) -> {
					// Big Sparkle makes it last longer: a talent can change what your own code does.
					int seconds = EasySortApi.hasTalent(player, BIG_SPARKLE) ? 20 : 5;
					player.addEffect(new MobEffectInstance(MobEffects.GLOWING, seconds * 20));
					player.sendSystemMessage(Component.translatable("easy_sort_sparkle.message.sparkle", seconds));
					SPARKLES.incrementAndGet();
				}).register();
	}
}
