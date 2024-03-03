package io.github.carlosdiamon.espectraluhc.uhc;

import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Singleton;

import java.util.UUID;

@Singleton
public class UhcImpl
	implements Uhc {

	private UUID id;
	private String host;
	private Stage stage;
	private int currentChapter;
	private int currentChapterTime;
	private int durationChapter;
	private int pvpChapter;
	private int finalChapter;
	private int healthChapter;
	private int aliveTeams;
	private int taskId;

	public UhcImpl(
		final int durationChapter,
		final int finalChapter,
		final int healthChapter,
		final int pvpChapter
	) {
		this.id = UUID.randomUUID();
		this.host = "NOT_DEFINED";
		this.currentChapter = 0;
		this.currentChapterTime = 0;
		this.durationChapter = durationChapter;
		this.finalChapter = finalChapter;
		this.healthChapter = healthChapter;
		this.pvpChapter = pvpChapter;
		this.stage = Stage.LOBBY;
		this.aliveTeams = 0;
		this.taskId = -1;
	}

	public UhcImpl(
		final UUID id,
		final String host,
		final Stage stage,
		final int currentChapter,
		final int currentChapterTime,
		final int durationChapter,
		final int pvpChapter,
		final int finalChapter,
		final int healthChapter,
		final int aliveTeams
	) {
		this.id = id;
		this.host = host;
		this.stage = stage;
		this.currentChapter = currentChapter;
		this.currentChapterTime = currentChapterTime;
		this.durationChapter = durationChapter;
		this.pvpChapter = pvpChapter;
		this.finalChapter = finalChapter;
		this.healthChapter = healthChapter;
		this.aliveTeams = aliveTeams;
		this.taskId = -1;
	}

	@Override
	public @NotNull UUID uhcGameId() {
		return this.id;
	}

	@Override
	public void uhcGameId(final @NotNull UUID uhcGameId) {
		this.id = uhcGameId;
	}

	@Override
	public @NotNull String host() {
		return this.host;
	}

	@Override
	public void host(@NotNull final String host) {
		this.host = host;
	}

	@Override
	public int currentChapter() {
		return this.currentChapter;
	}
	@Override
	public void currentChapter(final int currentChapter) {
		this.currentChapter = currentChapter;
	}

	@Override
	public int currentChapterTime() {
		return this.currentChapterTime;
	}

	@Override
	public void currentChapterTime(final int currentChapterTime) {
		this.currentChapterTime = currentChapterTime;
	}

	@Override
	public int pvpChapter() {
		return this.pvpChapter;
	}

	@Override
	public void pvpChapter(final int pvpChapter) {
		this.pvpChapter = pvpChapter;
	}

	@Override
	public int finalChapter() {
		return this.finalChapter;
	}

	@Override
	public void finalChapter(final int finalChapter) {
		this.finalChapter = finalChapter;
	}

	@Override
	public int healthChapter() {
		return this.healthChapter;
	}

	@Override
	public void healthChapter(final int healthChapter) {
		this.healthChapter = healthChapter;
	}

	@Override
	public int durationChapter() {
		return this.durationChapter;
	}

	@Override
	public void durationChapter(final int durationChapter) {
		this.durationChapter = durationChapter;
	}

	@Override
	public void incrementCurrentChapterTime() {
		this.currentChapterTime++;
	}

	@Override
	public int aliveTeams() {
		return aliveTeams;
	}

	@Override
	public void aliveTeams(final int aliveTeams) {
		this.aliveTeams = aliveTeams;
	}

	@Override
	public void incrementAliveTeams() {
		this.aliveTeams++;
	}

	@Override
	public void decrementAliveTeams() {
		if (aliveTeams > 0) {
			aliveTeams--;
		}
	}

	@Override
	public @NotNull Stage stage() {
		return stage;
	}

	@Override
	public int taskId() {
		return taskId;
	}

	@Override
	public void taskId(final int taskId) {
		this.taskId = taskId;
	}

	@Override
	public void stage(final @NotNull Stage stage) {
		this.stage = stage;
	}
}
