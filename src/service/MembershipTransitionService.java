package service;

import dataStore.UserLockRegistry;
import enums.MembershipStatus;
import entities.membership.MembershipTier;
import entities.user.User;
import enums.MembershipTransitionReason;
import exceptions.MembershipException;
import lombok.AllArgsConstructor;
import utils.MembershipUtils;

@AllArgsConstructor
public class MembershipTransitionService {
    TierEvaluationService tierEvaluationService;
    UserLockRegistry userLockRegistry;


    public void upgrade(User user, MembershipTier membershipTier) {

        userLockRegistry.withLock(user.getId(), ()->{
            if(!MembershipUtils.hasUserActivePlan(user)){
                throw  new MembershipException("User does not have any active plan.");
            }if(!MembershipUtils.isUserEligible(user, membershipTier)){
                throw  new MembershipException("User is not eligible for this membership tier.");
            }

            if(user.getMemberShipDetails().getTier().getRank() <= membershipTier.getRank()){
                throw  new MembershipException("Tier is ranked below current tier");
            }
            tierEvaluationService.changeTier(user, membershipTier, MembershipTransitionReason.USER_UPGRADE);
        });
    }


    public void downgrade(User user,MembershipTier membershipTier) {
        userLockRegistry.withLock(user.getId(), ()->{
            if(!MembershipUtils.hasUserActivePlan(user)){
                throw  new MembershipException("User does not have any active plan.");
            }if(!MembershipUtils.isUserEligible(user, membershipTier)){
                throw  new MembershipException("User is not eligible for this membership tier.");
            }

            if(user.getMemberShipDetails().getTier().getRank() >= membershipTier.getRank()){
                throw  new MembershipException("Tier is ranked above current tier");
            }

            tierEvaluationService.changeTier(user, membershipTier, MembershipTransitionReason.USER_DOWNGRADE);
        });
    }
}
