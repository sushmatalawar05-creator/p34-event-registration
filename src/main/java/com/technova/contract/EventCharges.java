
package com.technova.contract;

import com.technova.exception.InvalidParticipantException;

/**
 * Interface for event charges.
 * @author Student
 * @version 1.0
 */
public interface EventCharges {

    double GST = 0.18;
    double KIT_FEE = 200.0;
    int EVENT_DAYS = 3;
    int MAX_WORKSHOPS = 4;
    double EARLY_DISCOUNT = 0.15;

    double calculateFee() throws InvalidParticipantException;
}


