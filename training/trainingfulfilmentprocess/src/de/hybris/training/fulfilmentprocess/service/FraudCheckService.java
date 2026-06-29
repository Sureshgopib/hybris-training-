package de.hybris.training.fulfilmentprocess.service;

import com.training.facades.FraudCheckResponse;
import de.hybris.platform.core.model.order.AbstractOrderModel;
import de.hybris.platform.core.model.order.OrderModel;
import org.springframework.http.ResponseEntity;

public interface FraudCheckService {

    public ResponseEntity<FraudCheckResponse> fraudCheck(AbstractOrderModel order,String token);
}
