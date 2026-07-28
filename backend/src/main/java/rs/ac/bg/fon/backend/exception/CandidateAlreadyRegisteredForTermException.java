package rs.ac.bg.fon.backend.exception;

public class CandidateAlreadyRegisteredForTermException extends RuntimeException {
    public CandidateAlreadyRegisteredForTermException(Long candidateId, Long termId) {
        super("Candidate with id " + candidateId + " is already registered for term with id " + termId + ".");
    }
}
