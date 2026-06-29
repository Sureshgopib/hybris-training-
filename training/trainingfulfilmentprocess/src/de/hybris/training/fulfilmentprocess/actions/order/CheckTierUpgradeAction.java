package de.hybris.training.fulfilmentprocess.actions.order;

import de.hybris.platform.core.model.user.CustomerModel;
import de.hybris.platform.processengine.action.AbstractAction;
import de.hybris.training.core.model.LoyaltyRewardProcessModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public class CheckTierUpgradeAction extends AbstractAction<LoyaltyRewardProcessModel> {
    private static final Logger LOG = LoggerFactory.getLogger(CheckTierUpgradeAction.class);


    protected enum Transition {
        UPGRADE_NEEDED, NO_UPGRADE;

        public static Set<String> getStringValues() {
            final Set<String> res = new HashSet<String>();

            for (CheckOrderEligibilityAction.Transition transition : CheckOrderEligibilityAction.Transition.values()) {
                res.add(transition.toString());
            }
            return res;
        }

    }

    @Override
    public String execute(final LoyaltyRewardProcessModel process) {
        final CustomerModel customer = (CustomerModel) process.getOrder().getUser();
        final Integer points = customer.getLoyaltyPoints();

        if (points == null) {
            return "NO_UPGRADE";
        }

        // Simple tier logic: Silver @ 500, Gold @ 1500, Platinum @ 3000
        String currentTier = customer.getLoyaltyTier();
        String nextTier = null;

        if (points >= 3000 && !"PLATINUM".equals(currentTier)) {
            nextTier = "PLATINUM";
        } else if (points >= 1500 && !"GOLD".equals(currentTier)) {
            nextTier = "GOLD";
        } else if (points >= 500 && !"SILVER".equals(currentTier)) {
            nextTier = "SILVER";


            if (nextTier != null) {
                process.setNextLoyaltyTier(nextTier);
                LOG.info("Customer {} can upgrade to {}", customer.getUid(), nextTier);
                return "UPGRADE_NEEDED";
            }
            return "NO_UPGRADE";
        }


        return currentTier;
    }

    @Override
    public Set<String> getTransitions() {
        return getTransitions();
    }
}

