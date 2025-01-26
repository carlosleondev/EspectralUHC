package io.github.carlosdiamon.espectraluhc.chapter.config;

import io.github.carlosdiamon.espectraluhc.chapter.Chapter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.List;
import java.util.Set;

@ConfigSerializable
public class DefaultChapterConfig {

	private Set<Chapter> chapters = Set.of(
		new Chapter(1, List.of(new ItemStack(Material.BUNDLE), new ItemStack(Material.BIRCH_BOAT))),
		new Chapter(8, List.of(new ItemStack(Material.BLUE_SHULKER_BOX))),
		new Chapter(10, new Chapter.ChapterBorder(2500, 60 * 4)),
		new Chapter(11, new Chapter.ChapterBorder(100, 60 * 2))
	);

	public Set<Chapter> getChapters() {
		return chapters;
	}

	public void setChapters(final Set<Chapter> chapters) {
		this.chapters = chapters;
	}

}
