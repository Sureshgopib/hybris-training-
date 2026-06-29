package de.hybris.training.core.interceptors.Gadgets;

import de.hybris.platform.servicelayer.interceptor.InitDefaultsInterceptor;
import de.hybris.platform.servicelayer.interceptor.InterceptorContext;
import de.hybris.platform.servicelayer.interceptor.InterceptorException;
import de.hybris.training.core.enums.GadgetType;
import de.hybris.training.core.enums.TradeInCondition;
import de.hybris.training.core.model.GadgetsTradeInModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;

public class GadgetsTradeInDefaultInterceptors implements InitDefaultsInterceptor<GadgetsTradeInModel> {

    private static final Logger LOGGER = LoggerFactory.getLogger(GadgetsTradeInDefaultInterceptors.class);

    @Override
    public void onInitDefaults(GadgetsTradeInModel model, InterceptorContext interceptorContext) throws InterceptorException {
        if (interceptorContext.isNew(model) && model !=null) {
                model.setGadgettype(GadgetType.MOBILE);
                model.setDeviceCondition(TradeInCondition.GOOD);
                Random random = new Random(1000);
                model.setGadgetId(random.nextInt());
            }


    }
}
