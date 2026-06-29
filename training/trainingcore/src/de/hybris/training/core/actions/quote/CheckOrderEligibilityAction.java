package de.hybris.training.core.actions.quote;

import de.hybris.platform.core.enums.OrderStatus;
import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.processengine.action.AbstractAction;
import de.hybris.platform.task.RetryLaterException;
import de.hybris.training.core.model.LoyaltyRewardProcessModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

public class CheckOrderEligibilityAction extends AbstractAction<LoyaltyRewardProcessModel> {
    public   static final String ELIGIBLE="ELIGIBLE";
    public   static final String NOT_ELIGIBLE="NOT_ELIGIBLE";
    private static final Logger log = LoggerFactory.getLogger(CheckOrderEligibilityAction.class);

    @Override
    public String execute(LoyaltyRewardProcessModel process) throws RetryLaterException, Exception {
            final  OrderModel order=process.getOrder();
            log.info("[checkEligibility] checking order:"+order.getCode());


            if(!OrderStatus.COMPLETED.equals(order.getStatus()))
            {
                log.warn("[checkEligibility] order status is not COMPLETED, skipping.");
                return NOT_ELIGIBLE;
            }

            if(order.getUser()==null || order.getUser().getUid().contains("anonymous"))
            {
                log.warn("[checkEligibility] order user is null or anonymous.");
                return NOT_ELIGIBLE;
            }

            if(order.getTotalPrice()==null || order.getTotalPrice()<=0)
            {
                log.warn("[checkEligibility] order price is empty.");
                return NOT_ELIGIBLE;
            }

            log.info("[checkEligibility] order eligible for loyalty reward");
            return ELIGIBLE;

    }

    @Override
    public Set<String> getTransitions() {
        return AbstractAction.createTransitions(ELIGIBLE, NOT_ELIGIBLE);
    }
}
