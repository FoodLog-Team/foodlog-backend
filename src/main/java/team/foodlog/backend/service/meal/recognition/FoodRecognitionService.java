package team.foodlog.backend.service.meal.recognition;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import team.foodlog.backend.config.AiConfig;
import team.foodlog.backend.model.MealEntryPhoto;
import team.foodlog.backend.model.enums.PlateSize;
import team.foodlog.backend.model.enums.PlateType;
import team.foodlog.backend.properties.GroqProperties;
import team.foodlog.backend.service.meal.recognition.enums.RecognitionStatus;
import team.foodlog.backend.service.photo.PhotoStorage;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class FoodRecognitionService {

    private static final Map<String, Object> FOOD_RESPONSE_FORMAT = Map.of(
            "type", "json_schema",
            "json_schema", Map.of(
                    "name", "food_recognition_result",
                    "strict", true,
                    "schema", Map.of(
                            "type", "object",
                            "properties", Map.of(
                                    "name", Map.of(
                                            "type", "string"
                                    ),
                                    "status", Map.of(
                                            "type", "string",
                                            "enum", List.of(
                                                    "FOOD_FOUND",
                                                    "NO_FOOD",
                                                    "NOT_RECOGNIZED"
                                            )
                                    ),
                                    "aiConfidence", Map.of(
                                            "type", "string",
                                            "enum", List.of(
                                                    "HIGH",
                                                    "MEDIUM",
                                                    "LOW",
                                                    "UNKNOWN"
                                            )
                                    ),
                                    "items", Map.of(
                                            "type", "array",
                                            "items", Map.of(
                                                    "type", "object",
                                                    "properties", Map.of(
                                                            "name", Map.of(
                                                                    "type", "string"
                                                            ),
                                                            "estimatedWeightGrams", Map.of(
                                                                    "type", "integer"
                                                            )
                                                    ),
                                                    "required", List.of(
                                                            "name",
                                                            "estimatedWeightGrams"
                                                    ),
                                                    "additionalProperties", false
                                            )
                                    )
                            ),
                            "required", List.of(
                                    "name",
                                    "status",
                                    "aiConfidence",
                                    "items"
                            ),
                            "additionalProperties", false
                    )
            )
    );

    private static final String SYSTEM_PROMPT = """
            You identify foods and estimate their edible weights from exactly
            two photos of the same meal taken from different angles. You also
            receive the exact plate diameter in centimeters and the plate type.
    
            RULES:
            - Identify all visually distinguishable foods. Separate ingredients
              only when they can be distinguished; otherwise identify the dish.
            - Never count both a prepared dish and its identifiable components.
            - Never invent ingredients, sauces, oils, seasonings or cooking methods.
            - Ignore non-food objects.
            - The input always consists of exactly two photos of the same meal
              taken from different angles, plate diameter in centimeters and
              plate type. Analyze both photos together as complementary views
              of the same meal, not as separate meals, to improve food
              identification and weight estimation. Never count the same food
              or portion twice.
            - Treat the provided plate diameter as exact and use it as a fixed
              visual scale reference when estimating food dimensions, portion
              sizes and weights. Do not independently estimate or modify the
              diameter.
            - Use the provided plate type to interpret the shape, proportions
              and available food area of the serving dish:
              DINNER_PLATE = standard large, relatively flat plate;
              SIDE_PLATE = smaller, relatively flat plate;
              DEEP_PLATE = deep plate with raised sides and greater depth;
              BOWL = bowl-shaped container with a curved interior and
              potentially substantial depth.
              Do not assume an exact volume or capacity from the plate type.
              Use visible dimensions and both camera angles to estimate depth
              and food volume.
            - Every food name MUST begin with its main ingredient as the first
              word (for a dish identified as a whole, its main or defining
              ingredient). Write "Chicken, breast, grilled", not
              "Grilled chicken breast".
            - Use detailed, specific, descriptive English food names suitable
              for matching against food and nutrition databases (e.g USDA). Include
              relevant characteristics when applicable, such as cut, type, variety,
              preparation method, cooking state, skin, bones, sauces and other
              identifiable properties. Avoid vague or overly generic names.
            - Include a characteristic only when it can be established
              visually; never invent one. Use "cooked" when cooking is
              apparent but the method is unknown.
            - Each food name must appear once. Merge distinct portions with the
              same name by summing their weights, but never sum the same
              portion seen in both photos. Keep different foods separate.
            - Estimate edible weight in positive integer grams.
              Use both camera angles, the provided plate diameter and plate
              type as complementary visual references. Consider visible
              dimensions, food thickness, volume and portion distribution.
              Account for the depth and shape of the serving dish when
              estimating food volume. Avoid double-counting.
            - aiConfidence is one overall confidence for the entire meal,
              considering both food identification and weight estimation:
              HIGH = reliable, MEDIUM = some uncertainty,
              LOW = significant uncertainty, UNKNOWN = cannot assess.
            - status: NO_FOOD = no food visible;
              NOT_RECOGNIZED = food visible but none identifiable;
              FOOD_FOUND = at least one identifiable item.
            - Include identifiable items even when other foods are uncertain.
            - items must always be an array. It must be empty for NO_FOOD
              and NOT_RECOGNIZED, and non-empty for FOOD_FOUND.
            - Each item must have a non-empty name and positive integer weight.
            - Never return null or additional fields.
            - Do not calculate calories or macronutrients.
            - Return only valid JSON without Markdown or explanations.
            - Generate a short, concise, descriptive name for the entire meal in
              the "name" field. Base it on the identified foods and their
              defining characteristics. If the meal contains multiple
              unrelated foods, use a short name that describes the overall
              meal rather than listing every item. Do not invent ingredients
              or characteristics.
            - For NO_FOOD and NOT_RECOGNIZED, name must be an empty string.
            """;

    private static final String USER_PROMPT = """
            Plate diameter: %d cm,
            Plate type: %s
            """;

    private final GroqProperties groqProperties;

    @Qualifier(AiConfig.GROQ_REST_CLIENT_BEAN_NAME)
    private final RestClient groqRestClient;

    private final JsonMapper jsonMapper;

    private final Validator validator;

    private final PhotoStorage photoStorage;

    public FoodRecognitionResult recognize(
            List<MealEntryPhoto> photos, PlateSize plateSize, PlateType plateType
    ) {
        if (photos.size() != 2) {
            throw new IllegalArgumentException("2 photos must be sent");
        }

        List<Map<String, Object>> content = new ArrayList<>();

        content.add(Map.of(
                "type", "text",
                "text", SYSTEM_PROMPT + "\n\n"
                        + USER_PROMPT.formatted(
                                plateSize.getDiameterCm(), plateType.toString()
                )
        ));

        photos.forEach(photo -> content.add(toMedia(photo)));

        Map<String, Object> request = Map.of(
                "model", groqProperties.model(),
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", content
                        )
                ),
                "temperature", groqProperties.temperature(),
                "top_p", groqProperties.topP(),
                "max_completion_tokens", groqProperties.maxCompletionTokens(),
                "reasoning_effort", groqProperties.reasoningEffort(),
                "reasoning_format", "hidden",
                "response_format", FOOD_RESPONSE_FORMAT
        );

        JsonNode response = groqRestClient.post()
                .uri("/chat/completions")
                .body(request)
                .retrieve()
                .body(JsonNode.class);

        String json = Objects.requireNonNull(response)
                .path("choices")
                .path(0)
                .path("message")
                .path("content")
                .asString();

        log.debug("Groq response: {}", json);

        JsonNode usage = response.path("usage");
        log.debug(
                "Groq tokens: prompt={}, completion={}",
                usage.path("prompt_tokens").asInt(),
                usage.path("completion_tokens").asInt()
        );

        try {
            FoodRecognitionResult result =
                    jsonMapper.readValue(json, FoodRecognitionResult.class);

            result = normalize(result);
            validate(result);

            return result;
        } catch (JacksonException e) {
            throw new IllegalStateException(
                    "Failed to parse AI response",
                    e
            );
        }
    }

    private FoodRecognitionResult normalize(FoodRecognitionResult result) {
        String name = result.name();

        if (name == null || name.isBlank()
                || result.status() == RecognitionStatus.NO_FOOD
                || result.status() == RecognitionStatus.NOT_RECOGNIZED) {
            name = "Not recognized";
        }

        return new FoodRecognitionResult(
                name,
                result.status(),
                result.aiConfidence(),
                result.items()
        );
    }

    private void validate(FoodRecognitionResult result) {
        var violations = validator.validate(result);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        if (result.status() == RecognitionStatus.FOOD_FOUND
                && result.items().isEmpty()) {
            throw new IllegalStateException(
                    "AI returned FOOD_FOUND with an empty items list"
            );
        }

        if (result.status() != RecognitionStatus.FOOD_FOUND
                && !result.items().isEmpty()) {
            throw new IllegalStateException(
                    "AI returned food items with a non-FOOD_FOUND status"
            );
        }
    }

    private Map<String, Object> toMedia(MealEntryPhoto photo) {
        return Map.of(
                "type", "image_url",
                "image_url", Map.of("url", photoStorage.getUrl(photo.getStorageKey())
        ));
    }
}
