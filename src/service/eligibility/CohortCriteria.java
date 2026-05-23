package service.eligibility;

import enums.Cohorts;
import entities.user.User;
import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class CohortCriteria implements Criteria {
    List<Cohorts> cohorts;

    public boolean isMatch(User user){
        return cohorts.contains(user.getOrderSats().getCohort());
    }
}
