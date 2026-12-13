package ua.edu.nupp.kpp.server;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CourierServerUnitTest {

    @Test
    @DisplayName("Тест №1: стандартний час доставки (24 год) дає F1 = 0")
    void factor1StandardHoursReturnsZero() {
        assertEquals(0.0, RiskCalculator.factor1(24.0), 1e-9);
    }

    @Test
    @DisplayName("Тест №2: термінова доставка (6 год) дає F1 = 75")
    void factor1UrgentDeliveryCalculatesPercentage() {
        assertEquals(75.0, RiskCalculator.factor1(6.0), 1e-9);
    }

    @Test
    @DisplayName("Тест №3: миттєва доставка (0 год) обмежується верхньою межею F1 = 100")
    void factor1ZeroHoursReturnsHundred() {
        assertEquals(100.0, RiskCalculator.factor1(0.0), 1e-9);
    }

    @Test
    @DisplayName("Тест №4: розрахунок фактора затримки F2 (30 хв із 120 хв = 25)")
    void factor2CalculatesDelayPercentage() {
        assertEquals(25.0, RiskCalculator.factor2(30.0), 1e-9);
        assertEquals(100.0, RiskCalculator.factor2(180.0), 1e-9);
    }

    @Test
    @DisplayName("Тест №5: розрахунок фактора чутливості вантажу F3 від оголошеної вартості")
    void factor3CalculatesShipmentSensitivity() {
        assertEquals(30.0, RiskCalculator.factor3(1500.0), 1e-9);
        assertEquals(100.0, RiskCalculator.factor3(7000.0), 1e-9);
    }

    @Test
    @DisplayName("Тест №6: винятки при некоректних (від'ємних або NaN) вхідних параметрах факторів")
    void factorsThrowOnInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> RiskCalculator.factor1(-1.0));
        assertThrows(IllegalArgumentException.class, () -> RiskCalculator.factor2(-5.0));
        assertThrows(IllegalArgumentException.class, () -> RiskCalculator.factor3(-100.0));
        assertThrows(IllegalArgumentException.class, () -> RiskCalculator.factor1(Double.NaN));
    }

    @Test
    @DisplayName("Тест №7: розрахунок інтегрального показника I = 0.40*F1 + 0.35*F2 + 0.25*F3")
    void calculateAppliesWeightsAndRoundsToTwoDecimals() {
        double actual = RiskCalculator.calculate(75.0, 25.0, 30.0);
        assertEquals(46.25, actual, 1e-9);
    }

    @Test
    @DisplayName("Тест №8: виняток у calculate при виході фактора за межі 0..100")
    void calculateThrowsWhenFactorOutOfRange() {
        assertThrows(IllegalArgumentException.class, () -> RiskCalculator.calculate(101.0, 10.0, 10.0));
        assertThrows(IllegalArgumentException.class, () -> RiskCalculator.calculate(-1.0, 50.0, 50.0));
    }

    @Test
    @DisplayName("Тест №9: дозволений перехід CREATED -> ASSIGNED")
    void createdToAssignedTransitionAllowed() {
        assertTrue(DeliveryOrderService.isAllowedTransition(OrderStatus.CREATED, OrderStatus.ASSIGNED));
    }

    @Test
    @DisplayName("Тест №10: дозволений перехід ASSIGNED -> IN_TRANSIT")
    void assignedToInTransitTransitionAllowed() {
        assertTrue(DeliveryOrderService.isAllowedTransition(OrderStatus.ASSIGNED, OrderStatus.IN_TRANSIT));
    }

    @Test
    @DisplayName("Тест №11: дозволений перехід IN_TRANSIT -> DELIVERED")
    void inTransitToDeliveredTransitionAllowed() {
        assertTrue(DeliveryOrderService.isAllowedTransition(OrderStatus.IN_TRANSIT, OrderStatus.DELIVERED));
    }

    @Test
    @DisplayName("Тест №12: заборонені перескоки стадій (CREATED -> IN_TRANSIT, CREATED -> DELIVERED)")
    void skipTransitionsDisallowed() {
        assertFalse(DeliveryOrderService.isAllowedTransition(OrderStatus.CREATED, OrderStatus.IN_TRANSIT));
        assertFalse(DeliveryOrderService.isAllowedTransition(OrderStatus.CREATED, OrderStatus.DELIVERED));
        assertFalse(DeliveryOrderService.isAllowedTransition(OrderStatus.ASSIGNED, OrderStatus.DELIVERED));
    }

    @Test
    @DisplayName("Тест №13: заборонені зворотні переходи та переходи з фінального стану DELIVERED")
    void backwardAndFinalTransitionsDisallowed() {
        assertFalse(DeliveryOrderService.isAllowedTransition(OrderStatus.ASSIGNED, OrderStatus.CREATED));
        assertFalse(DeliveryOrderService.isAllowedTransition(OrderStatus.IN_TRANSIT, OrderStatus.ASSIGNED));
        assertFalse(DeliveryOrderService.isAllowedTransition(OrderStatus.DELIVERED, OrderStatus.IN_TRANSIT));
        assertFalse(DeliveryOrderService.isAllowedTransition(OrderStatus.DELIVERED, OrderStatus.CREATED));
    }

    @Test
    @DisplayName("Тест №14: коректне збереження та читання полів DeliveryOrder")
    void deliveryOrderGettersAndSettersStoreValues() {
        DeliveryOrder order = new DeliveryOrder();
        order.setId(21L);
        order.setClientId(1L);
        order.setCourierId(1L);
        order.setShipmentId(1L);
        order.setOrderDate("2026-11-21");
        order.setStatus("CREATED");
        order.setTotalCost(1500.0);
        order.setPlannedHours(6.0);
        order.setDelayMinutes(30.0);
        order.setRiskIndex(46.25);

        assertEquals(21L, order.getId());
        assertEquals(6.0, order.getPlannedHours(), 1e-9);
        assertEquals(30.0, order.getDelayMinutes(), 1e-9);
        assertEquals(46.25, order.getRiskIndex(), 1e-9);
    }
}