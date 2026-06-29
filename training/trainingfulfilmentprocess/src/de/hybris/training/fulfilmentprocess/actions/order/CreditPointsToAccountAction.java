package de.hybris.training.fulfilmentprocess.actions.order;

import de.hybris.platform.core.model.user.CustomerModel;
import de.hybris.platform.processengine.action.AbstractAction;
import de.hybris.platform.processengine.action.AbstractSimpleDecisionAction;
import de.hybris.platform.servicelayer.model.ModelService;
import de.hybris.platform.task.RetryLaterException;
import de.hybris.training.core.model.LoyaltyRewardProcessModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public class CreditPointsToAccountAction extends AbstractAction<LoyaltyRewardProcessModel>
{

    private ModelService modelService;

    private static final Logger LOG = LoggerFactory.getLogger(CreditPointsToAccountAction.class);


    protected enum Transition {
        OK, ERROR;

        public static Set<String> getStringValues() {
            final Set<String> res = new HashSet<String>();

            for (CheckOrderEligibilityAction.Transition transition : CheckOrderEligibilityAction.Transition.values()) {
                res.add(transition.toString());
            }
            return res;
        }
    }

    @Override
    public String execute(LoyaltyRewardProcessModel loyaltyRewardProcessModel) throws RetryLaterException, Exception {

            try
            {
                final CustomerModel customer = (CustomerModel) loyaltyRewardProcessModel.getOrder().getUser();
                final Integer points = loyaltyRewardProcessModel.getCalculatedRewardPoints();

                if (customer == null || points == null)
                {
                    return "ERROR";
                }

                // Add points to customer
                Integer currentPoints = customer.getLoyaltyPoints() != null ? customer.getLoyaltyPoints() : 0;
                customer.setLoyaltyPoints(currentPoints + points);

                modelService.save(customer);

                LOG.info("Credited {} points. Customer total: {}", points, customer.getLoyaltyPoints());
                return "OK";
            }
            catch (final Exception e)
            {
                LOG.error("Error crediting points", e);
                return "ERROR";
            }
        }

    @Override
    public Set<String> getTransitions() {
        return Transition.getStringValues();
    }

    public void setModelService(final ModelService modelService)
        {
            this.modelService = modelService;
        }
    }






