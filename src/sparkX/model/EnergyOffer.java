
package sparkX.model;

import java.time.LocalDateTime;

public class EnergyOffer {

    private String offerId;
    private Seller seller;
    private double offeredUnits;
    private double remainingUnits;
    private double pricePerUnit;
    private LocalDateTime createdAt;
    private OfferStatus status;

    // Normal constructor: creates a new marketplace offer
    public EnergyOffer(String offerId, Seller seller,
                       double offeredUnits, double pricePerUnit) {

        if (offerId == null || offerId.trim().isEmpty()
                || seller == null
                || !Double.isFinite(offeredUnits)
                || !Double.isFinite(pricePerUnit)
                || offeredUnits <= 0
                || pricePerUnit <= 0) {

            throw new IllegalArgumentException(
                "Invalid energy offer."
            );
        }

        if (!seller.reserveUnits(offeredUnits)) {
            throw new IllegalArgumentException(
                "Seller does not have enough available units."
            );
        }

        this.offerId = offerId;
        this.seller = seller;
        this.offeredUnits = offeredUnits;
        this.remainingUnits = offeredUnits;
        this.pricePerUnit = pricePerUnit;
        this.createdAt = LocalDateTime.now();
        this.status = OfferStatus.ACTIVE;
    }

    // Backward-compatible restoration constructor for file versions 1-3.
    public EnergyOffer(String offerId, Seller seller,
                       double offeredUnits, double remainingUnits,
                       double pricePerUnit, LocalDateTime createdAt,
                       boolean active, boolean restoring) {
        this(offerId, seller, offeredUnits, remainingUnits, pricePerUnit,
            createdAt, active
                ? (remainingUnits < offeredUnits
                    ? OfferStatus.PARTIALLY_FILLED : OfferStatus.ACTIVE)
                : (remainingUnits == 0 ? OfferStatus.FILLED : OfferStatus.CANCELLED),
            restoring);
    }

    // Current restoration constructor stores the precise lifecycle state.
    public EnergyOffer(String offerId, Seller seller,
                       double offeredUnits, double remainingUnits,
                       double pricePerUnit, LocalDateTime createdAt,
                       OfferStatus status, boolean restoring) {
        if (!restoring || offerId == null || offerId.trim().isEmpty()
                || seller == null || !Double.isFinite(offeredUnits)
                || !Double.isFinite(remainingUnits) || !Double.isFinite(pricePerUnit)
                || offeredUnits <= 0 || remainingUnits < 0
                || remainingUnits > offeredUnits || pricePerUnit <= 0
                || createdAt == null || status == null
                || ((status == OfferStatus.ACTIVE || status == OfferStatus.PARTIALLY_FILLED)
                    && remainingUnits <= 0)
                || (status == OfferStatus.FILLED && remainingUnits != 0)
                || (status == OfferStatus.CANCELLED && remainingUnits != 0)) {
            throw new IllegalArgumentException("Invalid saved energy offer.");
        }
        this.offerId = offerId;
        this.seller = seller;
        this.offeredUnits = offeredUnits;
        this.remainingUnits = remainingUnits;
        this.pricePerUnit = pricePerUnit;
        this.createdAt = createdAt;
        this.status = status;
    }

    // Records a sale
    public boolean recordSale(double units) {

        if (!isActive() || units <= 0 || units > remainingUnits) {
            return false;
        }

        if (!seller.completeSale(units, pricePerUnit)) {
            return false;
        }

        remainingUnits -= units;

        if (remainingUnits == 0) {
            status = OfferStatus.FILLED;
        } else {
            status = OfferStatus.PARTIALLY_FILLED;
        }

        return true;
    }

    // Cancels an offer
    public void cancelOffer() {

        if (!isActive()) {
            return;
        }

        seller.releaseReservedUnits(remainingUnits);

        remainingUnits = 0;
        status = OfferStatus.CANCELLED;
    }

    public String getOfferId() {
        return offerId;
    }

    public Seller getSeller() {
        return seller;
    }

    public double getOfferedUnits() {
        return offeredUnits;
    }

    public double getRemainingUnits() {
        return remainingUnits;
    }

    public double getPricePerUnit() {
        return pricePerUnit;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isActive() {
        return status == OfferStatus.ACTIVE
            || status == OfferStatus.PARTIALLY_FILLED;
    }

    public OfferStatus getStatus() {
        return status;
    }

    public double getOfferValue() {
        return remainingUnits * pricePerUnit;
    }
}
