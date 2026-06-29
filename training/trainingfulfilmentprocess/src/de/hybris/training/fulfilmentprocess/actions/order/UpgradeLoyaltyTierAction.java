package de.hybris.training.fulfilmentprocess.actions.order;

import de.hybris.platform.core.model.user.CustomerModel;
import de.hybris.platform.processengine.action.AbstractAction;
import de.hybris.platform.servicelayer.model.ModelService;
import de.hybris.platform.task.RetryLaterException;
import de.hybris.training.core.model.LoyaltyRewardProcessModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

public class UpgradeLoyaltyTierAction extends AbstractAction<LoyaltyRewardProcessModel> {

    private ModelService modelService;

    private static final Logger LOG = LoggerFactory.getLogger(UpgradeLoyaltyTierAction.class);
    @Override
    public String execute(LoyaltyRewardProcessModel loyaltyRewardProcessModel) throws RetryLaterException, Exception {
        try
        {
            final CustomerModel customer = (CustomerModel) loyaltyRewardProcessModel.getOrder().getUser();
            final String nextTier = loyaltyRewardProcessModel.getNextLoyaltyTier();

            if (customer == null || nextTier == null)
            {
                return "ERROR";
            }

            // Update tier
            customer.setLoyaltyTier(nextTier);
            modelService.save(customer);

            LOG.info("Upgraded customer {} to tier {}", customer.getUid(), nextTier);
            return "OK";
        }
        catch (final Exception e)
        {
            LOG.error("Error upgrading tier", e);
            return "ERROR";
        }
    }

    public void setModelService(final ModelService modelService)
    {
        this.modelService = modelService;
    }


    @Override
    public Set<String> getTransitions() {
        return Set.of();
    }
}
