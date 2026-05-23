package entities.membership;

import lombok.Getter;
import service.eligibility.Criteria;
import entities.benefits.AccessBenefit;
import entities.benefits.DeliveryBenefit;
import entities.benefits.DiscountBenefit;
import entities.benefits.SupportBenefit;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Getter
@Builder
@AllArgsConstructor
public final class MembershipTier {
    private String name;
    private int baseMonthlyPrice;
    private DeliveryBenefit deliveryBenefit;
    private DiscountBenefit discountBenefit;
    private AccessBenefit accessBenefit;
    private SupportBenefit supportBenefit;
    private Criteria eligibilityCriteria;
    private int rank;

    @Override
    public boolean equals(Object other){
        if(other == null) return false;
        if(!(other instanceof MembershipTier otherTier))return false;

        return name==null? otherTier.getName()==null: this.name.equalsIgnoreCase(otherTier.getName());
    }
    @Override
    public int hashCode(){
        return name==null? 0: name.toLowerCase().hashCode();
    }
}
