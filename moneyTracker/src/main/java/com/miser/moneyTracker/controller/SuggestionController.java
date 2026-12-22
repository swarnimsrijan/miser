package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.request.FeedbackRequest;
import com.miser.moneyTracker.dto.response.FeedbackResponse;
import com.miser.moneyTracker.dto.response.Suggestion;
import com.miser.moneyTracker.service.SuggestionService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/suggestions")
@RequiredArgsConstructor
public class SuggestionController {

    private final SuggestionService suggestionService;

    /**
     * Ranked ways to spend less (by estimated ₹/month × confidence), each with
     * its evidence. Dismissed and done ones are hidden for 90 days.
     */
    @Operation(operationId = "listSuggestions") // explicit, so other controllers' generated ids don't shift
    @GetMapping
    public List<Suggestion> list() {
        return suggestionService.suggestions();
    }

    /** Accept, dismiss or mark a suggestion done. 404 if it isn't one of the user's current suggestions. */
    @Operation(operationId = "suggestionFeedback")
    @PostMapping("/{key}/feedback")
    public FeedbackResponse feedback(@PathVariable String key, @Valid @RequestBody FeedbackRequest request) {
        if (key.length() > 160) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No such suggestion");
        return suggestionService.recordFeedback(key, request.getAction());
    }
}
