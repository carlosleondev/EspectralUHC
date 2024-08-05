package io.github.carlosdiamon.espectraluhc.backup;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.carlosdiamon.espectraluhc.chapter.ChapterManager;
import io.github.carlosdiamon.espectraluhc.chapter.adapter.ChapterAdapter;
import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.concurrent.thread.GameThread;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.persistance.reader.JsonReader;
import io.github.carlosdiamon.espectraluhc.persistance.writer.JsonWriter;
import io.github.carlosdiamon.espectraluhc.player.adapter.UhcPlayerAdapter;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.adapter.TeamAdapter;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.adapter.GameAdapter;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Named;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Base64;

public class BackupGameImpl
	implements BackupGame {

	@Inject private static final String BACKUP_NAME = "backup.dat";
	@Inject @Named("backup") private Path path;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private ChapterManager chapterManager;
	@Inject private GameConfigurationData gameConfigurationData;
	@Inject private TeamConfigurationData teamSettings;
	@Inject private Logger logger;
	@Inject private Uhc uhc;

	@Inject private GameThread gameThread;
	@Inject private PluginExecutor pluginExecutor;

	@Override
	public void save() {
		final var json = JsonWriter.create()
			                   .writeObject("game", uhc, GameAdapter.INSTANCE)
			                   .writeCollection("players", playerStorage.players(), UhcPlayerAdapter.INSTANCE)
			                   .writeCollection("teams", teamStorage.teams(), TeamAdapter.INSTANCE)
			                   .writeCollection("chapters", chapterManager.allChapters(), ChapterAdapter.INSTANCE)
			                   .end();
		json.add("settings", saveSettings());

		final var encoded = Base64.getEncoder().encode(json.toString().getBytes());

		try {
			final var backupPath = path.resolve(BACKUP_NAME);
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
		try {
			if (!Files.exists(path)) {
				Files.createDirectory(path);
				return;
			}

			final var backupPath = path.resolve(BACKUP_NAME);
			final var encoded = Base64.getDecoder().decode(Files.readAllBytes(backupPath));
			final var json = JsonParser.parseString(new String(encoded, StandardCharsets.UTF_8))
				                 .getAsJsonObject();

			final var reader = JsonReader.create(json);

			final var game = reader.readObject("game", GameAdapter.INSTANCE);

			if (game == null) {
				logger.error("[BackupGame] Game is null.");
				return;
			}

			uhc.uhcGameId(game.uhcGameId());
			uhc.host(game.host());
			uhc.currentChapter(game.currentChapter());
			uhc.currentChapterTime(game.currentChapterTime());
			uhc.stage(game.stage());

			final var players = reader.readCollection("players", ArrayList::new, UhcPlayerAdapter.INSTANCE);
			if (players != null) {
				players.forEach(player -> playerStorage.savePlayer(player));
			}

			final var teams = reader.readCollection("teams", ArrayList::new, TeamAdapter.INSTANCE);

			if (teams != null) {
				teams.forEach(team -> teamStorage.saveTeam(team));
			}


			final var adaptChapters = reader.readCollection("chapters", ArrayList::new, ChapterAdapter.INSTANCE);
			if (adaptChapters != null) {
				adaptChapters.forEach(chapter -> chapterManager.addChapter(chapter));
			}

			final var jsonSettings = json.getAsJsonObject("settings");
			final var gameReader = JsonReader.create(jsonSettings.getAsJsonObject("game"));
			gameConfigurationData.bedNerfEnabled(gameReader.readBoolean("bedNerf"));
			gameConfigurationData.tridentDrop(gameReader.readBoolean("tridentDrop"));
			gameConfigurationData.netherEnabled(gameReader.readBoolean("nether"));
			gameConfigurationData.endEnabled(gameReader.readBoolean("end"));
			gameConfigurationData.nerfStrength(gameReader.readBoolean("strengthNerf"));

			final var teamReader = JsonReader.create(jsonSettings.getAsJsonObject("team"));
			teamSettings.teamInventory(teamReader.readBoolean("teamInventory"));
			teamSettings.teamSize(teamReader.readInt("teamSize"));
			teamSettings.friendlyFire(teamReader.readBoolean("friendlyFire"));
			pluginExecutor.timer(gameThread, 0, 20L);

			logger.info("[BackupGame] Successfully loaded backup, id = {}.", game.uhcGameId());
			Files.delete(backupPath);
		} catch (final IOException e) {
			logger.error("[BackupGame] Backup data could not be obtained.");
		}

	}
	private @NotNull JsonElement saveSettings() {
		final var writerGame = JsonWriter.create()
			                       .writeBoolean("bedNerf", gameConfigurationData.bedNerfEnabled())
			                       .writeBoolean("tridentDrop", gameConfigurationData.tridentDrop())
			                       .writeBoolean("nether", gameConfigurationData.netherEnabled())
			                       .writeBoolean("end", gameConfigurationData.endEnabled())
			                       .writeBoolean("strengthNerf", gameConfigurationData.nerfStrength())
			                       .end();

		final var writerTeam = JsonWriter.create()
			                       .writeBoolean("teamInventory", teamSettings.teamInventory())
			                       .writeNumber("teamSize", teamSettings.teamSize())
			                       .writeBoolean("friendlyFire", teamSettings.friendlyFire())
			                       .end();
		final var json = new JsonObject();
		json.add("game", writerGame);
		json.add("team", writerTeam);
		return json;
	}

}
