package io.github.carlosdiamon.espectraluhc.espectraluhc.backup;


public interface BackupGame {

	void save();

	boolean exists();

	void load();

}
