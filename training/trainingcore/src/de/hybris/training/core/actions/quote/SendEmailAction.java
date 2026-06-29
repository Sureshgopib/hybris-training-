package de.hybris.training.core.actions.quote;


import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.orderprocessing.model.OrderProcessModel;
import de.hybris.platform.processengine.action.AbstractSimpleDecisionAction;



 public class SendEmailAction extends AbstractSimpleDecisionAction<OrderProcessModel> {

     @Override
     public Transition executeAction(final OrderProcessModel process) {
         OrderModel order = process.getOrder();

         System.out.println("Sending confirmation email for: " + order.getCode());
         return Transition.OK;
     }

 }
