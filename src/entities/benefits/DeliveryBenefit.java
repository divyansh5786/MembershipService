package entities.benefits;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class DeliveryBenefit {
    private int freeDeliveryThreshold;
    private boolean fasterDelivery;
    private boolean isFreeDelivery;

}
