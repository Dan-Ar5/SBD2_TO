package com.library.common.validation;

public interface Validator<T> {
    void validate(T request);
}