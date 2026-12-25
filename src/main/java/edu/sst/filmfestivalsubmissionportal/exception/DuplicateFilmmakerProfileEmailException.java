package edu.sst.filmfestivalsubmissionportal.exception;

public class DuplicateFilmmakerProfileEmailException extends RuntimeException {
    public DuplicateFilmmakerProfileEmailException(String email) {
        super("Email is already in use: " + email);
    }
}
