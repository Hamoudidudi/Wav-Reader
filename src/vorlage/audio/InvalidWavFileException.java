package vorlage.audio;

/**
 * Eigene Exception für fehlerhafte oder ungültige WAV-Dateien.
 */
public class InvalidWavFileException extends Exception {
    public InvalidWavFileException(String message) {
        super(message);
    }
}