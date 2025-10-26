package org.ZETA.service.exceptions;

// Use RuntimeException so Spring doesn't force checked exceptions in the method signature
public class TrainNotFoundException extends RuntimeException {

    public TrainNotFoundException(String trainId) {
        super("Train not found with ID: " + trainId);
    }
}