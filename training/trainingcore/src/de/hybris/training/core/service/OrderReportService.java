package de.hybris.training.core.service;

import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.training.core.dao.imple.DefaultOrdersReportDao;

import java.util.Date;
import java.util.List;

public interface OrderReportService {
    List<OrderModel> getOrdersModifiedBefore(Date date);
}
