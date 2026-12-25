package io.github.fabricators_of_create.porting_lib.common.util;

import java.util.Locale;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

public class MinecraftClientUtil {
	private MinecraftClientUtil() {}

	public static Locale getLocale() {
		if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
			try {
				Class<?> mcClass = Class.forName("net.minecraft.client.Minecraft");
				Object mc = mcClass.getMethod("getInstance").invoke(null);
				Object lm = mcClass.getMethod("getLanguageManager").invoke(mc);
				String selected = (String) lm.getClass().getMethod("getSelected").invoke(lm);
				if (selected != null && !selected.isEmpty())
					return Locale.forLanguageTag(selected.replace('_', '-'));
			} catch (Throwable ignored) {
			}
		}
		return Locale.getDefault();
	}
}
