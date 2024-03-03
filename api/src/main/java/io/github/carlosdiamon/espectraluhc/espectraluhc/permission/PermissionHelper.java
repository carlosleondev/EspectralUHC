package io.github.carlosdiamon.espectraluhc.espectraluhc.permission;

import org.bukkit.permissions.Permissible;
import org.jetbrains.annotations.NotNull;

/**
 * Permission helper class to check if.
 */
public final class PermissionHelper {

	private static final String PREFIX = "espectral.";

	/**
	 * Check if the permissible has the permission.
	 * @param permissible Represents an object that may be assigned permissions.
	 * @param permissions The permissions to check.
	 * @return true if the permissible has the permission.
	 */
	public static boolean hasPermission(
		@NotNull final  Permissible permissible,
		@NotNull final String ... permissions
	) {
		if (permissions.length == 0) {
			return true;
		}

		if (permissible.isOp()) {
			return true;
		}

		for (final var perm : permissions) {
			if (permissible.hasPermission(PREFIX + perm)) {
				return true;
			}
		}

		return permissible.hasPermission(PREFIX + "*");
	}
}
