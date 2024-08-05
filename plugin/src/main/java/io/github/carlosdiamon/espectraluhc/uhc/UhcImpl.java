package io.github.carlosdiamon.espectraluhc.uhc;

import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Singleton;

import java.util.UUID;

@Singleton
public class UhcImpl
	implements Uhc {

	/**
	 * Minimum duration that supports the proposed final chapter.
	 * If the duration is less than this value, the final chapter will be reduced by {@link #CHAPTER_DIFF} episodes,
	 * as proposed by Coghlan.
	 */
	public static final int MINIMUM_DURATION  = 1200;
	public static final int CHAPTER_DIFF = 3;

	private UUID id;
	private String host;
	private Stage stage;
	private int currentChapter;
	private int currentChapterTime;
	private int durationChapter;
	private int pvpChapter;
	private int previousFinalChapter;
	private int finalChapter;
	private int healthChapter;
	private int aliveTeams;

	public UhcImpl(
		final int durationChapter,
		final int finalChapter,
		final int healthChapter,
		final int pvpChapter
	) {
		this.id = UUID.randomUUID();
		this.host = "unknown";
		this.currentChapter = 0;
		this.currentChapterTime = 0;
		this.durationChapter = durationChapter;
		this.finalChapter = finalChapter;
		this.previousFinalChapter = finalChapter; // default
		this.healthChapter = healthChapter;
		this.pvpChapter = pvpChapter;
		this.stage = Stage.LOBBY;
		this.aliveTeams = 0;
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
		this.previousFinalChapter = finalChapter;
		this.healthChapter = healthChapter;
		this.aliveTeams = aliveTeams;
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
		if (finalChapter < 0) {
			throw new IllegalArgumentException("The final chapter cannot be negative.");
		}

		if (finalChapter > previousFinalChapter) {
			this.previousFinalChapter = finalChapter;
		}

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
		if (durationChapter < 0) {
			throw new IllegalArgumentException("chapter duration cannot be negative.");
		}

		if (durationChapter <= MINIMUM_DURATION && this.finalChapter > CHAPTER_DIFF) {
			this.finalChapter = this.previousFinalChapter - CHAPTER_DIFF;
		} else {
			this.finalChapter = this.previousFinalChapter;
		}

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
	public void stage(final @NotNull Stage stage) {
		this.stage = stage;
	}
}
