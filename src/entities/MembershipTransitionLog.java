package entities;

import entities.membership.MembershipTier;
import enums.MembershipTransitionReason;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
@Builder
public class MembershipTransitionLog {
    MembershipTier oldMembershipTier;
    MembershipTier newMembershipTier;
    MembershipTransitionReason reason;
    LocalDate transitionTime;
}
