package service.eligibility;

import entities.user.User;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class OrderCountCriteria implements Criteria {

    int orderCountThreshold;

    public boolean isMatch(User user){
        return user.getOrderSats().getOrderCounts() >= orderCountThreshold;
    }
}
