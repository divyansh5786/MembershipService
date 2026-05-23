package config;

import enums.Cohorts;
import enums.CompositeStrategy;
import service.eligibility.CohortCriteria;
import service.eligibility.CompositeCriteria;
import service.eligibility.MonthlyOrderValueCriteria;
import service.eligibility.OrderCountCriteria;
import entities.benefits.AccessBenefit;
import entities.benefits.DeliveryBenefit;
import entities.benefits.DiscountBenefit;
import entities.benefits.SupportBenefit;
import entities.membership.MembershipTier;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MembershipTiers {
    public static MembershipTier SILVER = MembershipTier.builder()
            .name("Silver")
            .baseMonthlyPrice(100)
            .accessBenefit(
                    AccessBenefit.builder()
                            .earlyAccessToSale(true)
                            .exclusiveDeals(new ArrayList<>())
                            .build())
            .supportBenefit(
                    SupportBenefit.builder()
                            .prioritySupport(false)
                            .build())
            .discountBenefit(
                    DiscountBenefit.builder()
                            .extraDiscountPercent(5)
                            .productIds(new ArrayList<>(Arrays.asList("101", "102")))
                            .build())
            .deliveryBenefit(
                    DeliveryBenefit.builder()
                            .fasterDelivery(false)
                            .isFreeDelivery(false)
                            .freeDeliveryThreshold(199)
                            .build())
            .eligibilityCriteria(
                    CompositeCriteria.builder()
                            .strategy(CompositeStrategy.ALL)
                            .criteria(List.of(new CohortCriteria(List.of(Cohorts.DEFAULT)), new OrderCountCriteria(20), new MonthlyOrderValueCriteria(8000)))
                            .build())
            .rank(3)
            .build();

    public static MembershipTier GOLD = MembershipTier.builder()
            .name("gold")
            .baseMonthlyPrice(250)
            .accessBenefit(
                    AccessBenefit.builder()
                            .earlyAccessToSale(true)
                            .exclusiveDeals(new ArrayList<>())
                            .build())
            .supportBenefit(
                    SupportBenefit.builder()
                            .prioritySupport(false)
                            .build())
            .discountBenefit(DiscountBenefit.builder()
                    .extraDiscountPercent(5)
                    .productIds(new ArrayList<>(Arrays.asList("101", "102")))
                    .build())
            .deliveryBenefit(
                    DeliveryBenefit.builder()
                            .fasterDelivery(false)
                            .isFreeDelivery(false)
                            .freeDeliveryThreshold(199)
                            .build())
            .eligibilityCriteria(
                    CompositeCriteria.builder()
                            .strategy(CompositeStrategy.ALL)
                            .criteria(List.of(new CohortCriteria(List.of(Cohorts.DEFAULT)), new OrderCountCriteria(40), new MonthlyOrderValueCriteria(16000)))
                            .build())
            .rank(2)
            .build();


    public static MembershipTier PLATINUM = MembershipTier.builder()
            .name("Platinum")
            .baseMonthlyPrice(400)
            .accessBenefit(
                    AccessBenefit.builder()
                            .earlyAccessToSale(true)
                            .exclusiveDeals(new ArrayList<>(Arrays.asList("deals")))
                            .build())
            .supportBenefit(
                    SupportBenefit.builder()
                            .prioritySupport(false)
                            .build())
            .discountBenefit(
                    DiscountBenefit.builder()
                            .extraDiscountPercent(5)
                            .productIds(new ArrayList<>(Arrays.asList("101", "102")))
                            .build())
            .deliveryBenefit(
                    DeliveryBenefit.builder()
                            .fasterDelivery(false)
                            .isFreeDelivery(false)
                            .freeDeliveryThreshold(199)
                            .build())
            .eligibilityCriteria(
                    CompositeCriteria.builder()
                            .strategy(CompositeStrategy.ALL)
                            .criteria(List.of(new CohortCriteria(List.of(Cohorts.DEFAULT)), new OrderCountCriteria(60), new MonthlyOrderValueCriteria(25000)))
                            .build())
            .rank(1)
            .build();

}
