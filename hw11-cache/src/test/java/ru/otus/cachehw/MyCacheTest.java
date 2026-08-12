package ru.otus.cachehw;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MyCacheTest {

    @Test
    @DisplayName("Значение кладётся в кэш и читается по ключу")
    void putAndGet() {
        HwCache<String, Integer> cache = new MyCache<>();
        var key = new String("key");

        cache.put(key, 42);

        assertThat(cache.get(key)).isEqualTo(42);
    }

    @Test
    @DisplayName("После удаления значение недоступно")
    void remove() {
        HwCache<String, Integer> cache = new MyCache<>();
        var key = new String("key");
        cache.put(key, 42);

        cache.remove(key);

        assertThat(cache.get(key)).isNull();
    }

    @Test
    @DisplayName("Слушатель получает уведомления обо всех действиях")
    void listenerIsNotified() {
        HwCache<String, Integer> cache = new MyCache<>();
        List<String> actions = new ArrayList<>();
        HwListener<String, Integer> listener = (key, value, action) -> actions.add(action);
        cache.addListener(listener);
        var key = new String("key");

        cache.put(key, 1);
        cache.get(key);
        cache.remove(key);

        assertThat(actions).containsExactly(MyCache.ACTION_PUT, MyCache.ACTION_GET, MyCache.ACTION_REMOVE);
    }

    @Test
    @DisplayName("Удалённый слушатель уведомления не получает")
    void removedListenerIsSilent() {
        HwCache<String, Integer> cache = new MyCache<>();
        List<String> actions = new ArrayList<>();
        HwListener<String, Integer> listener = (key, value, action) -> actions.add(action);
        cache.addListener(listener);
        cache.removeListener(listener);

        cache.put(new String("key"), 1);

        assertThat(actions).isEmpty();
    }

    @Test
    @DisplayName("Исключение в слушателе не ломает работу кэша")
    void listenerExceptionDoesNotBreakCache() {
        HwCache<String, Integer> cache = new MyCache<>();
        cache.addListener((key, value, action) -> {
            throw new IllegalStateException("Сломанный слушатель");
        });
        var key = new String("key");

        cache.put(key, 42);

        assertThat(cache.get(key)).isEqualTo(42);
    }

    @Test
    @DisplayName("Кэш очищается, когда на ключ не остаётся сильных ссылок")
    @SuppressWarnings("java:S1215")
    void cacheIsClearedWhenKeyIsUnreachable() {
        HwCache<String, Integer> cache = new MyCache<>();
        var key = new String("key");
        cache.put(key, 42);

        key = null;
        System.gc();

        assertThat(cache.get(new String("key"))).isNull();
    }

    @Test
    @DisplayName("null в качестве ключа не допускается")
    void nullKeyIsRejected() {
        HwCache<String, Integer> cache = new MyCache<>();

        assertThatThrownBy(() -> cache.put(null, 1)).isInstanceOf(IllegalArgumentException.class);
    }
}
