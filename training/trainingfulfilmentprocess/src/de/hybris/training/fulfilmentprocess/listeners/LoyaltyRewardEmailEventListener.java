package de.hybris.training.fulfilmentprocess.listeners;

import de.hybris.platform.core.GenericSearchConstants;
import de.hybris.platform.processengine.BusinessProcessService;
import de.hybris.platform.servicelayer.event.impl.AbstractEventListener;
import de.hybris.training.fulfilmentprocess.Event.LoyaltyRewardEmailEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoyaltyRewardEmailEventListener extends AbstractEventListener<LoyaltyRewardEmailEvent> {

    private BusinessProcessService businessProcessService;
    private static final Logger LOG = LoggerFactory.getLogger(LoyaltyRewardEmailEventListener.class);

    @Override
    protected void onEvent(LoyaltyRewardEmailEvent event) {

        LOG.info("Received email event for customer: {}", event.getCustomer().getUid());

        try
        {
            // TODO: Call your email service here
            // For example: emailService.sendLoyaltyRewardEmail(event.getCustomer(), ...);

            LOG.info("Email sent successfully to: {}", event.getCustomer().getContactEmail());

            // Trigger the wait node by publishing EMAIL_SENT event
            businessProcessService.triggerEvent(
                    event.getProcess(),
                    "EMAIL_SENT"
            );

            LOG.info("Triggered EMAIL_SENT event for process: {}", event.getProcess().getCode());
        }
        catch (final Exception e)
        {
            LOG.error("Error sending email: {}", e.getMessage(), e);

            // Trigger the wait node by publishing EMAIL_FAILED event
            businessProcessService.triggerEvent(
                    event.getProcess(),
                    "EMAIL_FAILED"
            );

            LOG.info("Triggered EMAIL_FAILED event for process: {}", event.getProcess().getCode());
        }
    }
}
