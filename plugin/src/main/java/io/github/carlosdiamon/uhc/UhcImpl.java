package io.github.carlosdiamon.uhc;

import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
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

	public UhcImpl() {
		this.id = UUID.randomUUID();
		this.host = "NOT_DEFINED";
		this.currentChapter = 0;
		this.currentChapterTime = 0;
		this.stage = Stage.LOBBY;
	}

	public UhcImpl(
		final UUID id,
		final String host,
		final Stage stage,
		final int currentChapter,
		final int currentChapterTime
	) {
		this.id = id;
		this.host = host;
		this.stage = stage;
		this.currentChapter = currentChapter;
		this.currentChapterTime = currentChapterTime;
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
	public @NotNull Stage stage() {
		return stage;
	}

	@Override
	public void stage(final @NotNull Stage stage) {
		this.stage = stage;
	}
}
