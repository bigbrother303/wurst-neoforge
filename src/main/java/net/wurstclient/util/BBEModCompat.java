/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.util;

import net.neoforged.fml.ModList;

public enum BBEModCompat
{
	;
	
	public static boolean isBrokenBBEInstalled()
	{
		ModList modList = ModList.get();
		if(modList == null)
			return false;
		return modList.getModContainerById("betterblockentities")
			.map(c -> c.getModInfo().getVersion().toString())
			.map(v -> v.startsWith("1.3.2") || v.startsWith("1.3.3"))
			.orElse(false);
	}
}
