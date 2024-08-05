package io.github.carlosdiamon.espectraluhc.gui.menu.game;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import io.github.carlosdiamon.espectraluhc.util.ComponentUtil;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.espectraluhc.world.UhcWorld;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

public class GameInfoMenu extends AbstractMenu {

	@Inject private Uhc uhc;
	@Inject private GameConfigurationData gameData;
	@Inject private TeamConfigurationData teamData;
	@Inject private UhcWorld uhcWorld;


	public GameInfoMenu() {
		super("game-info", 3);
	}

	@Override
	public void openInventory(final @NotNull Player reference, final @Nullable BaseGui previousMenu) {
		final var gui = menuProvider.createMenu(this);
		final var itemProvider = menuProvider.createItemStackProvider(keyMenu);
		menuProvider.menuFiller(gui, previousMenu, Material.GREEN_STAINED_GLASS_PANE);
		gui.setItem(10, itemProvider.createGuiItem("game", gameResolver()));
		gui.setItem(12, itemProvider.createGuiItem("team", teamResolver()));
		gui.setItem(14, itemProvider.createGuiItem("world", worldResolver()));
		gui.setItem(16, itemProvider.createGuiItem("setting", settingResolver()));

		gui.open(reference);
	}

	private TagResolver gameResolver() {
		return TagResolver.builder()
			       .tag("host", Tag.preProcessParsed(uhc.host()))
			       .tag("duration", Tag.preProcessParsed(PluginUtil.formatTime(uhc.durationChapter())))
			       .tag("draw", Tag.selfClosingInserting(ComponentUtil.parserObject(gameData.drawChapter())))
			       .tag("break-pact", Tag.preProcessParsed(String.valueOf(uhc.pvpChapter())))
			       .tag("final-chapter", Tag.preProcessParsed(String.valueOf(uhc.finalChapter())))
			       .tag("life-chapter", Tag.preProcessParsed(String.valueOf(uhc.healthChapter())))
			       .build();
	}

	private TagResolver teamResolver() {
		return TagResolver.builder()
			       .tag("team-size", Tag.preProcessParsed(String.valueOf(teamData.teamSize())))
			       .tag("friendly-fire", Tag.selfClosingInserting(ComponentUtil.parserObject(teamData.friendlyFire())))
			       .tag("team-create", Tag.selfClosingInserting(ComponentUtil.parserObject(teamData.createTeam())))
			       .tag("team-backpack", Tag.selfClosingInserting(ComponentUtil.parserObject(teamData.teamInventory())))
			       .build();
	}

	private TagResolver worldResolver() {
		final var worlds = uhcWorld.worlds().stream()
			                   .map(World::getName)
			                   .toList();
		return TagResolver.builder()
			       .tag("world-name", Tag.preProcessParsed(uhcWorld.name()))
			       .tag("border-size", Tag.preProcessParsed(String.valueOf(gameData.borderSize())))
			       .tag("scatter-mode", Tag.selfClosingInserting(ComponentUtil.parserObject(gameData.randomLocation())))
			       .tag("worlds", Tag.selfClosingInserting(ComponentUtil.parserObject(worlds)))
			       .build();
	}

	private TagResolver settingResolver() {
		return TagResolver.builder()
			       .tag("nether", Tag.selfClosingInserting(ComponentUtil.parserObject(gameData.netherEnabled())))
			       .tag("end", Tag.selfClosingInserting(ComponentUtil.parserObject(gameData.endEnabled())))
			       .tag("nerf-strength", Tag.selfClosingInserting(ComponentUtil.parserObject(gameData.nerfStrength())))
			       .tag("trident-drop", Tag.selfClosingInserting(ComponentUtil.parserObject(gameData.tridentDrop())))
			       .tag("nerf-bed", Tag.selfClosingInserting(ComponentUtil.parserObject(gameData.bedNerfEnabled())))
			       .build();
	}
}
