package io.github.fabricators_of_create.porting_lib.event.common;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class TagsUpdatedCallback {
	public interface Listener {
		void onTagsUpdated(Object registries);
	}

	public static final Event EVENT = new Event();

	public static class Event {
		private final List<Consumer<Object>> listeners = new CopyOnWriteArrayList<>();

		public void register(Consumer<Object> listener) {
			listeners.add(listener);
		}

		public void fire(Object registries) {
			for (Consumer<Object> listener : listeners) {
				listener.accept(registries);
			}
		}
	}
}
