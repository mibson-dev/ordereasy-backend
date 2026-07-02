package com.example.ordereasy.controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/upload")
public class UploadController {

    @Autowired
    private Cloudinary cloudinary;

    @PostMapping
    public ResponseEntity<Map> uploadImagem(@RequestParam("file") MultipartFile file) throws IOException {
        Map resultado = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap("folder", "ordereasy")
        );
        return ResponseEntity.ok(Map.of("url", resultado.get("secure_url")));
    }
}