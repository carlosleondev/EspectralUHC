package io.github.carlosdiamon.backup;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.carlosdiamon.backup.adapter.BorderAdapter;
import io.github.carlosdiamon.backup.adapter.ChapterAdapter;
import io.github.carlosdiamon.backup.adapter.GameAdapter;
import io.github.carlosdiamon.backup.adapter.PlayerAdapter;
import io.github.carlosdiamon.backup.adapter.TeamAdapter;
import io.github.carlosdiamon.chapter.ChapterManager;
import io.github.carlosdiamon.chapter.Chapters;
import io.github.carlosdiamon.concurrent.PluginExecutor;
import io.github.carlosdiamon.concurrent.thread.GameThread;
import io.github.carlosdiamon.espectraluhc.backup.BackupGame;
import io.github.carlosdiamon.espectraluhc.chapter.Chapter;
import io.github.carlosdiamon.espectraluhc.persistance.json.JsonCodecReader;
import io.github.carlosdiamon.espectraluhc.persistance.json.JsonCodecWriter;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.UhcManager;
import io.github.carlosdiamon.uhc.setting.ChapterSetting;
import io.github.carlosdiamon.uhc.setting.GameSetting;
import io.github.carlosdiamon.uhc.setting.TeamSetting;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.InjectAll;
import team.unnamed.inject.InjectIgnore;
import team.unnamed.inject.Named;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.stream.Collectors;

@SuppressWarnings("unused")
@InjectAll
public class BackupGameImpl
	implements BackupGame {

	private static final String BACKUP_NAME = "backup.dat";
	@Named("backup") private Path path;
	private UhcPlayerStorage playerStorage;
	private UhcTeamStorage teamStorage;
	private Chapters chapters;
	private GameSetting gameSetting;
	private TeamSetting teamSettings;
	private ChapterSetting chapterSettings;
	private Logger logger;
	private Uhc uhc;

	private ChapterManager chapterManager;
	private UhcManager uhcManager;
	private PluginExecutor pluginExecutor;

	private BorderAdapter borderAdapter;
	private ChapterAdapter chapterAdapter;
	private GameAdapter gameAdapter;
	private PlayerAdapter playerAdapter;
	private TeamAdapter teamAdapter;

	@InjectIgnore private final Gson GSON;

	public BackupGameImpl() {
		GSON = new Gson();
	}

	@Override
	public void save() {
		final var backupPath = path.resolve(BACKUP_NAME);

		if (!Files.exists(path)) {
			try {
				Files.createDirectory(path);
			} catch (IOException e) {
				logger.error("Error creating backup", e);
				return;
			}
			return;
		}

		final var jsonMain = new JsonObject();

		jsonMain.add("game", gameAdapter.serialize());
		jsonMain.add("player", playerAdapter.serialize());
		jsonMain.add("team", teamAdapter.serialize());
		jsonMain.add("chapter", chapterAdapter.serialize());
		jsonMain.add("border", borderAdapter.serialize());
		jsonMain.add("settings", saveSettings());

		final var encoded = Base64.getEncoder().encode(GSON.toJson(jsonMain).getBytes());

		try {
			Files.write(backupPath, encoded, StandardOpenOption.CREATE);
			logger.info("Backup created successfully, id = {}", uhc.uhcGameId());
		} catch (IOException e) {
			logger.error("Error creating backup", e);
		}
	}
	@Override
	public boolean exists() {
		return Files.exists(path.resolve(BACKUP_NAME));
	}

	@Override
	public void load() {
		final var backupPath = path.resolve(BACKUP_NAME);
		if (!Files.exists(backupPath)) {
			logger.warn("Backup cannot be loaded because it does not exist.");
			return;
		}

		try {
			final var encoded = Base64.getDecoder().decode(Files.readAllBytes(backupPath));
			final var json = JsonParser.parseString(new String(encoded, StandardCharsets.UTF_8))
				                 .getAsJsonObject();
			final var game = gameAdapter.deserialize(json.getAsJsonObject("game"));

			uhc.uhcGameId(game.uhcGameId());
			uhc.host(game.host());
			uhc.currentChapter(game.currentChapter());
			uhc.currentChapterTime(game.currentChapterTime());
			uhc.stage(game.stage());

			final var players = playerAdapter.deserialize(json.getAsJsonObject("player"));
			playerStorage.players(players.stream().collect(Collectors.toMap(UhcPlayer::uniqueId, p -> p)));
			final var teams = teamAdapter.deserialize(json.getAsJsonObject("team"));

			for (final var player : players) {
				if (!player.hasTeam()) {
					continue;
				}
				for (final var team : teams) {
					if (team.contains(player.teamId())) {
						team.addPlayer(player);
					}
					if (Objects.equals(team.captain(), player)) {
						team.captain(player);
					}
				}
			}
			teamStorage.teams(teams.stream().collect(Collectors.toMap(UhcTeam::uniqueId, t -> t)));

			final var adaptChapters = chapterAdapter.deserialize(json.getAsJsonObject("chapter"));
			chapters.customChapters(adaptChapters.stream().collect(Collectors.toMap(Chapter::chapterId,c -> c)));
			final var borders = borderAdapter.deserialize(json.getAsJsonObject("border"));
			chapters.border(borders);

			final var jsonSettings = json.getAsJsonObject("settings");

			final var gameReader = JsonCodecReader.create(jsonSettings.getAsJsonObject("game"));
			gameSetting.appleRateEnabled().value(gameReader.readBoolean("appleRate"));
			gameSetting.bedNerfEnabled().value(gameReader.readBoolean("bedNerf"));
			gameSetting.tridentDrop().value(gameReader.readBoolean("tridentDrop"));
			gameSetting.netherEnabled().value(gameReader.readBoolean("nether"));
			gameSetting.endEnabled().value(gameReader.readBoolean("end"));
			gameSetting.nerfStrength().value(gameReader.readBoolean("strengthNerf"));
			gameSetting.spectatorEnabled().value(gameReader.readBoolean("spectator"));

			final var teamReader = JsonCodecReader.create(jsonSettings.getAsJsonObject("team"));
			teamSettings.teamInventory().value(teamReader.readBoolean("teamInventory"));
			teamSettings.teamSize().value(teamReader.readInt("teamSize", 1));
			teamSettings.friendlyFire().value(teamReader.readBoolean("friendlyFire"));

			final var chapterReader = JsonCodecReader.create(jsonSettings.getAsJsonObject("chapter"));
			chapterSettings.pvpChapter().value(chapterReader.readInt("pvpChapter", 0));
			chapterSettings.doubleHealthChapter().value(chapterReader.readInt("doubleHealthChapter", 0));
			chapterSettings.durationChapter().value(chapterReader.readInt("durationChapter", 0));

			final var idTask = pluginExecutor.timer(new GameThread(uhc, chapterManager, teamStorage), 0, 20L);
			uhcManager.idTask(idTask);

			logger.info("Successfully loaded backup, id = {}", game.uhcGameId());
		} catch (IOException e) {
			logger.error("Backup data could not be obtained");
		}

		delete();
	}

	public void delete() {
		final var backupPath = path.resolve(BACKUP_NAME);
		if (!Files.exists(backupPath)) {
			logger.warn("Backup cannot be deleted because it does not exist.");
			return;
		}

		try {
			Files.delete(backupPath);
		} catch (IOException e) {
			logger.error("Error deleting backup", e);
		}
	}

	private @NotNull JsonElement saveSettings() {
		final var writerGame = JsonCodecWriter.create()
			                       .writeBoolean("appleRate", gameSetting.appleRateEnabled().value())
			                       .writeBoolean("bedNerf", gameSetting.bedNerfEnabled().value())
			                       .writeBoolean("tridentDrop", gameSetting.tridentDrop().value())
			                       .writeBoolean("nether", gameSetting.netherEnabled().value())
			                       .writeBoolean("end", gameSetting.endEnabled().value())
			                       .writeBoolean("strengthNerf", gameSetting.nerfStrength().value())
			                       .writeBoolean("spectator", gameSetting.spectatorEnabled().value())
			                       .write();

		final var writerTeam = JsonCodecWriter.create()
			                       .writeBoolean("teamInventory", teamSettings.teamInventory().value())
			                       .writeNumber("teamSize", teamSettings.teamSize().value())
			                       .writeBoolean("friendlyFire", teamSettings.friendlyFire().value())
			                       .write();

		final var writerChapter = JsonCodecWriter.create()
			                          .writeNumber("pvpChapter", chapterSettings.pvpChapter().value())
			                          .writeNumber("doubleHealthChapter", chapterSettings.doubleHealthChapter().value())
			                          .writeNumber("durationChapter", chapterSettings.durationChapter().value())
			                          .write();
		return JsonCodecWriter.create()
			       .addJsonElement("game", writerGame)
			       .addJsonElement("team", writerTeam)
			       .addJsonElement("chapter", writerChapter)
			       .write();
	}

}
