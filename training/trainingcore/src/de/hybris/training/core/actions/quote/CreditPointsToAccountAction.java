package de.hybris.training.core.actions.quote;

import de.hybris.platform.core.model.user.CustomerModel;
import de.hybris.platform.processengine.action.AbstractProceduralAction;
import de.hybris.platform.task.RetryLaterException;
import de.hybris.training.core.model.LoyaltyRewardProcessModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreditPointsToAccountAction extends AbstractProceduralAction<LoyaltyRewardProcessModel> {
    private static final Logger log= LoggerFactory.getLogger(CreditPointsToAccountAction.class);
    @Override
    public void executeAction(LoyaltyRewardProcessModel process) throws RetryLaterException, Exception {

        final CustomerModel customer=  (CustomerModel) process.getOrder().getUser();


        final int points=process.getRewardPointEarned();

        log.info("[calculated points] crediting:" +points+" points to customer: " + customer.getUid());



    }
}
