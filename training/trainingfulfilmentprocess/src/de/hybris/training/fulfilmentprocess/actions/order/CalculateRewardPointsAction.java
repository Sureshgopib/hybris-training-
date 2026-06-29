package de.hybris.training.fulfilmentprocess.actions.order;

import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.processengine.action.AbstractAction;
import de.hybris.platform.processengine.action.AbstractSimpleDecisionAction;
import de.hybris.platform.task.RetryLaterException;
import de.hybris.training.core.model.LoyaltyRewardProcessModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;


public class CalculateRewardPointsAction extends AbstractAction<LoyaltyRewardProcessModel> {

    private static final Logger LOG = LoggerFactory.getLogger(CalculateRewardPointsAction.class);

    protected enum Transition {
        OK,ERROR;

        public static Set<String> getStringValues() {
            final Set<String> res = new HashSet<String>();

            for (CheckOrderEligibilityAction.Transition transition : CheckOrderEligibilityAction.Transition.values()) {
                res.add(transition.toString());
            }
            return res;
        }

    }

    @Override
    public String execute(LoyaltyRewardProcessModel loyaltyRewardProcessModel) throws RetryLaterException, Exception {
        final OrderModel order=loyaltyRewardProcessModel.getOrder();

        if(order ==null || order.getTotalPrice()<=0)
        {
            return Transition.ERROR.toString();
        }

        final int points = (int) (order.getTotalPrice() / 10);
        loyaltyRewardProcessModel.setCalculatedRewardPoints(points);

        LOG.info("Calculated {} points for order {}", points, order.getCode());
        return "OK";
    }


    @Override
    public Set<String> getTransitions() {
        return Transition.getStringValues();
    }
}
