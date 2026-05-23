package service.eligibility;

import entities.user.User;
import lombok.AllArgsConstructor;


@AllArgsConstructor
public class MonthlyOrderValueCriteria implements Criteria {
    int monthlyOrderThreshold;

    public boolean isMatch(User user){
        return user.getOrderSats().getMonthlyOrderValue() >= monthlyOrderThreshold;
    }
}
