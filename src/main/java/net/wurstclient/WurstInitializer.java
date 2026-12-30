/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient;

import net.minecraft.client.Minecraft;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod("wurst")
public final class WurstInitializer
{
	private static boolean initialized;
	
	public WurstInitializer()
	{
		// NeoForge constructs mods before Minecraft.getInstance() exists
		// (Fabric's entrypoint runs later), so defer Wurst's own
		// initialization until the first client tick.
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Pre.class,
			e -> tryInitialize());
	}
	
	public static void tryInitialize()
	{
		if(initialized)
			return;
		
		Minecraft mc = Minecraft.getInstance();
		if(mc == null)
			return;
		
		initialized = true;
		WurstClient.INSTANCE.initialize();
	}
}
