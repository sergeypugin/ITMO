package app.model;

import java.io.Serializable;
import java.util.Date;

public record PointResult(double x, double y, double r, boolean hit, Date checkedAt, double executionTimeMs)
        implements Serializable {

    private static final long serialVersionUID = 1L;

    public PointResult {
        checkedAt = new Date(checkedAt.getTime());
    }

    @Override
    public Date checkedAt() {
        return new Date(checkedAt.getTime());
    }
}
