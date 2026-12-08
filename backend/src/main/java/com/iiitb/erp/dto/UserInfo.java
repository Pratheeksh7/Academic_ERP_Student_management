package com.iiitb.erp.dto;

/** Who is logged in. role is ADMIN, USER or NONE (Google account not registered in the ERP). */
public record UserInfo(String email, String name, String picture, String role) {
}
