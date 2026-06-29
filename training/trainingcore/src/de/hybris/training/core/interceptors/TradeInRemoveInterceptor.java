package de.hybris.training.core.interceptors;

import de.hybris.platform.servicelayer.interceptor.InterceptorContext;
import de.hybris.platform.servicelayer.interceptor.InterceptorException;
import de.hybris.platform.servicelayer.interceptor.RemoveInterceptor;
import de.hybris.training.core.model.GadgetsTradeInModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TradeInRemoveInterceptor implements RemoveInterceptor<GadgetsTradeInModel> {


    private static final Logger log = LoggerFactory.getLogger(TradeInRemoveInterceptor.class);
    @Override
    public void onRemove(GadgetsTradeInModel model, InterceptorContext interceptorContext) throws InterceptorException {

        // Prevent deletion if estimatedValue is still active (greater than 0)
        if (model.getEstimatedValue() != null
                && model.getEstimatedValue() > 0) {
            throw new InterceptorException(
                    "Cannot delete GadgetsTradeIn with active estimated value: "
                            + model.getGadgetId()
            );
        }

        // Prevent deletion if IMEI is registered
        if (model.getImei() != null) {
            throw new InterceptorException(
                    "Cannot delete GadgetsTradeIn with registered IMEI: "
                            + model.getImei()
            );
        }
    }
}

