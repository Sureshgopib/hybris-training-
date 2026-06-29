package de.hybris.training.core.actions.quote;


import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.orderprocessing.model.OrderProcessModel;
import de.hybris.platform.processengine.action.AbstractSimpleDecisionAction;



    public class ValidateOrderAction extends AbstractSimpleDecisionAction<OrderProcessModel> {

        @Override
        public Transition executeAction(final OrderProcessModel process) {
            OrderModel order = process.getOrder();

            if (order == null || order.getEntries().isEmpty()) {
                return Transition.NOK;   // maps to INVALID → cancelOrder
            }
            return Transition.OK;        // → sendEmail
        }
    }

