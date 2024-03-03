package io.github.carlosdiamon.espectraluhc.backup;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.carlosdiamon.espectraluhc.backup.adapter.BorderAdapter;
import io.github.carlosdiamon.espectraluhc.backup.adapter.ChapterAdapter;
import io.github.carlosdiamon.espectraluhc.backup.adapter.GameAdapter;
import io.github.carlosdiamon.espectraluhc.backup.adapter.PlayerAdapter;
import io.github.carlosdiamon.espectraluhc.backup.adapter.TeamAdapter;
import io.github.carlosdiamon.espectraluhc.chapter.Chapters;
import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.concurrent.thread.GameThread;
import io.github.carlosdiamon.espectraluhc.espectraluhc.backup.BackupGame;
import io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.Chapter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.json.JsonCodecReader;
import io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.json.JsonCodecWriter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;
import team.unnamed.inject.InjectIgnore;
import team.unnamed.inject.Named;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Base64;
import java.util.Objects;
import java.util.stream.Collectors;

public class BackupGameImpl
	implements BackupGame {

	@Inject private static final String BACKUP_NAME = "backup.dat";
	@Inject @Named("backup") private Path path;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private Chapters chapters;
	@Inject private GameConfigurationData gameConfigurationData;
	@Inject private TeamConfigurationData teamSettings;
	@Inject private Logger logger;
	@Inject private Uhc uhc;

	@Inject private GameThread gameThread;
	@Inject private PluginExecutor pluginExecutor;

	@Inject private BorderAdapter borderAdapter;
	@Inject private ChapterAdapter chapterAdapter;
	@Inject private GameAdapter gameAdapter;
	@Inject private PlayerAdapter playerAdapter;
	@Inject private TeamAdapter teamAdapter;

	@InjectIgnore private final Gson GSON;

	public BackupGameImpl() {
		GSON = new Gson();
	}

	@Override
	public void save() {
		final var backupPath = path.resolve(BACKUP_NAME);

		if (!Files.exists(path)) {
			logger.error("[BackupGame] Backup cannot be created because the directory {} does not exist.", path.getFileName());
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
			logger.info("[BackupGame] Backup created successfully, id = {}.", uhc.uhcGameId());
		} catch (IOException e) {
			logger.error("[BackupGame] Error creating backup.", e);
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
			logger.error("Backup cannot be created because the directory {} does not exist.", path.getFileName());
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
			players.forEach(player -> playerStorage.savePlayer(player));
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

			teams.forEach(team -> teamStorage.saveTeam(team));

			final var adaptChapters = chapterAdapter.deserialize(json.getAsJsonObject("chapter"));
			chapters.customChapters(adaptChapters.stream().collect(Collectors.toMap(Chapter::chapterId,c -> c)));
			final var borders = borderAdapter.deserialize(json.getAsJsonObject("border"));
			chapters.border(borders);

			final var jsonSettings = json.getAsJsonObject("settings");

			final var gameReader = JsonCodecReader.create(jsonSettings.getAsJsonObject("game"));
			gameConfigurationData.bedNerfEnabled(gameReader.readBoolean("bedNerf"));
			gameConfigurationData.tridentDrop(gameReader.readBoolean("tridentDrop"));
			gameConfigurationData.netherEnabled(gameReader.readBoolean("nether"));
			gameConfigurationData.endEnabled(gameReader.readBoolean("end"));
			gameConfigurationData.nerfStrength(gameReader.readBoolean("strengthNerf"));
			gameConfigurationData.spectatorEnabled(gameReader.readBoolean("spectator"));

			final var teamReader = JsonCodecReader.create(jsonSettings.getAsJsonObject("team"));
			teamSettings.teamInventory(teamReader.readBoolean("teamInventory"));
			teamSettings.teamSize(teamReader.readInt("teamSize", 1));
			teamSettings.friendlyFire(teamReader.readBoolean("friendlyFire"));

			pluginExecutor.bukkitRunnableTimer(gameThread, 0, 20L);

			logger.info("[BackupGame] Successfully loaded backup, id = {}.", game.uhcGameId());
		} catch (IOException e) {
			logger.error("[BackupGame] Backup data could not be obtained.");
		}

		delete();
	}

	public void delete() {
		final var backupPath = path.resolve(BACKUP_NAME);
		if (!Files.exists(backupPath)) {
			logger.warn("[BackupGame] Backup cannot be deleted because it does not exist.");
			return;
		}

		try {
			Files.delete(backupPath);
		} catch (IOException e) {
			logger.error("[BackupGame] Error deleting backup.", e);
		}
	}

	private @NotNull JsonElement saveSettings() {
		final var writerGame = JsonCodecWriter.create()
			                       .writeBoolean("bedNerf", gameConfigurationData.bedNerfEnabled())
			                       .writeBoolean("tridentDrop", gameConfigurationData.tridentDrop())
			                       .writeBoolean("nether", gameConfigurationData.netherEnabled())
			                       .writeBoolean("end", gameConfigurationData.endEnabled())
			                       .writeBoolean("strengthNerf", gameConfigurationData.nerfStrength())
			                       .writeBoolean("spectator", gameConfigurationData.spectatorEnabled())
			                       .write();

		final var writerTeam = JsonCodecWriter.create()
			                       .writeBoolean("teamInventory", teamSettings.teamInventory())
			                       .writeNumber("teamSize", teamSettings.teamSize())
			                       .writeBoolean("friendlyFire", teamSettings.friendlyFire())
			                       .write();

		return JsonCodecWriter.create()
			       .addJsonElement("game", writerGame)
			       .addJsonElement("team", writerTeam)
			       .write();
	}

}
