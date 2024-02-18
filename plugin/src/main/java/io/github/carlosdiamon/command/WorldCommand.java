package io.github.carlosdiamon.command;

import io.github.carlosdiamon.espectraluhc.world.WorldManager;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.World;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

@Command(names = { "world", "w"}, permission = "uhc.world")
public class WorldCommand implements CommandClass {
	private final WorldManager worldManager;
	@Inject
	public WorldCommand(WorldManager worldManager) {
		this.worldManager = worldManager;
	}

	@Command(names = "create")
	public void createWorld(
		@Sender final Player sender,
		final long seed
	) {
		worldManager.createWorld(sender, seed);
	}

	@Command(names = "tp")
	public void teleportWorld(
		@Sender final Player sender,
		final World world
		) {
		sender.teleportAsync(world.getSpawnLocation());
	}

	@Command(names = "delete")
	public void deleteWorld(
		@Sender final Player sender,
		final World world
	) {
		worldManager.unloadWorld(sender, world);
	}

}
