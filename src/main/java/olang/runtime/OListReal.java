package olang.runtime;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс ListReal языка O. Список неизменяемый: append возвращает новый,
 * поэтому в программе пишут l := l.append(x).
 */
public final class OListReal {

    private final List<OReal> items;

    public OListReal() {
        this(new ArrayList<>());
    }

    public OListReal(OReal value) {
        this(new ArrayList<>(List.of(value)));
    }

    public OListReal(OReal value, OInteger count) {
        this(new ArrayList<>());
        for (int i = 0; i < count.raw(); i++) {
            items.add(value);
        }
    }

    private OListReal(List<OReal> items) {
        this.items = items;
    }

    public OListReal append(OReal value) {
        List<OReal> copy = new ArrayList<>(items);
        copy.add(value);
        return new OListReal(copy);
    }

    public OReal head() {
        if (items.isEmpty()) {
            throw new RuntimeException("head() of an empty list");
        }
        return items.get(0);
    }

    public OListReal tail() {
        if (items.isEmpty()) {
            throw new RuntimeException("tail() of an empty list");
        }
        return new OListReal(new ArrayList<>(items.subList(1, items.size())));
    }
}
