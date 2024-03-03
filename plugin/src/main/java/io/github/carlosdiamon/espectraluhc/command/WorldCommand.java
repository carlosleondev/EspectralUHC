package io.github.carlosdiamon.espectraluhc.command;

import io.github.carlosdiamon.espectraluhc.espectraluhc.world.WorldManager;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

@Command(names = { "world", "w"}, permission = "espectral.host.world")
public class WorldCommand implements CommandClass {
	@Inject private WorldManager worldManager;

	@Command(names = "seed", desc = "Set the seed of the world.")
	public void seed(@Sender Player sender, long seed) {
		worldManager.seedWorld(sender, seed);
	}

}
