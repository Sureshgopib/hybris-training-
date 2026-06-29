package de.hybris.training.core.interceptors;

import de.hybris.platform.servicelayer.interceptor.InterceptorContext;
import de.hybris.platform.servicelayer.interceptor.InterceptorException;
import de.hybris.platform.servicelayer.interceptor.LoadInterceptor;
import de.hybris.training.core.jalo.GadgetsTradeIn;
import de.hybris.training.core.model.GadgetsTradeInModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TradeInLoadInterceptor implements LoadInterceptor<GadgetsTradeInModel> {

    private final static Logger log = LoggerFactory.getLogger(TradeInLoadInterceptor.class);
    @Override
    public void onLoad(GadgetsTradeInModel model, InterceptorContext interceptorContext) throws InterceptorException {

        log.info("Load GadgetsTradeInModel initiated");
        if(model.getSerial_number()==null)
        {
            throw new InterceptorException("GadgetsTradeInModel  serial number cannot be null");
        }


        if(model.getDeviceCondition()==null)
        {
            throw new InterceptorException("GadgetsTradeInModel  device condition cannot be null");
        }
    }
}
