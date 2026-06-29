package de.hybris.training.core.service;

import de.hybris.training.core.dto.AbandonedCartData;

import java.util.Date;
import java.util.List;

public interface AbandonedCartService {

    List<AbandonedCartData> findAbandonedCarts(int abandonedDays);

    void sendReportToBusinessTeam(List<AbandonedCartData> carts, String fromAddress,String toAddress, int abandonedDays);

}
