package io.github.carlosdiamon.espectraluhc.espectraluhc.player.config;

import org.bukkit.Sound;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

import java.util.List;

@ConfigSerializable
public class PlayerConfig {

	@Comment("List of sounds to play when a player dies.")
	private List<MagicSound> deathSounds = List.of(
		new MagicSound("default", null),
		new MagicSound("creeper", Sound.ENTITY_CREEPER_PRIMED),
		new MagicSound("enderman", Sound.ENTITY_ENDERMAN_SCREAM),
		new MagicSound("candy", Sound.BLOCK_NOTE_BLOCK_BELL)
	);

	@Comment("default sound to play when a player dies.")
	private MagicSound defaultSound = new MagicSound("default", null);

	public List<MagicSound> deathSounds() {
		return deathSounds;
	}

	public MagicSound defaultSound() {
		return defaultSound;
	}

	@ConfigSerializable
	public static class MagicSound {
		private String name;
		private Sound sound;

		public MagicSound(final String name, final Sound sound) {
			this.name = name;
			this.sound = sound;
		}

		public MagicSound() { }

		public String name() {
			return name;
		}

		public Sound sound() {
			return sound;
		}

		@Override
		public boolean equals(final Object obj) {
			return obj instanceof MagicSound && ((MagicSound) obj).name.equals(name);
		}

		@Override
		public String toString() {
			return name;
		}
	}

}
