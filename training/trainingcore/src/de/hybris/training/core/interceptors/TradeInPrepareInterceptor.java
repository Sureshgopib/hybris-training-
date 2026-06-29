package de.hybris.training.core.interceptors;

import de.hybris.platform.servicelayer.interceptor.InterceptorContext;
import de.hybris.platform.servicelayer.interceptor.InterceptorException;
import de.hybris.platform.servicelayer.interceptor.PrepareInterceptor;
import de.hybris.training.core.model.GadgetsTradeInModel;

public class TradeInPrepareInterceptor implements PrepareInterceptor<GadgetsTradeInModel> {
    @Override
    public void onPrepare(GadgetsTradeInModel model, InterceptorContext interceptorContext) throws InterceptorException {
        if (model.getEstimatedValue() == null) {
            model.setEstimatedValue(0.0);
        }

        // Trim brand string to avoid whitespace issues
        if (model.getBrand() != null) {
            model.setBrand(model.getBrand().trim());
        }

        // Trim model string
        if (model.getModel() != null) {
            model.setModel(model.getModel().trim());
        }

        // Trim color string
        if (model.getColor() != null) {
            model.setColor(model.getColor().trim());
        }

        // Default RAM to 0 if not provided (optional field)
        if (model.getRAM() == null) {
            model.setRAM(0);
        }

        // Default storageCapacity to 0 if not provided (optional field)
        if (model.getStorageCapacity() == null) {
            model.setStorageCapacity(0);
        }


    }
}
