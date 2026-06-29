package de.hybris.training.core.dto;

import java.util.Date;

public class AbandonedCartData
{
    private String  cartCode;
    private String  customerName;
    private String  customerEmail;
    private Double  totalPrice;
    private String  currency;
    private Integer itemCount;
    private Date lastModified;
    private Integer daysSinceModified;

    public String getCartCode() {
        return cartCode;
    }

    public void setCartCode(String cartCode) {
        this.cartCode = cartCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Integer getItemCount() {
        return itemCount;
    }

    public void setItemCount(Integer itemCount) {
        this.itemCount = itemCount;
    }

    public Date getLastModified() {
        return lastModified;
    }

    public void setLastModified(Date lastModified) {
        this.lastModified = lastModified;
    }

    public Integer getDaysSinceModified() {
        return daysSinceModified;
    }

    public void setDaysSinceModified(Integer daysSinceModified) {
        this.daysSinceModified = daysSinceModified;
    }

    @Override
    public String toString() {
        return "AbandonedCartData{" +
                "cartCode='" + cartCode + '\'' +
                ", customerName='" + customerName + '\'' +
                ", customerEmail='" + customerEmail + '\'' +
                ", totalPrice=" + totalPrice +
                ", currency='" + currency + '\'' +
                ", itemCount=" + itemCount +
                ", lastModified=" + lastModified +
                ", daysSinceModified=" + daysSinceModified +
                '}';
    }
}
