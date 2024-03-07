package io.github.carlosdiamon.espectraluhc.backup;


public interface BackupGame {

	void save();

	boolean exists();

	void load();

}
