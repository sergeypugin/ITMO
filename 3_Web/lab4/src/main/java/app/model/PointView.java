package app.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public record PointView(double x, double y, double r, boolean hit,
                        long checkedAt, String checkedAtText, String executionTimeMsText) {

    public static PointView of(PointResult result) {
        SimpleDateFormat format = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
        Date checkedAt = result.checkedAt();
        String executionTimeMsText = String.format(Locale.forLanguageTag("ru"), "%.3f", result.executionTimeMs());
        return new PointView(result.x(), result.y(), result.r(), result.hit(),
                checkedAt.getTime(), format.format(checkedAt), executionTimeMsText);
    }
}
