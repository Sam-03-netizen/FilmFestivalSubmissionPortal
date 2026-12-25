package edu.sst.filmfestivalsubmissionportal.exception;

public class FilmmakerProfileNotFoundException extends RuntimeException {
    public FilmmakerProfileNotFoundException(Long id) {
        super("Filmmaker profile not found: " + id);
    }
}
