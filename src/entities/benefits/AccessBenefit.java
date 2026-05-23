package entities.benefits;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.util.List;

@AllArgsConstructor
@Getter
@Builder
public final class AccessBenefit {
    private boolean earlyAccessToSale;
    private List<String> exclusiveDeals;
}
