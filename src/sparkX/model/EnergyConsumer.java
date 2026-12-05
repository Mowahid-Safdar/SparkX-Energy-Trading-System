package sparkX.model;

/** Operations available to participants who purchase energy. */
public interface EnergyConsumer {
    double getRequiredUnits();
    double getMaxPricePerUnit();
    boolean recordPurchase(double units, double pricePerUnit);
}
