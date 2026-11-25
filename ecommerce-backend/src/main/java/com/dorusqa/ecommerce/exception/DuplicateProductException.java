
package com.dorusqa.ecommerce.exception;

@SuppressWarnings("serial")
public class DuplicateProductException extends RuntimeException {

    public DuplicateProductException(String message) {
        super(message);
    }
}
