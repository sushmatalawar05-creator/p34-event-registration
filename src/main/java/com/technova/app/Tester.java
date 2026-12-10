package com.technova.app;

import com.technova.model.Participant;
import com.technova.model.StudentParticipant;
import com.technova.model.ProfessionalParticipant;
import com.technova.exception.InvalidParticipantException;

/**
 * Main class to test event registration.
 *
 * @author Student
 * @version 1.0
 * @concept Runtime polymorphism: Uses Participant reference.
 */
public class Tester {

    /**
     * Main method.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {

        Participant[] participants = {

            new StudentParticipant("Harsha Vardhan", 2, 1),

            new ProfessionalParticipant("Nalini Rao", 3, 2, 4),

            new StudentParticipant("Kevin Dsouza", 4, 0),

            new StudentParticipant("Fathima Begum", 1, 3)
        };

        for (Participant p : participants) {

            try {
                p.displayRegistration();
            }
            catch (InvalidParticipantException e) {

                System.out.println("Error: " + e.getMessage());
            }
            finally {
                System.out.println("----------");
            }
        }

        try {

            System.out.printf(
                "Early Registration Fee (Registration %d): %.2f%n",
                participants[0].getRegistrationId(),
                participants[0].calculateFee(true)
            );

        }
        catch (InvalidParticipantException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}