package io.github.carlosdiamon.espectraluhc.command;

import io.github.carlosdiamon.espectraluhc.chapter.ChapterService;
import io.github.carlosdiamon.espectraluhc.gui.menu.chapter.ChapterModifyMenu;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.annotated.annotation.Suggestions;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

@Command(names = "chapter", permission = "espectral.host")
public class ChapterCommand implements CommandClass {
	@Inject private ChapterService service;
	@Inject private ChapterModifyMenu menu;

	@Command(names = "set", desc = "Set the current game chapter.")
	public void chapterCurrent(
		@Sender Player player,
		int chapterId
	) {
		service.chapterCurrent(player, chapterId);
	}

	@Command(names = "duration", desc = "Set the duration of the chapter.")
	public void chapterDuration(
		@Sender Player player,
		int timeInSeconds
	) {
		service.chapterDuration(player, timeInSeconds);
	}

	@Command(names = "health-chapter", desc = "Set the health of the chapter.")
	public void chapterHealth(
		@Sender Player player,
		int chapterId
	) {
		service.chapterHealth(player, chapterId);
	}

	@Command(names = "health-effect", desc = "Set the health effect lvl.")
	public void chapterHealthEffect(
		@Sender Player player,
		int effectLvl
	) {
		service.healthEffect(player, effectLvl);
	}

	@Command(names = "border", desc = "Set the border of the chapter.")
	public void chapterBorder(
		@Sender final Player player,
		@Suggestions(suggestions = "<chapter>") final int chapter,
		@Suggestions(suggestions = "<size>") final int borderSize,
		@Suggestions(suggestions = "<seconds>") final int seconds
	) {
		service.chapterBorder(player, chapter, borderSize, seconds);
	}

	@Command(names = "pvp", desc = "Set the pvp of the chapter.")
	public void chapterPvp(@Sender Player player, int chapterId) {
		service.chapterPvp(player, chapterId);
	}

	@Command(names = "modify", desc = "Modify the chapter.")
	public void chapterModify(@Sender Player player) {
		menu.create(player);
	}

}
