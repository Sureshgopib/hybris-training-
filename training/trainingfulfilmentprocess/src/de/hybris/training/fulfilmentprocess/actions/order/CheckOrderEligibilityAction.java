package de.hybris.training.fulfilmentprocess.actions.order;

import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.processengine.action.AbstractAction;
import de.hybris.platform.task.RetryLaterException;
import de.hybris.training.core.model.LoyaltyRewardProcessModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public class CheckOrderEligibilityAction extends AbstractAction<LoyaltyRewardProcessModel> {


    private static final Logger LOG = LoggerFactory.getLogger(CheckOrderEligibilityAction.class);

    protected enum Transition {
        ELIGIBLE, NOT_ELIGIBLE;

        public static Set<String> getStringValues() {
            final Set<String> res = new HashSet<String>();

            for (Transition transition : Transition.values()) {
                res.add(transition.toString());
            }
            return res;
        }

    }


    @Override
    public String execute(LoyaltyRewardProcessModel loyaltyRewardProcessModel) throws RetryLaterException, Exception {

        LOG.info("PROCESS: " + loyaltyRewardProcessModel.getCode() + " IS BEING PROCESSED" + getClass().getSimpleName());

      final OrderModel order = loyaltyRewardProcessModel.getOrder();


        if(order !=null && order.getTotalPrice() !=null && order.getTotalPrice() >=100.0)
        {
            LOG.info("Order {} is eligible", order.getCode());
            return "ELIGIBLE";
        }

        LOG.warn("Order {} is NOT eligible", order != null ? order.getCode() : "NULL");
        return "NOT_ELIGIBLE";
    }

    @Override
    public Set<String> getTransitions() {
        return Transition.getStringValues();
    }
}






