package service.eligibility;

import entities.user.User;

public interface Criteria {
    public boolean isMatch(User user);
}
