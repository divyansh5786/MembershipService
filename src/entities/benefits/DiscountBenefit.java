package entities.benefits;

import enums.Categories;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
@Builder
public final class DiscountBenefit {
    private int extraDiscountPercent;
    private List<String> productIds;
    private List<Categories> productCategories;
    private List<String>coupons;
}
