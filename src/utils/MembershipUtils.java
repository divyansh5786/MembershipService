package utils;

import entities.membership.MembershipTier;
import entities.user.User;
import enums.MembershipStatus;

import java.time.LocalDate;

public class MembershipUtils {

    public static boolean isUserEligible(User user, MembershipTier membershipTier) {
        return membershipTier.getEligibilityCriteria().isMatch(user);
    }

    public static boolean hasUserActivePlan(User user) {
        if(user.getMemberShipDetails() == null){
            return false;
        }
        return user.getMemberShipDetails().getStatus().equals(MembershipStatus.ACTIVE);
    }

    public static boolean isUserMembershipExpirable(User user) {
        if(!hasUserActivePlan(user)){
            return false;
        }
        return user.getMemberShipDetails().getEndDate().isBefore(LocalDate.now());
    }

}
