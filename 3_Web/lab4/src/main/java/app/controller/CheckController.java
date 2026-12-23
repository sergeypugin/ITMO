package app.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import app.model.PointResult;
import app.model.PointView;
import app.service.AreaChecker;
import app.store.ResultsStore;

@Controller
public class CheckController {

    private final ResultsStore resultsStore;
    private final AreaChecker areaChecker;

    public CheckController(final ResultsStore resultsStore, final AreaChecker areaChecker) {
        this.resultsStore = resultsStore;
        this.areaChecker = areaChecker;
    }

    @GetMapping("/workspace")
    public String workspace(final Model model) {
        final List<PointView> results = new ArrayList<>(resultsStore.getResults().stream().map(PointView::of).toList());
        Collections.reverse(results);
        model.addAttribute("results", results);
        return "workspace";
    }

    @PostMapping(value = "/check", produces = "application/json")
    @ResponseBody
    public PointView check(@RequestParam(value = "x", required = false) final String x,
                           @RequestParam(value = "y", required = false) final String y,
                           @RequestParam(value = "r", required = false) final String r) {
        final long startedAt = System.nanoTime();
        final double xValue = parseFinite(x, "X");
        final double yValue = parseFinite(y, "Y");
        final double rValue = parseFinite(r, "R");
        validateX(xValue);
        validateY(yValue);
        validateR(rValue);

        final boolean hit = areaChecker.contains(xValue, yValue, rValue);
        final double executionTimeMs = (System.nanoTime() - startedAt) / 1_000_000.0;
        final PointResult result = new PointResult(xValue, yValue, rValue, hit, new Date(), executionTimeMs);
        resultsStore.add(result);
        return PointView.of(result);
    }

    // JSON вместо страницы ошибки WildFly: клиент в app.js ждёт parse-able ответ даже на 400
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidation(final IllegalArgumentException exception) {
        return Map.of("error", exception.getMessage());
    }

    private double parseFinite(final String raw, final String name) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Укажите значение " + name + ".");
        }

        final String normalized = raw.trim().replace(',', '.');
        if (!normalized.matches("[+-]?\\d*\\.?\\d+")) {
            throw new IllegalArgumentException(name + " должно быть числом.");
        }

        final double value = Double.parseDouble(normalized);
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " должно быть конечным числом.");
        }
        return value;
    }

    private void validateX(final double x) {
        if (x < -5 || x > 5) {
            throw new IllegalArgumentException("X должен быть в диапазоне [-5; 5].");
        }
    }

    private void validateY(final double y) {
        if (y < -5 || y > 3) {
            throw new IllegalArgumentException("Y должен быть в диапазоне [-5; 3].");
        }
    }

    private void validateR(final double r) {
        if (r < 1 || r > 5 || r != Math.rint(r)) {
            throw new IllegalArgumentException("R должен быть целым числом от 1 до 5.");
        }
    }
}
