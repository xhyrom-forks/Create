package com.simibubi.create.compat.trainmap;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.gui.RemovedGuiUtils;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.Mth;

public class JourneyTrainMap {

	private static boolean requesting;

	public static void tick() {
		if (!AllConfigs.client().showTrainMapOverlay.get() || !isJourneyFullscreen(Minecraft.getInstance().screen)) {
			if (requesting)
				TrainMapSyncClient.stopRequesting();
			requesting = false;
			return;
		}
		TrainMapManager.tick();
		requesting = true;
		TrainMapSyncClient.requestData();
	}

	public static boolean mouseClick(Screen screen, int mouseX, int mouseY) {
		if (!isJourneyFullscreen(screen))
			return false;

		return TrainMapManager.handleToggleWidgetClick(mouseX, mouseY, 3, 30);
	}

	private static boolean isJourneyFullscreen(Screen screen) {
		return screen != null && "journeymap.client.ui.fullscreen.Fullscreen".equals(screen.getClass().getName());
	}

	// Called by JourneyFullscreenMapMixin
	public static void onRender(GuiGraphics graphics, Screen screen, double x, double z, int mX, int mY, float pt) {
		// Access the JourneyMap API reflectively so the API jar does not need to be remapped at compile time.
		Object state = getUiState(screen);
		if (state == null)
			return;
		if (!"Fullscreen".equals(getField(state, "ui", Object.class).toString()))
			return;
		if (!getField(state, "active", Boolean.class))
			return;
		if (!AllConfigs.client().showTrainMapOverlay.get()) {
			renderToggleWidgetAndTooltip(graphics, screen, mX, mY);
			return;
		}

		Minecraft mc = Minecraft.getInstance();
		Window window = mc.getWindow();

		double blockSize = getField(state, "blockSize", Double.class);
		double guiScale = (double) window.getScreenWidth() / window.getGuiScaledWidth();
		double scale = blockSize / guiScale;

		PoseStack pose = graphics.pose();
		pose.pushPose();

		pose.translate(screen.width / 2.0f, screen.height / 2.0f, 0);
		pose.scale((float) scale, (float) scale, 1);
		pose.translate(-x, -z, 0);

		float mouseX = mX - screen.width / 2.0f;
		float mouseY = mY - screen.height / 2.0f;
		mouseX /= scale;
		mouseY /= scale;
		mouseX += x;
		mouseY += z;

		Rect2i bounds =
			new Rect2i(Mth.floor(-screen.width / 2.0f / scale + x), Mth.floor(-screen.height / 2.0f / scale + z),
				Mth.floor(screen.width / scale), Mth.floor(screen.height / scale));

		List<FormattedText> tooltip =
			TrainMapManager.renderAndPick(graphics, Mth.floor(mouseX), Mth.floor(mouseY), pt, false, bounds);

		pose.popPose();

		if (!renderToggleWidgetAndTooltip(graphics, screen, mX, mY) && tooltip != null)
			RemovedGuiUtils.drawHoveringText(graphics, tooltip, mX, mY, screen.width, screen.height, 256, mc.font);
	}

	private static boolean renderToggleWidgetAndTooltip(GuiGraphics graphics, Screen screen, int mouseX,
		int mouseY) {
		TrainMapManager.renderToggleWidget(graphics, 3, 30);
		if (!TrainMapManager.isToggleWidgetHovered(mouseX, mouseY, 3, 30))
			return false;

		RemovedGuiUtils.drawHoveringText(graphics, List.of(CreateLang.translate("train_map.toggle")
			.component()), mouseX, mouseY + 20, screen.width, screen.height, 256, Minecraft.getInstance().font);
		return true;
	}

	private static Object getUiState(Screen screen) {
		try {
			Method method = screen.getClass()
				.getMethod("getUiState");
			return method.invoke(screen);
		} catch (ReflectiveOperationException e) {
			return null;
		}
	}

	private static <T> T getField(Object instance, String name, Class<T> type) {
		try {
			Field field = instance.getClass()
				.getField(name);
			return type.cast(field.get(instance));
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to read JourneyMap UI state field '" + name + "'", e);
		}
	}

}
