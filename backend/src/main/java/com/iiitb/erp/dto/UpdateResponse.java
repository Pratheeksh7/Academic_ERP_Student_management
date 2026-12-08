package com.iiitb.erp.dto;

import java.util.List;

/** Result of an edit: the saved student plus a readable list of what changed. */
public record UpdateResponse(String message, List<String> changes, StudentResponse student) {
}
