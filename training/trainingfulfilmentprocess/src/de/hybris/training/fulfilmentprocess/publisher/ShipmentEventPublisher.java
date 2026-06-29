package de.hybris.training.fulfilmentprocess.publisher;

import de.hybris.platform.ordersplitting.model.ConsignmentModel;
import de.hybris.platform.servicelayer.event.EventService;
import de.hybris.training.fulfilmentprocess.Event.ShipmentCarrierEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentEventPublisher
{
    private  static final Logger LOG = LoggerFactory.getLogger(ShipmentEventPublisher.class);
    private EventService eventService;


    public void publishCarrierConfirmation(final ConsignmentModel consignmentModel,final String processCode,final String carrierStatus,final String trackingNumber)
    {
        LOG.info("[{}] Publishing ShipmentCarrierEvent | processCode={} | carrierStatus={}",
                consignmentModel.getCode(), processCode, carrierStatus);


        final ShipmentCarrierEvent event=new ShipmentCarrierEvent(consignmentModel,processCode, consignmentModel.getCode(), carrierStatus,trackingNumber);
    }
}
