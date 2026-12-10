package com.technova.model;

/**
 * Represents professional participant.
 *
 * @author Student
 * @version 1.0
 * @concept Inheritance: Extends Participant class.
 * @concept Method overriding: Implements professional charges.
 */
public class ProfessionalParticipant extends Participant {

    private int companyDelegates;

    /**
     * Creates professional registration.
     *
     * @param participantName participant name
     * @param days number of days
     * @param workshops number of workshops
     * @param companyDelegates number of delegates
     * @throws IllegalArgumentException if delegates are outside 1 to 10
     */
    public ProfessionalParticipant(String participantName,
            int days, int workshops, int companyDelegates) {

        super(participantName, days, workshops);

        if (companyDelegates < 1 || companyDelegates > 10) {
            throw new IllegalArgumentException(
                    "Company delegates must be between 1 and 10");
        }

        this.companyDelegates = companyDelegates;
    }

    /**
     * Gets company delegates.
     *
     * @return number of delegates
     */
    public int getCompanyDelegates() {
        return companyDelegates;
    }

    /**
     * Calculates professional pass fee.
     *
     * @param count number of days
     * @return pass fee
     */
    @Override
    public double calculatePassFee(int count) {

        return (1500.0 + (count - 1) * 1000.0)
                * companyDelegates;
    }

    /**
     * Gets professional workshop fee.
     *
     * @return workshop fee
     */
    @Override
    public double getWorkshopFee() {
        return 600.0;
    }

    /**
     * Gets participant type.
     *
     * @return Professional
     */
    @Override
    public String getParticipantType() {
        return "Professional";
    }
}