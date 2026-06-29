package de.hybris.training.fulfilmentprocess.actions.order;

import de.hybris.platform.apiregistryservices.action.DynamicProcessEventAction;
import de.hybris.platform.core.model.user.CustomerModel;
import de.hybris.platform.processengine.action.AbstractAction;
import de.hybris.platform.servicelayer.event.EventService;
import de.hybris.platform.task.RetryLaterException;
import de.hybris.training.core.model.LoyaltyRewardProcessModel;
import de.hybris.training.fulfilmentprocess.Event.LoyaltyRewardEmailEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.util.Set;

public class SendRewardEmailAction extends AbstractAction<LoyaltyRewardProcessModel> {


    private EventService eventService;

    private static final Logger LOG = LoggerFactory.getLogger(SendRewardEmailAction.class);

    @Override
    public String execute(final LoyaltyRewardProcessModel process) {
        try {
            final CustomerModel customer = (CustomerModel) process.getOrder().getUser();

            if (customer == null || customer.getContactEmail() == null) {
                return "ERROR";
            }

            // Create and publish email event
            final LoyaltyRewardEmailEvent event = new LoyaltyRewardEmailEvent();
            event.setCustomer(customer);
            event.setOrder(process.getOrder());
            event.setRewardPoints(process.getCalculatedRewardPoints());
            event.setProcess(process);

            eventService.publishEvent(event);

            LOG.info("Email event published for customer {}", customer.getUid());
            return "OK";
        } catch (final Exception e) {
            LOG.error("Error sending email", e);
            return "ERROR";
        }
    }

    @Override
    public Set<String> getTransitions() {
        return CheckTierUpgradeAction.Transition.getStringValues();
    }

    public void setEventService(final EventService eventService) {
        this.eventService = eventService;
    }
}