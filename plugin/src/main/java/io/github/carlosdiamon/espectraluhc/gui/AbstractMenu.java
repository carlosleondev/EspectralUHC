package io.github.carlosdiamon.espectraluhc.gui;

import dev.triumphteam.gui.guis.BaseGui;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

public abstract class AbstractMenu {

	public static final Component NO_IMPLEMENT =
		Component.text("No Implement", NamedTextColor.RED); // xd

	protected final String keyMenu;
	private final int rows;

	@Inject protected MenuProvider menuProvider;

	public AbstractMenu(@NotNull final String keyMenu) {
		this.keyMenu = keyMenu;
		this.rows = 6;
	}

	public AbstractMenu(
		@NotNull final String keyMenu,
		final int rows
	) {
		this.keyMenu = keyMenu;
		this.rows = rows;
	}

	public abstract void openInventory(
		@NotNull final Player reference,
		@Nullable final BaseGui previousMenu
	);

	public void openInventory(@NotNull final Player reference) {
		openInventory(reference, null);
	}

	public int getRows() {
		return rows;
	}
}