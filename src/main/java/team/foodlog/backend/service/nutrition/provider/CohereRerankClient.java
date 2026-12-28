package team.foodlog.backend.service.nutrition.provider;

import com.cohere.api.Cohere;
import com.cohere.api.core.CohereApiException;
import com.cohere.api.core.CohereException;
import com.cohere.api.resources.v2.requests.V2RerankRequest;
import com.cohere.api.resources.v2.types.V2RerankResponseResultsItem;
import java.util.List;
import java.util.OptionalInt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import team.foodlog.backend.properties.CohereProperties;

@Component
@RequiredArgsConstructor
@Slf4j
public class CohereRerankClient {

    private static final float MINIMUM_RELEVANCE_SCORE = 0.20f;

    private final Cohere cohere;

    private final CohereProperties cohereProperties;

    public OptionalInt findBestMatch(String query, List<String> candidates) {
        if (query == null || query.isBlank() || isEmpty(candidates)) {
            return OptionalInt.empty();
        }

        V2RerankRequest rerankRequest = V2RerankRequest.builder()
                .model(cohereProperties.rerank().model())
                .query(query)
                .documents(candidates)
                .topN(candidates.size())
                .build();

        try {
            var results = cohere.v2().rerank(rerankRequest).getResults();

            log.debug("Cohere rerank: model={}, query='{}', candidates={}",
                    cohereProperties.rerank().model(),
                    rerankRequest.getQuery(),
                    candidates.size()
            );

            for (var result : results) {
                int index = result.getIndex();

                log.debug("Cohere result: index={}, score={}, candidate='{}'",
                        index,
                        result.getRelevanceScore(),
                        candidates.get(index)
                );
            }

            if (isEmpty(results)) {
                return OptionalInt.empty();
            }

            V2RerankResponseResultsItem result = results.getFirst();

            float relevanceScore = result.getRelevanceScore();
            if (relevanceScore < MINIMUM_RELEVANCE_SCORE || !Float.isFinite(relevanceScore)) {
                log.debug("No sufficiently relevant match found. Max relevance={}",
                        relevanceScore);

                return OptionalInt.empty();
            }

            int index = result.getIndex();

            if (index < 0 || index >= candidates.size()) {
                return OptionalInt.empty();
            }

            return OptionalInt.of(index);
        } catch (CohereApiException e) {
            log.warn("Cohere rerank request failed: {}", e.toString());
            log.debug("Cohere exception", e);

            return OptionalInt.empty();
        } catch (CohereException e) {
            log.warn("Network error executing Cohere HTTP request occurred: {}", e.getMessage());
            log.debug("Network Cohere exception", e);

            return OptionalInt.empty();
        }
    }

    private static boolean isEmpty(List<?> list) {
        return list == null || list.isEmpty();
    }

}
