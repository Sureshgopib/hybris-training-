package de.hybris.training.core.service.imple;

import de.hybris.platform.core.model.product.ProductModel;
import de.hybris.training.core.suggestion.dao.impl.MaxOrderProductDao;

import java.util.Date;
import java.util.List;

public class DefaultMaxOrderProductService implements MaxOrderService {

    private MaxOrderProductDao maxOrderProductDao;

    public MaxOrderProductDao getMaxOrderProductDao() {
        return maxOrderProductDao;
    }

    public void setMaxOrderProductDao(MaxOrderProductDao maxOrderProductDao) {
        this.maxOrderProductDao = maxOrderProductDao;
    }

    @Override
    public List<ProductModel> getMaxOrderedProductBetweenDates(Date startDate, Date endDate) {
        Date fromDate = startDate;
        Date toDate = endDate;
        return maxOrderProductDao.findMaxOrderedProductForDateRange(fromDate,toDate);
    }


}
