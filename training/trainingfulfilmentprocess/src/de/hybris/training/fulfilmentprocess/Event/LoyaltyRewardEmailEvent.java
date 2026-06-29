package de.hybris.training.fulfilmentprocess.Event;

import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.core.model.user.CustomerModel;
import de.hybris.platform.servicelayer.event.events.AbstractEvent;
import de.hybris.training.core.model.LoyaltyRewardProcessModel;

public class LoyaltyRewardEmailEvent extends AbstractEvent {
    private CustomerModel customer;
    private OrderModel order;
    private Integer rewardPoints;
    private LoyaltyRewardProcessModel process;

    public LoyaltyRewardEmailEvent()
    {
        super();
    }

    public CustomerModel getCustomer()
    {
        return customer;
    }

    public void setCustomer(final CustomerModel customer)
    {
        this.customer = customer;
    }

    public OrderModel getOrder()
    {
        return order;
    }

    public void setOrder(final OrderModel order)
    {
        this.order = order;
    }

    public Integer getRewardPoints()
    {
        return rewardPoints;
    }

    public void setRewardPoints(final Integer rewardPoints)
    {
        this.rewardPoints = rewardPoints;
    }

    public LoyaltyRewardProcessModel getProcess()
    {
        return process;
    }

    public void setProcess(final LoyaltyRewardProcessModel process)
    {
        this.process = process;
    }
}



