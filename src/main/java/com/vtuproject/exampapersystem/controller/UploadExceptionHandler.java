package com.vtuproject.exampapersystem.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice
public class UploadExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleTooLarge(HttpServletRequest request) {
        if (request.getRequestURI().startsWith("/admin/materials")) {
            return "redirect:/admin/materials?tooLarge";
        }
        return "redirect:/papers/upload?tooLarge";
    }
}