package de.hybris.training.core.AttributeHandlers;

import de.hybris.platform.servicelayer.model.attribute.DynamicAttributeHandler;
import de.hybris.training.core.model.ElectronicsProductModel;

import java.time.LocalDate;
import java.time.ZoneId;

public class IsUnderWarrantyHandler implements DynamicAttributeHandler<Boolean,ElectronicsProductModel> {
    @Override
    public Boolean get(ElectronicsProductModel product) {
        if (product.getPurchaseDate() == null) {
            return false;
        }
        if (product.getWarrantyMonths() == null) {
            return false;
        }

        LocalDate purchasedate = product.getPurchaseDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        //calcualte the expiry date
        LocalDate expiryDate = purchasedate.plusMonths(product.getWarrantyMonths());

        return LocalDate.now().isBefore(expiryDate);
    }

    @Override
    public void set(ElectronicsProductModel model, Boolean value)
    {
        throw new UnsupportedOperationException("isWarranty ia an read only  computed attribute ");

    }
}
