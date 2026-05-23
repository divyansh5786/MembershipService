package service;

import entities.membership.MembershipPlan;
import entities.membership.MembershipTier;
import entities.user.User;
import entities.user.UserMembershipDetails;
import utils.MembershipUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static config.MembershipTiers.*;

public class MembershipQuery {


    public ArrayList<MembershipTier> getAllMembershipTiers() {
        return new ArrayList<>(Arrays.asList(SILVER, GOLD, PLATINUM));
    }

    public List<MembershipTier> getUserEligibleMembershipTier(MembershipPlan membershipPlan, User user) {

        return Stream.of(SILVER, GOLD, PLATINUM)
                .filter(tier -> MembershipUtils.isUserEligible(user, tier))
                .collect(Collectors.toList());
    }

    public double getMembershipPlanPrice(MembershipTier tier, MembershipPlan plan){
        return plan.getPrice(tier);
    }

    public UserMembershipDetails getMembershipDetails(User user){
        return user.getMemberShipDetails();
    }
}
