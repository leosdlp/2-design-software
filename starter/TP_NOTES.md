# TP notes

## KISS

`com.taverne.kiss` now keeps the feature in 5 Java files: `TabController`, `TabCalculationService`, `OrderRequest`, `Item`, `CalculationResult`.
Each file maps directly to the current need: one endpoint, one readable calculation service, and three DTO/model classes for the request and response payloads.

## YAGNI

`com.taverne.yagni` now keeps only the files needed today: `Reservation` and `ReservationController`.
The remaining code only supports creating reservations, listing them, and validating `guestCount` between 1 and 10.
