package de.hybris.training.core.actions.quote;

import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.processengine.action.AbstractSimpleDecisionAction;
import de.hybris.platform.task.RetryLaterException;
import de.hybris.training.core.model.LoyaltyRewardProcessModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CalculateRewardPointsAction extends AbstractSimpleDecisionAction<LoyaltyRewardProcessModel> {

    private static final Logger log = LoggerFactory.getLogger(CalculateRewardPointsAction.class);
    private static final double  POINTS_PER_UNIT=1.0;
    @Override
    public Transition executeAction(LoyaltyRewardProcessModel process) throws RetryLaterException, Exception {

       final  OrderModel order=process.getOrder();
       log.info("[calcualate points] calculating points for order: "+order.getCode());

       final double total=order.getTotalPrice();
       final int points=(int)Math.floor(total* POINTS_PER_UNIT);
       process.setRewardPointEarned(points);
       modelService.save(process);

       log.info("[calculated points] order total:" +total+" points earned :"+points);
       return Transition.OK;


    }
}
