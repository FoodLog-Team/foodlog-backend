package team.foodlog.backend.service.nutrition.provider;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.xdrop.fuzzywuzzy.FuzzySearch;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class FoodMatcher {

    public static final int MINIMUM_SIMILARITY = 80;

    public static final int MAIN_INGREDIENT_MINIMUM_SIMILARITY = 80;

    public Optional<Long> findBestMatch(String query, Map<Long, String> candidates) {
        String normalizedQuery = normalize(query);

        Optional<Long> exactMatch = candidates.entrySet().stream()
                .filter(entry -> normalize(entry.getValue()).equals(normalizedQuery))
                .map(Map.Entry::getKey)
                .findFirst();

        if (exactMatch.isPresent()) {
            log.debug("Exact match: {}", exactMatch.get());
            return exactMatch;
        }

        return candidates.entrySet().stream()
                .filter(entry -> hasMatchingMainIngredient(query, entry.getValue()))
                .map(entry -> {
                    int score = FuzzySearch.weightedRatio(
                            normalizedQuery,
                            normalize(entry.getValue())
                    );

                    log.debug(
                            "Food similarity: query='{}', candidate='{}', score={}",
                            normalizedQuery, entry.getValue(), score
                    );

                    return Map.entry(entry.getKey(), score);
                })
                .filter(entry -> entry.getValue() >= MINIMUM_SIMILARITY)
                .max(Comparator.comparingInt(Map.Entry::getValue))
                .map(Map.Entry::getKey);
    }

    private boolean hasMatchingMainIngredient(String query, String candidate) {
        String mainIngredient = normalize(query).split(",")[0].trim();

        boolean matches = Arrays.stream(normalize(candidate).split(","))
                .anyMatch(token -> FuzzySearch.weightedRatio(mainIngredient, token.trim())
                        >= MAIN_INGREDIENT_MINIMUM_SIMILARITY);

        log.debug(
                "Main ingredient matching: query='{}', candidate='{}', matches={}",
                mainIngredient, candidate, matches
        );

        return matches;
    }

    private String normalize(String value) {
        return value.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N},\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

}
