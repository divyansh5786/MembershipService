package entities.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class User {
    String name ;
    String phone ;
    String email ;
    String id;
    UserOrderSats orderSats;
    UserMembershipDetails memberShipDetails;

}
