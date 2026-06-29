package de.hybris.training.core.interceptors;

import de.hybris.platform.servicelayer.interceptor.InitDefaultsInterceptor;
import de.hybris.platform.servicelayer.interceptor.InterceptorContext;
import de.hybris.platform.servicelayer.interceptor.InterceptorException;
import de.hybris.training.core.enums.GadgetType;
import de.hybris.training.core.enums.TradeInCondition;
import de.hybris.training.core.jalo.GadgetsTradeIn;
import de.hybris.training.core.model.GadgetsTradeInModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TradeInInterceptor implements InitDefaultsInterceptor<GadgetsTradeInModel> {


    private static final Logger Log = LoggerFactory.getLogger(TradeInInterceptor.class);
    @Override
    public void onInitDefaults(GadgetsTradeInModel model, InterceptorContext interceptorContext) throws InterceptorException {


        Log.info("tradeInInterceptor onInitDefaults is activated");
        Log.info("------{}",model.getGadgetId());


        if(model.getGadgettype()==null)
        {
            model.setGadgettype(GadgetType.LAPTOP);
        }

        if(model.getDeviceCondition()==null);
        {
            model.setDeviceCondition(TradeInCondition.GOOD);
        }

        Log.info("these are the values for the gadgettype->{},DeviceCondition-.{},serialNumber->{}",model.getGadgettype(),model.getDeviceCondition(),model.getSerial_number());
    }
}
