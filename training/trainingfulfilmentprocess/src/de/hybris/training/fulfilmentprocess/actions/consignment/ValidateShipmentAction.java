package de.hybris.training.fulfilmentprocess.actions.consignment;

import de.hybris.platform.ordersplitting.model.ConsignmentModel;
import de.hybris.platform.ordersplitting.model.ConsignmentProcessModel;
import de.hybris.platform.processengine.action.AbstractAction;
import de.hybris.platform.processengine.action.AbstractSimpleDecisionAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class    ValidateShipmentAction extends AbstractSimpleDecisionAction<ConsignmentProcessModel>
{

    private  final Logger LOG= LoggerFactory.getLogger(ValidateShipmentAction.class);

    public Transition executeAction(final ConsignmentProcessModel consignmentProcessModel)
    {
       ConsignmentModel consignment= consignmentProcessModel.getConsignment();
       LOG.info("[{}] validateShipmentAction started | processCode={}",consignment.getCode(), consignment.getCode());


       if(consignment.getCarrier()==null || consignment.getCarrier().trim().isEmpty())
       {
           LOG.error("[{}] Carrier code is missing. Cannot proceed. Returning NOK.", consignment.getCode());
           return Transition.NOK;
       }


       if(consignment.getTrackingID()==null || consignment.getTrackingID().trim().isEmpty())
       {
           LOG.error("[{}] Tracking ID is missing. Cannot proceed. Returning NOK.", consignment.getCode());
           return Transition.NOK;
       }



       LOG.info("[{}] Validation passed | carrierCode={} | trackingID={}",consignment.getCode(), consignment.getTrackingID());


        LOG.info("[{}] Returning OK. Process will PAUSE at waitForCarrierConfirmation.", consignment.getCode());
         return Transition.OK;
    }

}
