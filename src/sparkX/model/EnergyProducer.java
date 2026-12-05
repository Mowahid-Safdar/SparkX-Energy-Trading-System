package sparkX.model;

/** Operations available to participants who generate and sell energy. */
public interface EnergyProducer {
    double generateDailyEnergy();
    double getAvailableUnits();
    boolean reserveUnits(double units);
}
