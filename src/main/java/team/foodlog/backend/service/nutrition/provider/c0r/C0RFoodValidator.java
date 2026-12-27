package team.foodlog.backend.service.nutrition.provider.c0r;

import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import team.foodlog.backend.service.nutrition.provider.FoodValidator;

@Component
@RequiredArgsConstructor
public class C0RFoodValidator implements FoodValidator<C0RFood> {

    private final Validator validator;

    @Override
    public boolean isValid(C0RFood food) {
        return food != null && validator.validate(food).isEmpty();
    }

}
