package app.store;

import java.util.Date;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.LongAdder;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.ApplicationScope;

import app.model.PointResult;

@Component
@ApplicationScope
public class ResultsStore {

    private static final int MAX_RESULTS = 1000;

    private final CopyOnWriteArrayList<PointResult> results = new CopyOnWriteArrayList<>();
    private final LongAdder total = new LongAdder();
    private final LongAdder hits = new LongAdder();
    private final LongAdder misses = new LongAdder();
    private volatile Date lastClearedAt;

    public synchronized void add(PointResult result) {
        results.add(result);
        if (results.size() > MAX_RESULTS) {
            results.remove(0);
        }
        total.increment();
        if (result.hit()) {
            hits.increment();
        } else {
            misses.increment();
        }
    }

    public synchronized void clear() {
        results.clear();
        total.reset();
        hits.reset();
        misses.reset();
        lastClearedAt = new Date();
    }

    public long getHits() {
        return hits.sum();
    }

    public Date getLastClearedAt() {
        Date snapshot = lastClearedAt;
        return snapshot == null ? null : new Date(snapshot.getTime());
    }

    public long getMisses() {
        return misses.sum();
    }

    public List<PointResult> getResults() {
        return List.copyOf(results);
    }

    public long getTotal() {
        return total.sum();
    }
}
