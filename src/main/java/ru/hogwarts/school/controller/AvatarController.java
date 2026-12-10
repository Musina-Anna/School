package ru.hogwarts.school.controller;


import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.service.AvatarService;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

@RestController
@RequestMapping("/avatar")
public class AvatarController {

    private final AvatarService avatarService;

    public AvatarController(AvatarService avatarService){
        this.avatarService=avatarService;
    }

    @PostMapping(value = "/{studentId}",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void uploadAvatar(@PathVariable Long studentId, @RequestParam MultipartFile file)throws IOException{
        avatarService.uploadAvatar(studentId,file);
    }

    @GetMapping(value = "/{studentId}/db")
    public ResponseEntity<byte[]>getAvatarFromDb(@PathVariable Long studentId){
        Avatar avatar=avatarService.findAvatar(studentId);
        if (avatar==null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(avatar.getMediaType()))
                .body(avatar.getData());
    }
    @GetMapping(value = "/{studentId}/file")
    public ResponseEntity<FileSystemResource>getAvatarFromFile(@PathVariable Long studentId){
        File file=avatarService.getAvatarFile(studentId);
        if (!file.exists()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .body(new FileSystemResource(file));
    }
}
