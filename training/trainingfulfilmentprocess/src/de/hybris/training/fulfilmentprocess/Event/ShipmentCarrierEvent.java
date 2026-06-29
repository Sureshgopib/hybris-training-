package de.hybris.training.fulfilmentprocess.Event;

import de.hybris.platform.ordersplitting.model.ConsignmentModel;
import de.hybris.platform.servicelayer.event.events.AbstractEvent;

public class ShipmentCarrierEvent extends AbstractEvent
{

    private static final long serialVersionUID = 1L;

    private final String processCode;
    private final String consignmentCode;
    private final String carrierStatus;
    private final String trackingNumber;

    public ShipmentCarrierEvent(
            final ConsignmentModel source,
            final String processCode,
            final String consignmentCode,
            final String carrierStatus,
            final String trackingNumber)
    {
        super(source);
        this.processCode     = processCode;
        this.consignmentCode = consignmentCode;
        this.carrierStatus   = carrierStatus;
        this.trackingNumber  = trackingNumber;
    }

    public String getProcessCode()
    {
        return processCode;
    }

    public String getConsignmentCode()
    {
        return consignmentCode;
    }

    public String getCarrierStatus()
    {
        return carrierStatus;
    }

    public String getTrackingNumber()
    {
        return trackingNumber;
    }
}
