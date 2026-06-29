package de.hybris.training.core.service.imple;

import de.hybris.platform.core.model.user.CustomerModel;

public interface LoyaltyAccountService {

    void addPoints(CustomerModel customer,int points);
}
