/**
 * Calculo del costo de sala (RN-07). Dos implementaciones de {@link com.coworkhub.business.costo.CalculadoraCostoSala}:
 * la de plan (@Primary, la que usan las reservas) y la de tarifa plena (@Qualifier("tarifaPlena")), que la de plan usa
 * para valorar las horas en exceso antes de aplicar el descuento.
 */
package com.coworkhub.business.costo;
