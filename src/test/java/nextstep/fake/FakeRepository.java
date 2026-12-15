package nextstep.fake;

import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * 도메인 리포지토리 포트를 메모리로 흉내 내는 가짜 저장소의 베이스.
 * 저장할 때 id 필드가 비어 있으면 1부터 차례로 채운다.
 */
public abstract class FakeRepository<T> {

    protected final Map<Long, T> store = new LinkedHashMap<>();
    private long sequence = 0L;

    protected T saveWithId(T object) {
        Long id = (Long) ReflectionTestUtils.getField(object, "id");
        if (id == null) {
            id = ++sequence;
            ReflectionTestUtils.setField(object, "id", id);
        }
        store.put(id, object);
        return object;
    }

    protected List<T> findAllBy(Predicate<T> condition) {
        return store.values().stream().filter(condition).toList();
    }

    protected List<T> all() {
        return new ArrayList<>(store.values());
    }
}
