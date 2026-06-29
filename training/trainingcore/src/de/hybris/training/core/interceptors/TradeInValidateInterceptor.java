package de.hybris.training.core.interceptors;

import de.hybris.platform.servicelayer.interceptor.InterceptorContext;
import de.hybris.platform.servicelayer.interceptor.InterceptorException;
import de.hybris.platform.servicelayer.interceptor.ValidateInterceptor;
import de.hybris.training.core.model.GadgetsTradeInModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TradeInValidateInterceptor implements ValidateInterceptor<GadgetsTradeInModel> {

    private static final Logger log = LoggerFactory.getLogger(TradeInValidateInterceptor.class);
    @Override
    public void onValidate(GadgetsTradeInModel model, InterceptorContext interceptorContext) throws InterceptorException {

        log.info("Validate interceptors for  GadgetsTradeInModel is activated");

        if(model.getSerial_number()==null)
        {
            throw new InterceptorException("GadgetsTradeInModel  serial number cannot be null");
        }

        if(model.getGadgettype()==null)
        {
            throw new InterceptorException("GadgetsTradeInModel  gadgettype cannot be null");
        }
        if(model.getImei()==null || model.getImei()<0)
        {
            throw new InterceptorException("GadgetsTradeInModel  imei cannot be null");
        }

    }
}
