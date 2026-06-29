package de.hybris.training.core.actions.quote;


import de.hybris.platform.core.enums.OrderStatus;
import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.orderprocessing.model.OrderProcessModel;
import de.hybris.platform.processengine.action.AbstractSimpleDecisionAction;
import de.hybris.platform.servicelayer.model.ModelService;



public class CancelOrderAction extends AbstractSimpleDecisionAction<OrderProcessModel> {


    private ModelService modelService;



    @Override
        public Transition executeAction(final OrderProcessModel process) {
            OrderModel order = process.getOrder();
            order.setStatus(OrderStatus.CANCELLED);
            modelService.save(order);
            return Transition.OK;
        }
    }

