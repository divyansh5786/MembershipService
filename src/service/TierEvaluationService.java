package service;

import dataStore.UserLockRegistry;
import entities.MembershipTransitionLog;
import entities.membership.MembershipTier;
import entities.user.User;
import enums.MembershipStatus;
import enums.MembershipTransitionReason;
import exceptions.MembershipException;
import lombok.AllArgsConstructor;


import java.time.LocalDate;
import java.util.Comparator;


import static config.MembershipTiers.SILVER;
import static utils.MembershipUtils.isUserMembershipExpirable;


@AllArgsConstructor
public class TierEvaluationService {
    MembershipQuery queryService;
    UserLockRegistry userLockRegistry;



    private MembershipTier findEligibleTier(User user) {
        return queryService.getAllMembershipTiers().
                stream()
                .sorted(Comparator.comparingInt(MembershipTier::getRank))
                .filter(tier -> tier.getEligibilityCriteria().isMatch(user))
                .findFirst()
                .orElse(SILVER);
    }

    public void evaluateAndPromote(User user){


        userLockRegistry.withLock(user.getId(), ()->{
            if(user.getMemberShipDetails() == null || user.getMemberShipDetails().getStatus() == MembershipStatus.INACTIVE){
                return;
            }

            MembershipTier eligibleTier = findEligibleTier(user);
            MembershipTier currentTier = user.getMemberShipDetails().getTier();

            if(eligibleTier.equals(currentTier)) {
                return;
            }
            MembershipTransitionReason transitionReason = eligibleTier.getRank() > currentTier.getRank()? MembershipTransitionReason.SYSTEM_DOWNGRADE:  MembershipTransitionReason.SYSTEM_UPGRADE;
            changeTier(user, eligibleTier, transitionReason);
        });



    }

    public void changeTier(User user, MembershipTier eligibleTier,  MembershipTransitionReason transitionReason) {
        MembershipTier currentTier = user.getMemberShipDetails().getTier();

        try{
            user.getMemberShipDetails().setTier(eligibleTier);
            MembershipTransitionLog log =  MembershipTransitionLog.builder()
                    .oldMembershipTier(currentTier)
                    .newMembershipTier(eligibleTier)
                    .transitionTime(LocalDate.now())
                    .reason(transitionReason)
                    .build();


            user.getMemberShipDetails().getTransitionLog().add(log);
        }catch(Exception e){
            throw new MembershipException("Error occurred while transitioning user "+ user.getId() + " from " + currentTier.getName() + " to " + eligibleTier.getName(), e);
        }

        System.out.println("Membership Transitioned successfully for user "+ user.getId() + " from " + currentTier.getName() + " to " + eligibleTier.getName() + " because " + transitionReason);
    }

    public void expireMembership(User user) {
        userLockRegistry.withLock(user.getId(), ()->{
            if(isUserMembershipExpirable(user)){
                MembershipTier currentTier = user.getMemberShipDetails().getTier();
                user.getMemberShipDetails().setStatus(MembershipStatus.INACTIVE);

                MembershipTransitionLog log =  MembershipTransitionLog.builder()
                        .oldMembershipTier(currentTier)
                        .transitionTime(LocalDate.now())
                        .reason(MembershipTransitionReason.EXPIRED)
                        .build();

                user.getMemberShipDetails().getTransitionLog().add(log);
            }
        });

    }







}
