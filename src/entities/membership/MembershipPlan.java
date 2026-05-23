package entities.membership;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MembershipPlan {
    int duration;
    double multiplicationFactor;

    public double getPrice(MembershipTier tier){
        return tier.getBaseMonthlyPrice()*multiplicationFactor;
    }

}
