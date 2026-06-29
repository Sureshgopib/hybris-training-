package de.hybris.training.fulfilmentprocess.listeners;

import de.hybris.platform.ordersplitting.model.ConsignmentProcessModel;
import de.hybris.platform.processengine.BusinessProcessService;
import de.hybris.platform.servicelayer.event.impl.AbstractEventListener;
import de.hybris.platform.servicelayer.model.ModelService;
import de.hybris.training.fulfilmentprocess.Event.ShipmentCarrierEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



public class ShipmentCarrierEventListener extends AbstractEventListener<ShipmentCarrierEvent> {


    private static final Logger LOG= LoggerFactory.getLogger(ShipmentCarrierEventListener.class);


    private BusinessProcessService businessProcessService;
    private ModelService modelService;

    @Override
    protected void onEvent(ShipmentCarrierEvent shipmentCarrierEvent) {

        final String ProcessCode = shipmentCarrierEvent.getProcessCode();
        final String consignmentCode = shipmentCarrierEvent.getConsignmentCode();
        final String carrierStatus = shipmentCarrierEvent.getCarrierStatus();
        final String trackingNumber = shipmentCarrierEvent.getTrackingNumber();

        LOG.info("[{}] ShipmentCarrierEvent received | processCode={} | carrierStatus={}", consignmentCode, ProcessCode, carrierStatus);


        ConsignmentProcessModel process = findProcess(ProcessCode, consignmentCode);


        if (process == null) {
            return;
        }


        final boolean saved = saveCarrierDataOnProcess(process, carrierStatus, trackingNumber, consignmentCode);

        if (!saved) {
            return;
        }


        final String eventName = ProcessCode + "_CarrierConfirmed";

        LOG.info("[{}] Calling triggerEvent with eventName: [{}]", consignmentCode, eventName);

        triggerProcessEvent(eventName, ProcessCode);
    }



    private ConsignmentProcessModel findProcess(final String ProcessCode, final String consignmentCode) {
        try {
            final ConsignmentProcessModel process = (ConsignmentProcessModel) businessProcessService.getProcess(ProcessCode);

            if (process == null) {
                LOG.error("[{}] No ConsignmentProcess found for processCode: [{}]. "
                        + "Cannot unblock the wait node.", consignmentCode, ProcessCode);
                return null;
            }

            LOG.info("[{}] Found ConsignmentProcess | state={}",
                    consignmentCode, process.getState());

            return process;
        } catch (final Exception ex) {
            LOG.error("[{}] Exception looking up process for processCode: [{}]", consignmentCode, ProcessCode, ex);
            return null;
        }
    }



    private boolean  saveCarrierDataOnProcess(final ConsignmentProcessModel process, final String carrierStatus, final String trackingNumber, final String consignmentCode)
    {
        try
        {
        process.setCarrierStatus(carrierStatus);
        process.setTrackingNumber(trackingNumber);
        modelService.save(process);

        LOG.info("[{}] Carrier data saved on process | carrierStatus={} | trackingNumber={}",
                consignmentCode, carrierStatus, trackingNumber);

        return true;
    }
        catch (final Exception ex)
    {
        LOG.error("[{}] Failed to save carrier data on ConsignmentProcess. "
                        + "triggerEvent will NOT be called to prevent action reading null data.",
                consignmentCode, ex);
        return false;
    }
}

/**
 * Calls businessProcessService.triggerEvent() to unblock the wait node.
 * Logs the outcome.
 */
private void triggerProcessEvent(final String eventName, final String consignmentCode)
{
    try
    {
        businessProcessService.triggerEvent(eventName);

        LOG.info("[{}] triggerEvent called successfully. "
                        + "Wait node unblocked. sendShipmentNotificationAction will now run.",
                consignmentCode);
    }
    catch (final Exception ex)
    {
        LOG.error("[{}] triggerEvent failed for eventName: [{}]",
                consignmentCode, eventName, ex);
    }
}

// ── Setters — Spring XML calls these to inject dependencies ──────

public void setBusinessProcessService(
        final BusinessProcessService businessProcessService)
{
    this.businessProcessService = businessProcessService;
}

public void setModelService(final ModelService modelService)
{
    this.modelService = modelService;
}
}











