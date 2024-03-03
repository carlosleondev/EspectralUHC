package io.github.carlosdiamon.espectraluhc.espectraluhc.backup;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.NotNull;

public interface BackupAdapter<T> {

	@NotNull JsonElement serialize();

	@NotNull T deserialize(@NotNull final JsonObject jsonObject);

}
