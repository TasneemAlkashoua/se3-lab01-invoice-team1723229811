package hw2.facade;

import hw2.state.Order;

/** FACADE pattern - subsystem class 2: prepares the shipment and creates a tracking number. */
public class ShippingService {

    private int lastShipmentNumber = 1000;

    /** Schedules the shipment and stores the tracking number in the order. */
    public String scheduleShipment(Order order) {
        lastShipmentNumber++;
        String tracking = "TRK-" + lastShipmentNumber;
        order.setTrackingNumber(tracking);
        System.out.println("[SHIPPING] Shipment scheduled for order #" + order.getId()
                + " (tracking " + tracking + ").");
        return tracking;
    }
}
