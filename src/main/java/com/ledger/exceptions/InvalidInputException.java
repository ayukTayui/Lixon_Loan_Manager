package com.ledger.exceptions;

/**
 * Exception thrown when user input validation fails.
 * 
 * Examples:
 * - Invalid ID format
 * - Negative amounts
 * - Invalid date formats
 * - Out of range values
 */
public class InvalidInputException extends LedgerException {

    private final String fieldName;
    private final String inputValue;
    private final String validationRule;

    /**
     * Constructs an InvalidInputException with a detail message.
     *
     * @param message the detail message
     */
    public InvalidInputException(String message) {
        super(message, "INVALID_INPUT");
        this.fieldName = null;
        this.inputValue = null;
        this.validationRule = null;
    }

    /**
     * Constructs an InvalidInputException with field details.
     *
     * @param message        the detail message
     * @param fieldName      the name of the field that failed validation
     * @param inputValue     the invalid input value
     * @param validationRule the validation rule that was violated
     */
    public InvalidInputException(String message, String fieldName,
                                 String inputValue, String validationRule) {
        super(message, "INVALID_INPUT");
        this.fieldName = fieldName;
        this.inputValue = inputValue;
        this.validationRule = validationRule;
    }

    /**
     * Constructs an InvalidInputException for a specific field.
     *
     * @param fieldName      the name of the field that failed validation
     * @param validationRule the validation rule that was violated
     */
    public InvalidInputException(String fieldName, String validationRule) {
        super(String.format("Invalid input for '%s': %s", fieldName, validationRule),
                "INVALID_INPUT");
        this.fieldName = fieldName;
        this.inputValue = null;
        this.validationRule = validationRule;
    }

    /**
     * Gets the name of the field that failed validation.
     *
     * @return the field name, or null if not specified
     */
    public String getFieldName() {
        return fieldName;
    }

    /**
     * Gets the invalid input value.
     *
     * @return the input value, or null if not specified
     */
    public String getInputValue() {
        return inputValue;
    }

    /**
     * Gets the validation rule that was violated.
     *
     * @return the validation rule, or null if not specified
     */
    public String getValidationRule() {
        return validationRule;
    }

    @Override
    public String toString() {
        return "";
    }
}