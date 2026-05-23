package service;

import dataStore.UserDataSource;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class SchedularService {
    TierEvaluationService tierEvaluationService;

    public void changeUsersTier(){
        UserDataSource.getAllUsers().parallelStream().forEach(user ->{
                try{
                    tierEvaluationService.evaluateAndPromote(user);
                } catch (Exception e){
                    System.out.println(e.getMessage());
                }});
        }

    public void expireTransition(){
        UserDataSource.getAllUsers().parallelStream().forEach(user ->  {
            try{
                tierEvaluationService.expireMembership(user);
            }catch (Exception e) {
                System.out.println(e.getMessage());
            }});
    }
}
