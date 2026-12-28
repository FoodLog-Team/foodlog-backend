package team.foodlog.backend.service.nutrition.provider;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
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

    private final CohereRerankClient cohereRerankClient;

    public <F extends ProviderFood> Optional<F> findBestMatch(String query, List<F> candidates) {
        if (query == null || query.isBlank() || candidates == null || candidates.isEmpty()) {
            return Optional.empty();
        }

        String normalizedQuery = normalize(query);

        Optional<F> exactMatch = candidates.stream()
                .filter(food -> normalize(food.name()).equals(normalizedQuery))
                .findFirst();

        if (exactMatch.isPresent()) {
            log.debug("Exact match: {}", exactMatch.get().name());
            return exactMatch;
        }

        List<String> candidatesNames = candidates.stream()
                .map(F::name)
                .toList();

        OptionalInt cohereResultIndex = cohereRerankClient.findBestMatch(query, candidatesNames);
        if (cohereResultIndex.isPresent()) {
            return Optional.of(candidates.get(cohereResultIndex.getAsInt()));
        }

        return candidates.stream()
                .filter(food -> hasMatchingMainIngredient(normalizedQuery, food.name()))
                .map(food -> {
                    int score = FuzzySearch.weightedRatio(
                            normalizedQuery,
                            normalize(food.name())
                    );

                    log.debug(
                            "Food similarity: name='{}', candidate='{}', score={}",
                            normalizedQuery, food.name(), score
                    );

                    return Map.entry(food, score);
                })
                .filter(entry -> entry.getValue() >= MINIMUM_SIMILARITY)
                .max(Comparator.comparingInt(Map.Entry::getValue))
                .map(Map.Entry::getKey);

    }

    private static boolean hasMatchingMainIngredient(String query, String candidate) {
        String mainIngredient = query.split(",")[0].trim();

        boolean matches = Arrays.stream(normalize(candidate).split(","))
                .anyMatch(token -> FuzzySearch.weightedRatio(mainIngredient, token.trim())
                        >= MAIN_INGREDIENT_MINIMUM_SIMILARITY);

        log.debug(
                "Main ingredient matching: query='{}', candidate='{}', matches={}",
                mainIngredient, candidate, matches
        );

        return matches;
    }

    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N},\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

}
