package entities.user;

import enums.Cohorts;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class UserOrderSats {
    int orderCounts;
    int monthlyOrderValue;
    Cohorts cohort;
}
