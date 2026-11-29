package ir.ac.sharif.selab.web.dto;

/**
 * content/url intentionally carry no @Size constraint here: the length
 * limits are a business rule applied to the TRIMMED value
 * (content.trim().length() / url.trim().length()), enforced once, with a
 * clear Persian error message, inside SubmissionService#submit. Duplicating
 * the limit here with @Size validated the raw, untrimmed string, which
 * wrongly rejected business-valid input that merely had leading/trailing
 * whitespace. See bugs.SubmitRequestLengthMismatchBugTest.
 */
public record SubmitRequest(String content, String url) {
}
