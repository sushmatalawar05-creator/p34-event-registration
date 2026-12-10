package com.technova.model;

import com.technova.contract.EventCharges;
import com.technova.exception.InvalidParticipantException;

/**
 * Abstract base class for event participants.
 *
 * @author Student
 * @version 1.0
 * @concept Abstract class: Provides common participant details.
 * @concept Encapsulation: Uses private data members.
 */
public abstract class Participant implements EventCharges {

    private int registrationId;
    private String participantName;
    private int days;
    private int workshops;

    private static int counter = 34000;

    /**
     * Creates participant registration.
     *
     * @param participantName participant name
     * @param days number of days
     * @param workshops number of workshops
     */
    public Participant(String participantName, int days, int workshops) {

        this.registrationId = ++counter;
        this.participantName = participantName;
        this.days = days;
        this.workshops = workshops;
    }

    /**
     * Gets registration ID.
     *
     * @return registration ID
     */
    public int getRegistrationId() {
        return registrationId;
    }

    /**
     * Gets participant name.
     *
     * @return participant name
     */
    public String getParticipantName() {
        return participantName;
    }

    /**
     * Gets number of days.
     *
     * @return number of days
     */
    public int getDays() {
        return days;
    }

    /**
     * Gets number of workshops.
     *
     * @return number of workshops
     */
    public int getWorkshops() {
        return workshops;
    }

    /**
     * Validates participant registration.
     *
     * @throws InvalidParticipantException if registration is invalid
     */
    public void validateRegistration()
            throws InvalidParticipantException {

        if (days < 1 || days > EventCharges.EVENT_DAYS) {
            throw new InvalidParticipantException(
                    "Days must be between 1 and 3");
        }

        if (workshops < 0) {
            throw new InvalidParticipantException(
                    "Workshops cannot be negative");
        }

        if (workshops > EventCharges.MAX_WORKSHOPS) {
            throw new InvalidParticipantException(
                    "Workshops cannot exceed 4");
        }
    }

    /**
     * Calculates total registration fee.
     *
     * @return total fee including GST
     * @throws InvalidParticipantException if registration is invalid
     * @concept Runtime polymorphism: Calls overridden subclass methods.
     */
    @Override
    public double calculateFee()
            throws InvalidParticipantException {

        validateRegistration();

        double subTotal = calculatePassFee(days)
                + workshops * getWorkshopFee()
                + EventCharges.KIT_FEE;

        double totalFee = subTotal
                + (subTotal * EventCharges.GST);

        return totalFee;
    }

    /**
     * Calculates fee with early registration discount.
     *
     * @param earlyRegistration whether early discount applies
     * @return discounted or normal fee
     * @throws InvalidParticipantException if registration is invalid
     * @concept Method overloading: Uses an additional boolean parameter.
     */
    public double calculateFee(boolean earlyRegistration)
            throws InvalidParticipantException {

        double fee = calculateFee();

        if (earlyRegistration) {
            fee = fee - (fee * EventCharges.EARLY_DISCOUNT);
        }

        return fee;
    }

    /**
     * Displays participant registration details.
     *
     * @throws InvalidParticipantException if registration is invalid
     */
    public void displayRegistration()
            throws InvalidParticipantException {

        double total = calculateFee();

        System.out.println("Registration Id: " + registrationId);
        System.out.println("Participant Name: " + participantName);
        System.out.println("Participant Type: " + getParticipantType());
        System.out.println("Days: " + days);
        System.out.println("Workshops: " + workshops);
        System.out.printf("Total Fee: %.2f%n", total);
    }

    /**
     * Calculates pass fee.
     *
     * @param count number of days
     * @return pass fee
     */
    public abstract double calculatePassFee(int count);

    /**
     * Gets workshop fee.
     *
     * @return workshop fee
     */
    public abstract double getWorkshopFee();

    /**
     * Gets participant type.
     *
     * @return participant type
     */
    public abstract String getParticipantType();
}