package com.technova.model;

/**
 * Represents student participant.
 *
 * @author Student
 * @version 1.0
 * @concept Inheritance: Extends Participant class.
 * @concept Method overriding: Implements student charges.
 */
public class StudentParticipant extends Participant {

    /**
     * Creates student registration.
     *
     * @param participantName student name
     * @param days number of days
     * @param workshops number of workshops
     */
    public StudentParticipant(String participantName,
                              int days, int workshops) {

        super(participantName, days, workshops);
    }

    /**
     * Calculates student pass fee.
     *
     * @param count number of days
     * @return pass fee
     */
    @Override
    public double calculatePassFee(int count) {
        return count * 400.0;
    }

    /**
     * Gets student workshop fee.
     *
     * @return workshop fee
     */
    @Override
    public double getWorkshopFee() {
        return 250.0;
    }

    /**
     * Gets participant type.
     *
     * @return Student
     */
    @Override
    public String getParticipantType() {
        return "Student";
    }
}
