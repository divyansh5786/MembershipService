package entities.benefits;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class SupportBenefit {
    private boolean prioritySupport;

}
