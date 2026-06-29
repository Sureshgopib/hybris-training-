package de.hybris.training.core.dao;

import de.hybris.platform.core.model.order.OrderModel;

import java.util.Date;
import java.util.List;

public interface OrdersReportDao {

    List<OrderModel> findOrdersModifiedBefore(Date date);

}
