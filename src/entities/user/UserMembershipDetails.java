package entities.user;

import entities.MembershipTransitionLog;
import enums.MembershipStatus;
import entities.membership.MembershipPlan;
import entities.membership.MembershipTier;
import enums.MembershipTransitionReason;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class UserMembershipDetails {
    MembershipTier tier;
    MembershipPlan plan;
    LocalDate startDate;
    LocalDate endDate;
    MembershipStatus status;
    List<MembershipTransitionLog> transitionLog;

}
