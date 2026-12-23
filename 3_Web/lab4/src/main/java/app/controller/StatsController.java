package app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import app.store.ResultsStore;

@Controller
public class StatsController {

    private final ResultsStore resultsStore;

    public StatsController(ResultsStore resultsStore) {
        this.resultsStore = resultsStore;
    }

    @GetMapping("/stats")
    public String stats(Model model) {
        model.addAttribute("total", resultsStore.getTotal());
        model.addAttribute("hits", resultsStore.getHits());
        model.addAttribute("misses", resultsStore.getMisses());
        model.addAttribute("lastClearedAt", resultsStore.getLastClearedAt());
        return "stats";
    }

    @PostMapping("/stats/clear")
    public String clear() {
        resultsStore.clear();
        return "redirect:/stats";
    }
}
