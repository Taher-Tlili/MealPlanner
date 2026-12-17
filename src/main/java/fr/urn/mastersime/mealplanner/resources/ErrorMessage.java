package fr.urn.mastersime.mealplanner.resources;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// Corps JSON renvoyé en cas d'erreur 
public class ErrorMessage {

    private int status;
    private String message;

    public ErrorMessage() {
    }

    public ErrorMessage(int status, String message) {
        this.status = status;
        this.message = message;
    }

    // Construit directement la réponse d'erreur
    public static Response response(int status, String message) {
        return Response.status(status)
                .entity(new ErrorMessage(status, message))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}