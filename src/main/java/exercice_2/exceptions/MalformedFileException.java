package exercice_2.exceptions;

public class MalformedFileException extends RuntimeException {
	public MalformedFileException(String message) {
		super(message);
	}

	public MalformedFileException(String message, Throwable cause) {
		super(message, cause);
	}
}
