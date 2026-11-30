package com.sopanchat.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public String handleBadRequest(Exception e, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error",
                "Data formulir belum lengkap atau formatnya tidak sesuai. Silakan periksa kembali isian Anda.");
        return "redirect:/dashboard";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleUploadTooLarge(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "Ukuran file terlalu besar. Maksimal 10 MB.");
        return "redirect:/izin/sakit";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handleNotFound(NoResourceFoundException e, HttpServletRequest request,
                                       HttpServletResponse response) {
        response.setStatus(404);
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("status", 404);
        mav.addObject("error", "Halaman Tidak Ditemukan");
        mav.addObject("message", "Halaman yang Anda cari tidak tersedia atau sudah dipindahkan.");
        mav.addObject("path", request.getRequestURI());
        return mav;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpected(Exception e, HttpServletRequest request,
                                         HttpServletResponse response) {
        log.error("Terjadi kesalahan saat memproses {}", request.getRequestURI(), e);
        response.setStatus(500);

        ModelAndView mav = new ModelAndView("error");
        mav.addObject("status", 500);
        mav.addObject("error", "Terjadi Kesalahan");
        mav.addObject("message", "Permintaan Anda tidak dapat diproses saat ini. Silakan coba lagi.");
        mav.addObject("path", request.getRequestURI());
        return mav;
    }
}
