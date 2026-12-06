package com.example.bookit.common;

import java.io.InvalidObjectException;

public class ConflictException extends InvalidObjectException{
    public ConflictException(String message) {
        super(message);
    }
}
