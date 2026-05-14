import org.example.SimpleHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class SimpleHashMapTest {

    private SimpleHashMap<String, Integer> map;

    @BeforeEach
    void setUp() {
        // Создаем новую мапу перед каждым тестом
        map = new SimpleHashMap<>();
    }

    @Test
    void testPutAndGet() {
        map.put("One", 1);
        map.put("Two", 2);

        assertEquals(1, map.get("One"));
        assertEquals(2, map.get("Two"));
        assertEquals(2, map.size());
    }

    @Test
    void testUpdateExistingKey() {
        map.put("Key", 10);
        map.put("Key", 20); // Обновляем значение

        assertEquals(20, map.get("Key"));
        assertEquals(1, map.size(), "Размер не должен увеличиваться при обновлении ключа");
    }

    @Test
    void testNullKeyAndNullValue() {
        map.put(null, 100);
        map.put("NullValueKey", null);

        assertEquals(100, map.get(null));
        assertNull(map.get("NullValueKey"));
        assertEquals(2, map.size());
    }

    @Test
    void testRemove() {
        map.put("A", 1);
        map.put("B", 2);

        assertEquals(1, map.remove("A"));
        assertNull(map.get("A"), "Удаленный элемент должен возвращать null");
        assertEquals(1, map.size());

        assertNull(map.remove("C"), "Удаление несуществующего ключа должно возвращать null");
    }

    @Test
    void testResize() {
        // По умолчанию capacity = 16, threshold = 12.
        // Добавим 20 элементов, чтобы гарантированно вызвать resize()
        for (int i = 0; i < 20; i++) {
            map.put("Key" + i, i);
        }

        assertEquals(20, map.size());

        // Проверяем, что после расширения все элементы остались доступны
        for (int i = 0; i < 20; i++) {
            assertEquals(i, map.get("Key" + i));
        }
    }

    @Test
    void testLazyInitializationEdgeCases() {
        // Вызов методов до первого put() (когда buckets == null)
        assertNull(map.get("Key"));
        assertNull(map.remove("Key"));
        assertFalse(map.containsKey("Key"));
        assertFalse(map.containsValue(10));
        assertEquals(0, map.size());
    }

    @Test
    void testContainsKeyAndValue() {
        map.put("A", 10);
        map.put("B", null);

        assertTrue(map.containsKey("A"));
        assertFalse(map.containsKey("C"));
        assertTrue(map.containsKey("B"));

        assertTrue(map.containsValue(10));
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue(99));
    }

    @Test
    void testHashCollisions() {
        // Создаем мапу со специальным классом ключа, который всегда выдает коллизии
        SimpleHashMap<CollisionKey, String> collisionMap = new SimpleHashMap<>();

        CollisionKey k1 = new CollisionKey(1, "First");
        CollisionKey k2 = new CollisionKey(2, "Second");
        CollisionKey k3 = new CollisionKey(3, "Third");

        // Все три попадут в одну корзину (связный список)
        collisionMap.put(k1, "V1");
        collisionMap.put(k2, "V2");
        collisionMap.put(k3, "V3");

        assertEquals(3, collisionMap.size());
        assertEquals("V1", collisionMap.get(k1));
        assertEquals("V2", collisionMap.get(k2));
        assertEquals("V3", collisionMap.get(k3));

        // Удаляем элемент из середины связного списка
        assertEquals("V2", collisionMap.remove(k2));
        assertEquals(2, collisionMap.size());
        assertNull(collisionMap.get(k2));
        assertEquals("V1", collisionMap.get(k1)); // Проверяем, что цепочка не порвалась
        assertEquals("V3", collisionMap.get(k3));
    }

    // --- Вспомогательный класс для тестирования коллизий ---
    static class CollisionKey {
        int id;
        String name;

        CollisionKey(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public int hashCode() {
            // ЗЛОНАМЕРЕННЫЙ HASHCODE: Всегда возвращает 1, создавая 100% коллизию
            return 1;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            CollisionKey that = (CollisionKey) o;
            return id == that.id && Objects.equals(name, that.name);
        }
    }
}