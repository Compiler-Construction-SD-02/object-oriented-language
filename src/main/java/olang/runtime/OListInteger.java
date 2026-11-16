package olang.runtime;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс ListInteger языка O. Список неизменяемый: append возвращает новый,
 * поэтому в программе пишут l := l.append(x).
 */
public final class OListInteger {

    private final List<OInteger> items;

    public OListInteger() {
        this(new ArrayList<>());
    }

    public OListInteger(OInteger value) {
        this(new ArrayList<>(List.of(value)));
    }

    public OListInteger(OInteger value, OInteger count) {
        this(new ArrayList<>());
        for (int i = 0; i < count.raw(); i++) {
            items.add(value);
        }
    }

    private OListInteger(List<OInteger> items) {
        this.items = items;
    }

    public OListInteger append(OInteger value) {
        List<OInteger> copy = new ArrayList<>(items);
        copy.add(value);
        return new OListInteger(copy);
    }

    public OInteger head() {
        if (items.isEmpty()) {
            throw new RuntimeException("head() of an empty list");
        }
        return items.get(0);
    }

    public OListInteger tail() {
        if (items.isEmpty()) {
            throw new RuntimeException("tail() of an empty list");
        }
        return new OListInteger(new ArrayList<>(items.subList(1, items.size())));
    }
}
