/*
 * Wurst Client - NeoForge port helper (GPL-3.0-or-later)
 */
package net.wurstclient.util;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;

public final class ScreenWidgets
{
	private ScreenWidgets()
	{}
	
	public static List<AbstractWidget> getWidgets(Screen screen)
	{
		// must be mutable: Wurst's mixins add buttons to this list
		return screen.children().stream()
			.filter(AbstractWidget.class::isInstance)
			.map(AbstractWidget.class::cast)
			.collect(Collectors.toCollection(ArrayList::new));
	}
}
