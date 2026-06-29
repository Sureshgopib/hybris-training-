package de.hybris.training.core.service.imple;

import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.training.core.dao.OrdersReportDao;
import de.hybris.training.core.service.OrderReportService;

import java.util.Date;
import java.util.List;

public class DefaultOrderReportService implements OrderReportService {
    private OrdersReportDao ordersReportDao;



    @Override
    public List<OrderModel> getOrdersModifiedBefore(Date date) {
        return ordersReportDao.findOrdersModifiedBefore(date);
    }

    public void setOrdersReportDao(OrdersReportDao ordersReportDao)
    {
        this.ordersReportDao = ordersReportDao;
    }
}
