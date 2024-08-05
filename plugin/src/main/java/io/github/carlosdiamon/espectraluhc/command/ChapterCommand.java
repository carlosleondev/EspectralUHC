package io.github.carlosdiamon.espectraluhc.command;

import io.github.carlosdiamon.espectraluhc.chapter.ChapterService;
import io.github.carlosdiamon.espectraluhc.gui.menu.chapter.ChapterModifyMenu;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import team.unnamed.commandflow.annotated.CommandClass;
import team.unnamed.commandflow.annotated.annotation.Command;
import team.unnamed.commandflow.annotated.annotation.Sender;
import team.unnamed.commandflow.annotated.annotation.Suggestions;
import team.unnamed.inject.Inject;

@Command(names = "chapter", permission = "espectral.host")
public class ChapterCommand implements CommandClass {

	@Inject private ChapterService service;
	@Inject private ChapterModifyMenu menu;

	@Command(names = "set", desc = "Set the current game chapter.")
	public void chapterCurrent(
		@Sender final Player player,
		final int chapterId
	) {
		service.chapterCurrent(player, chapterId);
	}

	@Command(names = "save-default", desc = "Save current episodes as default.", permission = "espectral.host.default-chapters")
	public void saveDefaultChapter(@Sender final Player player) {
		service.safeDefaultChapters(player);
	}

	@Command(names = "add-effect", desc = "Add effect to the chapter {format= <key> <seconds> (amplifier)}.")
	public void addEffect(
		@Sender final Player player,
		@Suggestions(suggestions = "<chapter>") final int chapterId,
		final PotionEffect effect
	) {
		service.addEffect(player, chapterId, effect);
	}

	@Command(names = "remove-effect", desc = "Remove chapter effect.")
	public void removeEffect(
		@Sender final Player player,
		@Suggestions(suggestions = "<chapter>") final int chapterId,
		final PotionEffectType type
	) {
		service.removeEffect(player, chapterId, type);
	}

	@Command(names = "duration", desc = "Set the duration of the chapter.")
	public void chapterDuration(
		@Sender final Player player,
		@Suggestions(suggestions = "<seconds>") final int timeInSeconds
	) {
		service.chapterDuration(player, timeInSeconds);
	}

	@Command(names = "health-chapter", desc = "Set the health of the chapter.")
	public void chapterHealth(
		@Sender final Player player,
		@Suggestions(suggestions = "<chapter or -1>") final int chapterId
	) {
		service.chapterHealth(player, chapterId);
	}

	@Command(names = "health-effect", desc = "Set the health effect lvl.")
	public void chapterHealthEffect(
		@Sender final Player player,
		@Suggestions(suggestions = "<amplifier or -1>")final int effectLvl
	) {
		service.healthEffect(player, effectLvl);
	}

	@Command(names = "add-border", desc = "Add edge movement in the chapter.")
	public void addBorder(
		@Sender final Player player,
		@Suggestions(suggestions = "<chapter>") final int chapter,
		@Suggestions(suggestions = "<size>") final int borderSize,
		@Suggestions(suggestions = "<seconds>") final int seconds
	) {
		service.addBorder(player, chapter, borderSize, seconds);
	}

	@Command(names = "remove-border", desc = "Removing edge movement in the chapter.")
	public void removeBorder(
		@Sender final Player player,
		@Suggestions(suggestions = "<chapter>") final int chapterId
	) {
		service.removeBorder(player, chapterId);
	}

	@Command(names = "pvp", desc = "Set the pvp of the chapter.")
	public void chapterPvp(
		@Sender final Player player,
		@Suggestions(suggestions = "<chapter>") final int chapterId
	) {
		service.chapterPvp(player, chapterId);
	}

	@Command(names = "modify", desc = "Modify the chapter.")
	public void chapterModify(@Sender Player player) {
		menu.openInventory(player);
	}

}
