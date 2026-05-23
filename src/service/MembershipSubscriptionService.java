package service;

import dataStore.UserLockRegistry;
import entities.MembershipTransitionLog;
import enums.MembershipStatus;
import enums.MembershipTransitionReason;
import exceptions.MembershipException;
import entities.membership.MembershipPlan;
import entities.membership.MembershipTier;
import entities.user.User;
import entities.user.UserMembershipDetails;
import lombok.AllArgsConstructor;
import utils.MembershipUtils;

import java.time.LocalDate;
import java.util.ArrayList;

@AllArgsConstructor
public class MembershipSubscriptionService {

    UserLockRegistry userLockRegistry;

    public void subscribe(User user, MembershipTier membershipTier, MembershipPlan membershipPlan) {

        userLockRegistry.withLock(user.getId(), ()->{
            if(MembershipUtils.hasUserActivePlan(user)){
                throw new MembershipException("User already has active plan.");
            }if(!MembershipUtils.isUserEligible(user, membershipTier)){
                throw  new MembershipException("User is not eligible for this membership tier.");
            }

            UserMembershipDetails userMembership = new UserMembershipDetails(membershipTier, membershipPlan, LocalDate.now(), LocalDate.now().plusMonths(membershipPlan.getDuration()), MembershipStatus.ACTIVE, new ArrayList<>());
            user.setMemberShipDetails(userMembership);

            MembershipTransitionLog log =  MembershipTransitionLog.builder()
                    .newMembershipTier(membershipTier)
                    .transitionTime(LocalDate.now())
                    .reason(MembershipTransitionReason.USER_SUBSCRIBED)
                    .build();

            user.getMemberShipDetails().getTransitionLog().add(log);
            System.out.println("Membership Subscribed successfully for user "+ user.getId() + " membershipTier  " + membershipTier.getName());
        });
    }


    public void cancelSubscription(User user) {

        userLockRegistry.withLock(user.getId(), ()->{
            if(!MembershipUtils.hasUserActivePlan(user)){
                throw  new MembershipException("User does not have any active plan.");
            }
            user.getMemberShipDetails().setStatus(MembershipStatus.INACTIVE);

            MembershipTier membershipTier  = user.getMemberShipDetails().getTier();

            MembershipTransitionLog log =  MembershipTransitionLog.builder()
                    .oldMembershipTier(membershipTier)
                    .transitionTime(LocalDate.now())
                    .reason(MembershipTransitionReason.USER_UNSUBSCRIBED)
                    .build();

            user.getMemberShipDetails().getTransitionLog().add(log);
            System.out.println("Membership Cancelled successfully for user "+ user.getId() + " membershipTier  " + membershipTier.getName());
        });
    }
}
