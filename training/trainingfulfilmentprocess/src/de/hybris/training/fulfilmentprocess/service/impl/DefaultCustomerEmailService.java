package de.hybris.training.fulfilmentprocess.service.impl;

import de.hybris.training.fulfilmentprocess.service.CustomerEmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DefaultCustomerEmailService implements CustomerEmailService
{
    private static final Logger LOG = LoggerFactory.getLogger(DefaultCustomerEmailService.class);

    @Override
    public void sendShipmentNotification(
            final String customerEmail,
            final String orderCode,
            final String carrierCode,
            final String trackingNumber)
    {
        // Replace this with your real Hybris EmailService call
        // or JavaMail or any other email provider.
        LOG.info("Sending shipment notification | to={} | order={} | carrier={} | tracking={}",
                customerEmail, orderCode, carrierCode, trackingNumber);

        // Example using Hybris EmailService (wire it in via setter):
        // emailService.send(buildEmailContext(customerEmail, orderCode, carrierCode, trackingNumber));
    }
}
