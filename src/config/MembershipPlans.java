package config;

import entities.membership.MembershipPlan;


public class MembershipPlans {
    public static MembershipPlan MONTHLY = MembershipPlan.builder()
            .duration(1)
            .multiplicationFactor(1)
            .build();

    public static MembershipPlan QUARTERLY = MembershipPlan.builder()
            .duration(3)
            .multiplicationFactor(2.75)
            .build();

    public static MembershipPlan ANNUALLY = MembershipPlan.builder()
            .duration(12)
            .multiplicationFactor(10)
            .build();

}
