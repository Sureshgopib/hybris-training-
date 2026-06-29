package de.hybris.training.core.service.imple;

import de.hybris.platform.core.model.product.ProductModel;

import java.util.Date;
import java.util.List;

public interface MaxOrderService {


     List<ProductModel> getMaxOrderedProductBetweenDates(Date startDate, Date endDate);
}
