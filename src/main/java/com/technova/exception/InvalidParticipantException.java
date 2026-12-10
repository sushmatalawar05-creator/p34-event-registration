package com.technova.exception;

/**
 * Custom exception for invalid participant registration.
 *
 * @author Student
 * @version 1.0
 * @concept Custom checked exception: Handles invalid registration details.
 */
public class InvalidParticipantException extends Exception {

    /**
     * Creates an exception with an error message.
     *
     * @param message error description
     */
    public InvalidParticipantException(String message) {
        super(message);
    }
}
