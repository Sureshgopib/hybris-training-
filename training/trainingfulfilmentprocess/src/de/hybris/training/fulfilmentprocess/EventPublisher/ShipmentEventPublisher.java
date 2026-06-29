package de.hybris.training.fulfilmentprocess.EventPublisher;

import de.hybris.platform.ordersplitting.model.ConsignmentModel;
import de.hybris.platform.servicelayer.event.EventService;
import de.hybris.training.fulfilmentprocess.Event.ShipmentCarrierEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentEventPublisher {


    private static final Logger LOG = LoggerFactory.getLogger(ShipmentEventPublisher.class);
    private EventService eventService;


    public void publishCarrierConfirmation(final ConsignmentModel consignment, final String processCode, final String carrierStatus, final String trackingNumber,final ConsignmentModel model) {
        LOG.info("[{}] Publishing ShipmentCarrierEvent | processCode={} | carrierStatus={}",
                consignment.getCode(), processCode, carrierStatus);


        final ShipmentCarrierEvent event = new ShipmentCarrierEvent(consignment, processCode, carrierStatus, trackingNumber,model.getCode());

        eventService.publishEvent(event);

        LOG.info("[{}] ShipmentCarrierEvent published.", consignment.getCode());
    }

    public EventService getEventService() {
        return eventService;
    }

    public void setEventService(EventService eventService) {
        this.eventService = eventService;
    }
}

