package olang.runtime;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс ListBoolean языка O. Список неизменяемый: append возвращает новый,
 * поэтому в программе пишут l := l.append(x).
 */
public final class OListBoolean {

    private final List<OBoolean> items;

    public OListBoolean() {
        this(new ArrayList<>());
    }

    public OListBoolean(OBoolean value) {
        this(new ArrayList<>(List.of(value)));
    }

    public OListBoolean(OBoolean value, OInteger count) {
        this(new ArrayList<>());
        for (int i = 0; i < count.raw(); i++) {
            items.add(value);
        }
    }

    private OListBoolean(List<OBoolean> items) {
        this.items = items;
    }

    public OListBoolean append(OBoolean value) {
        List<OBoolean> copy = new ArrayList<>(items);
        copy.add(value);
        return new OListBoolean(copy);
    }

    public OBoolean head() {
        if (items.isEmpty()) {
            throw new RuntimeException("head() of an empty list");
        }
        return items.get(0);
    }

    public OListBoolean tail() {
        if (items.isEmpty()) {
            throw new RuntimeException("tail() of an empty list");
        }
        return new OListBoolean(new ArrayList<>(items.subList(1, items.size())));
    }
}
