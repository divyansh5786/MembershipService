package service.eligibility;

import enums.CompositeStrategy;
import entities.user.User;
import lombok.Builder;

import java.util.List;

@Builder
public class CompositeCriteria implements Criteria {
    CompositeStrategy strategy;
    List<Criteria> criteria;

    public boolean isMatch(User user){
        return switch (strategy) {
            case CompositeStrategy.ALL -> criteria.stream().allMatch(c -> c.isMatch(user));
            case CompositeStrategy.ANY -> criteria.stream().anyMatch(c -> c.isMatch(user));
        };
    }
}
