package ru.otus.cachehw;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MyCache<K, V> implements HwCache<K, V> {
    private static final Logger log = LoggerFactory.getLogger(MyCache.class);

    public static final String ACTION_PUT = "put";
    public static final String ACTION_REMOVE = "remove";
    public static final String ACTION_GET = "get";

    private final Map<K, V> cache = new WeakHashMap<>();
    private final List<HwListener<K, V>> listeners = new ArrayList<>();

    @Override
    public void put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Ключ не может быть null");
        }
        cache.put(key, value);
        notifyListeners(key, value, ACTION_PUT);
    }

    @Override
    public void remove(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Ключ не может быть null");
        }
        var value = cache.remove(key);
        notifyListeners(key, value, ACTION_REMOVE);
    }

    @Override
    public V get(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Ключ не может быть null");
        }
        var value = cache.get(key);
        notifyListeners(key, value, ACTION_GET);
        return value;
    }

    @Override
    public void addListener(HwListener<K, V> listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Слушатель не может быть null");
        }
        listeners.add(listener);
    }

    @Override
    public void removeListener(HwListener<K, V> listener) {
        listeners.remove(listener);
    }

    private void notifyListeners(K key, V value, String action) {
        for (var listener : listeners) {
            try {
                listener.notify(key, value, action);
            } catch (Exception ex) {
                log.error("Ошибка в слушателе кэша, action:{}, key:{}", action, key, ex);
            }
        }
    }
}
