package com.janus.day29;

import java.math.BigDecimal;

// Null means that the client did not request a change to that field.
public record BookPatchRequest(String title, String author, BigDecimal price) {
}
